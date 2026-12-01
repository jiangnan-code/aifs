package org.dromara.followup.engine;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.domain.FuAnswer;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuReferral;
import org.dromara.followup.domain.FuRiskAssessment;
import org.dromara.followup.domain.FuRiskModel;
import org.dromara.followup.domain.dto.RiskVariable;
import org.dromara.followup.mapper.FuAnswerMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuRiskAssessmentMapper;
import org.dromara.followup.mapper.FuRiskModelMapper;
import org.dromara.followup.service.FuReferralService;
import org.dromara.followup.service.IFuPatientService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 风险预测模型引擎：按院内建模得到的 Logistic 回归系数计算个体风险概率并分层，
 * 并按分层自动处置（低风险入组社区随访、中风险强化评估、高风险生成上转申请与预警）。
 * <p>
 * 系统不做建模（LASSO-Logistic 在 SPSS / R 中完成），只负责把模型落地到日常筛查。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RiskEngine {

    private final FuRiskModelMapper modelMapper;
    private final FuRiskAssessmentMapper assessmentMapper;
    private final FuAnswerMapper answerMapper;
    private final FuRecordMapper recordMapper;
    private final FuPatientMapper patientMapper;
    private final IFuPatientService patientService;
    private final FuReferralService referralService;
    private final AlertRecorder alertRecorder;
    private final org.dromara.followup.mapper.FuTaskMapper taskMapper;

    /** 计算结果 */
    public record Result(BigDecimal linearPredictor, BigDecimal probability, String level,
                         List<Map<String, Object>> detail, List<String> missing) {
    }

    /**
     * 随访完成后触发：对所有以该表单为触发表单的启用模型计算并处置。
     */
    public List<FuRiskAssessment> onRecordFinished(FuPatient patient, FuRecord record) {
        List<FuRiskAssessment> out = new ArrayList<>();
        if (patient == null || patient.getId() == null || record == null) {
            return out;
        }
        List<FuRiskModel> models = modelMapper.selectList(Wrappers.<FuRiskModel>lambdaQuery().eq(FuRiskModel::getStatus, "0"));
        for (FuRiskModel m : models) {
            if (StringUtils.isBlank(m.getTriggerFormIds())) {
                continue;
            }
            boolean hit = Arrays.stream(m.getTriggerFormIds().split(","))
                .map(String::trim).anyMatch(id -> id.equals(String.valueOf(record.getFormId())));
            if (hit) {
                try {
                    out.add(assess(m, patient, record.getId(), true));
                } catch (Exception e) {
                    log.warn("风险模型 {} 计算失败 patient={}: {}", m.getModelName(), patient.getId(), e.getMessage());
                }
            }
        }
        return out;
    }

    /**
     * 对患者执行一次评估并落库。
     *
     * @param act 是否执行自动处置
     */
    public FuRiskAssessment assess(FuRiskModel m, FuPatient p, Long recordId, boolean act) {
        Result r = compute(m, collect(m, p));
        FuRiskAssessment a = new FuRiskAssessment();
        a.setPatientId(p.getId());
        a.setPatientName(p.getPatientName());
        a.setOrgName(p.getOrgName());
        a.setModelId(m.getId());
        a.setModelName(m.getModelName());
        a.setRecordId(recordId);
        a.setLinearPredictor(r.linearPredictor());
        a.setProbability(r.probability());
        a.setRiskLevel(r.level());
        a.setDetail(JsonUtils.toJsonString(r.detail()));
        a.setMissingVars(String.join(",", r.missing()));
        assessmentMapper.insert(a);
        if (act) {
            if (!r.missing().isEmpty()) {
                // 触发表单尚未全部完成（如先做了 PHQ-9、GAD-7 还没做），避免用不完整变量误判分层
                a.setActionTaken("变量不全（缺：" + String.join("、", r.missing()) + "），待补齐后自动处置");
            } else {
                a.setActionTaken(act(m, p, a));
            }
            assessmentMapper.updateById(a);
        }
        return a;
    }

    /**
     * 取患者各变量的当前取值（null 表示缺失）。
     */
    public Map<String, BigDecimal> collect(FuRiskModel m, FuPatient p) {
        Map<String, BigDecimal> values = new LinkedHashMap<>();
        for (RiskVariable v : variables(m)) {
            values.put(key(v), raw(v, p));
        }
        return values;
    }

    /**
     * 纯计算（供模型试算页面和单元测试使用）。
     *
     * @param values 变量 key → 原始值
     */
    public Result compute(FuRiskModel m, Map<String, BigDecimal> values) {
        double lp = m.getIntercept() == null ? 0 : m.getIntercept().doubleValue();
        List<Map<String, Object>> detail = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (RiskVariable v : variables(m)) {
            BigDecimal rawValue = values.get(key(v));
            double x;
            if (rawValue == null) {
                missing.add(v.getLabel());
                x = 0;
            } else {
                x = transform(v, rawValue.doubleValue());
            }
            double coef = v.getCoef() == null ? 0 : v.getCoef().doubleValue();
            lp += coef * x;
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("label", v.getLabel());
            d.put("raw", rawValue);
            d.put("x", x);
            d.put("coef", coef);
            d.put("contribution", round(coef * x, 4));
            detail.add(d);
        }
        double prob = 1.0 / (1.0 + Math.exp(-lp));
        String level = "LOW";
        if (m.getCutHigh() != null && prob >= m.getCutHigh().doubleValue()) {
            level = "HIGH";
        } else if (m.getCutMedium() != null && prob >= m.getCutMedium().doubleValue()) {
            level = "MEDIUM";
        }
        return new Result(BigDecimal.valueOf(round(lp, 4)), BigDecimal.valueOf(prob).setScale(4, RoundingMode.HALF_UP),
            level, detail, missing);
    }

    private String act(FuRiskModel m, FuPatient p, FuRiskAssessment a) {
        List<String> done = new ArrayList<>();
        Long plan = switch (a.getRiskLevel()) {
            case "HIGH" -> m.getPlanHigh();
            case "MEDIUM" -> m.getPlanMedium();
            default -> m.getPlanLow();
        };
        // 分层变化：取消其他分层计划中尚未执行的任务，避免同一患者同时处于互相矛盾的管理路径
        List<Long> others = new ArrayList<>();
        for (Long x : java.util.Arrays.asList(m.getPlanLow(), m.getPlanMedium(), m.getPlanHigh())) {
            if (x != null && !x.equals(plan)) {
                others.add(x);
            }
        }
        if (!others.isEmpty()) {
            int n = taskMapper.update(null, Wrappers.<org.dromara.followup.domain.FuTask>lambdaUpdate()
                .set(org.dromara.followup.domain.FuTask::getStatus, FuConstants.TASK_CANCELLED)
                .set(org.dromara.followup.domain.FuTask::getRemark, "风险分层变更为 " + a.getRiskLevel() + "，原路径停止")
                .eq(org.dromara.followup.domain.FuTask::getPatientId, p.getId())
                .in(org.dromara.followup.domain.FuTask::getPlanId, others)
                .in(org.dromara.followup.domain.FuTask::getStatus, FuConstants.TASK_OPEN));
            if (n > 0) {
                done.add("取消原分层计划任务 " + n + " 个");
            }
        }
        if (plan != null) {
            try {
                int n = patientService.enroll(p.getId(), plan);
                done.add("入组随访计划（生成 " + n + " 个任务）");
            } catch (ServiceException e) {
                done.add("入组失败：" + e.getMessage());
            }
        }
        if ("HIGH".equals(a.getRiskLevel())) {
            if ("Y".equals(m.getAutoReferHigh())) {
                FuReferral r = referralService.createAuto(p, a, m.getReferToOrg(), m.getReferToDept());
                done.add(r == null ? "已有进行中的上转" : "生成上转申请");
            }
            FuPatient fresh = patientMapper.selectById(p.getId());
            fresh.setRiskLevel(FuConstants.RISK_HIGH);
            patientMapper.updateById(fresh);
        }
        return String.join("；", done);
    }

    private BigDecimal raw(RiskVariable v, FuPatient p) {
        String src = StringUtils.defaultString(v.getSource());
        switch (src) {
            case "AGE" -> {
                if (p.getBirthDate() == null) {
                    return null;
                }
                return BigDecimal.valueOf(Period.between(p.getBirthDate(), LocalDate.now()).getYears());
            }
            case "GENDER_FEMALE" -> {
                return "1".equals(p.getGender()) ? BigDecimal.ONE : "0".equals(p.getGender()) ? BigDecimal.ZERO : null;
            }
            case "FORM_SCORE" -> {
                if (v.getFormId() == null) {
                    return null;
                }
                List<FuRecord> rs = recordMapper.selectPage(new Page<>(1, 1, false), Wrappers.<FuRecord>lambdaQuery()
                    .eq(FuRecord::getPatientId, p.getId()).eq(FuRecord::getFormId, v.getFormId())
                    .eq(FuRecord::getState, FuConstants.REC_FINISHED).isNotNull(FuRecord::getTotalScore)
                    .orderByDesc(FuRecord::getEndTime)).getRecords();
                return rs.isEmpty() ? null : rs.get(0).getTotalScore();
            }
            default -> {
                if (StringUtils.isBlank(v.getVarCode())) {
                    return null;
                }
                List<FuAnswer> rows = answerMapper.selectPage(new Page<>(1, 1, false), Wrappers.<FuAnswer>lambdaQuery()
                    .eq(FuAnswer::getPatientId, p.getId()).eq(FuAnswer::getVarCode, v.getVarCode())
                    .orderByDesc(FuAnswer::getId)).getRecords();
                if (rows.isEmpty()) {
                    return null;
                }
                FuAnswer a = rows.get(0);
                if (a.getAnswerNumber() != null) {
                    return a.getAnswerNumber();
                }
                if (a.getScore() != null) {
                    return a.getScore();
                }
                try {
                    return new BigDecimal(a.getAnswerValue());
                } catch (Exception e) {
                    // 非数值编码（如 UNK）视为缺失
                    return null;
                }
            }
        }
    }

    private double transform(RiskVariable v, double x) {
        double param = 0;
        if (StringUtils.isNotBlank(v.getParam())) {
            param = Double.parseDouble(v.getParam());
        }
        return switch (StringUtils.defaultIfBlank(v.getTransform(), "VALUE")) {
            case "EQUALS" -> Math.abs(x - param) < 1e-9 ? 1 : 0;
            case "GTE" -> x >= param ? 1 : 0;
            case "LTE" -> x <= param ? 1 : 0;
            default -> x;
        };
    }

    public List<RiskVariable> variables(FuRiskModel m) {
        if (StringUtils.isBlank(m.getVariables())) {
            return List.of();
        }
        List<RiskVariable> list = JsonUtils.parseArray(m.getVariables(), RiskVariable.class);
        return list == null ? List.of() : list;
    }

    /** 变量取值 key（同一来源不同变换共享原始值） */
    public static String key(RiskVariable v) {
        return switch (StringUtils.defaultString(v.getSource())) {
            case "AGE" -> "AGE";
            case "GENDER_FEMALE" -> "GENDER_FEMALE";
            case "FORM_SCORE" -> "FORM:" + v.getFormId();
            default -> "VAR:" + v.getVarCode();
        };
    }

    private static double round(double v, int scale) {
        return BigDecimal.valueOf(v).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }
}
