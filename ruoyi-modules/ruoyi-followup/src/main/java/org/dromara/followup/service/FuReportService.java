package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuAlert;
import org.dromara.followup.domain.FuConsult;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuQc;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuReferral;
import org.dromara.followup.domain.FuRiskAssessment;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.ScoreRule;
import org.dromara.followup.engine.DialogueEngine;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 个人评估报告与工作量统计。
 */
@Service
@RequiredArgsConstructor
public class FuReportService {

    private final FuPatientMapper patientMapper;
    private final FuRecordMapper recordMapper;
    private final FuFormMapper formMapper;
    private final FuRiskAssessmentMapper assessmentMapper;
    private final FuReferralMapper referralMapper;
    private final FuConsultMapper consultMapper;
    private final FuAlertMapper alertMapper;
    private final FuQcMapper qcMapper;
    private final FollowupProperties properties;

    /**
     * 个人身心评估报告：各量表最近一次得分与分级、风险预测结果（含变量贡献）、转诊与会诊、处置建议。
     */
    public Map<String, Object> patientReport(Long patientId) {
        FuPatient p = patientMapper.selectById(patientId);
        if (p == null) {
            throw new ServiceException("患者不存在");
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hospital", properties.getHospitalName());
        r.put("generatedAt", LocalDateTime.now().withNano(0).toString().replace('T', ' '));
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", p.getPatientName());
        info.put("gender", "0".equals(p.getGender()) ? "男" : "1".equals(p.getGender()) ? "女" : "未知");
        info.put("age", p.getBirthDate() == null ? null : Period.between(p.getBirthDate(), LocalDate.now()).getYears());
        info.put("patientNo", p.getPatientNo());
        info.put("org", p.getOrgName());
        info.put("dept", p.getDeptName());
        info.put("diagnosis", StringUtils.defaultString(p.getDiagCode()) + " " + StringUtils.defaultString(p.getDiagName()));
        r.put("patient", info);

        // 各表单最近一次完成的记录
        List<FuRecord> recs = recordMapper.selectList(Wrappers.<FuRecord>lambdaQuery()
            .eq(FuRecord::getPatientId, patientId).eq(FuRecord::getState, FuConstants.REC_FINISHED)
            .orderByDesc(FuRecord::getEndTime));
        Map<Long, FuRecord> latest = new LinkedHashMap<>();
        recs.forEach(x -> latest.putIfAbsent(x.getFormId(), x));
        Map<Long, FuForm> forms = latest.isEmpty() ? Map.of()
            : formMapper.selectByIds(latest.keySet()).stream().collect(Collectors.toMap(FuForm::getId, Function.identity()));
        List<Map<String, Object>> scales = new ArrayList<>();
        for (FuRecord rec : latest.values()) {
            FuForm f = forms.get(rec.getFormId());
            if (f == null) {
                continue;
            }
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("formName", f.getFormName());
            s.put("date", rec.getEndTime() == null ? null : rec.getEndTime().toLocalDate().toString());
            s.put("totalScore", rec.getTotalScore());
            ScoreRule rule = DialogueEngine.matchScoreRule(f, rec.getTotalScore());
            s.put("grade", rule == null ? null : rule.getLabel());
            s.put("gradeLevel", rule == null ? null : rule.getLevel());
            s.put("riskLevel", rec.getRiskLevel());
            Map<String, Answer> answers = FormSupport.answers(rec.getAnswers());
            List<String> abnormal = new ArrayList<>();
            for (FormItem it : FormSupport.items(f.getItems())) {
                Answer a = answers.get(it.getCode());
                if (a != null && StringUtils.isNotBlank(a.getAbnormal())) {
                    abnormal.add(it.getTitle() + "：" + a.getLabel());
                }
            }
            s.put("abnormalItems", abnormal);
            scales.add(s);
        }
        r.put("scales", scales);

        List<FuRiskAssessment> as = assessmentMapper.selectPage(new Page<>(1, 1, false), Wrappers.<FuRiskAssessment>lambdaQuery()
            .eq(FuRiskAssessment::getPatientId, patientId).orderByDesc(FuRiskAssessment::getId)).getRecords();
        if (!as.isEmpty()) {
            FuRiskAssessment a = as.get(0);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("model", a.getModelName());
            m.put("probability", a.getProbability());
            m.put("level", a.getRiskLevel());
            m.put("time", a.getCreateTime() == null ? null : a.getCreateTime().withNano(0).toString().replace('T', ' '));
            m.put("detail", JsonUtils.parseArrayMap(a.getDetail()));
            m.put("missing", a.getMissingVars());
            r.put("risk", m);
        }
        String level = as.isEmpty() ? null : as.get(0).getRiskLevel();
        boolean redFlag = scales.stream().anyMatch(s -> FuConstants.RISK_HIGH.equals(s.get("gradeLevel"))
            || FuConstants.RISK_HIGH.equals(s.get("riskLevel")));
        r.put("advice", advice(level, redFlag));
        r.put("referrals", referralMapper.selectVoList(Wrappers.<FuReferral>lambdaQuery()
            .eq(FuReferral::getPatientId, patientId).orderByDesc(FuReferral::getId)));
        r.put("consults", consultMapper.selectVoList(Wrappers.<FuConsult>lambdaQuery()
            .eq(FuConsult::getPatientId, patientId).orderByDesc(FuConsult::getConsultTime)));
        return r;
    }

    private List<String> advice(String level, boolean redFlag) {
        List<String> a = new ArrayList<>();
        if (redFlag) {
            a.add("存在高危项（如红旗征 / 重度量表得分 / 自伤风险），建议经绿色通道尽快上转专科评估。");
        }
        if ("HIGH".equals(level)) {
            a.add("共病风险评估为高风险：建议上转三级医院专科（骨科 / 心理）复核会诊，病情稳定后下转社区接续管理。");
        } else if ("MEDIUM".equals(level)) {
            a.add("共病风险评估为中风险：建议家庭医生强化综合评估，必要时申请医联体联合会诊；1 个月内复评。");
        } else if ("LOW".equals(level)) {
            a.add("共病风险评估为低风险：纳入社区常态化随访管理，开展腰背康复与情绪健康宣教，3 个月复评。");
        }
        if (a.isEmpty()) {
            a.add("尚未完成风险评估，请完成筛查量表后生成。");
        }
        a.add("本报告由系统根据量表与模型自动生成，供临床参考，最终处置以医师判断为准。");
        return a;
    }

    /**
     * 工作量统计（按人员）：人工随访录入、工单处置、转诊申请 / 接收、会诊、质控复核。用于医联体绩效考核。
     */
    public List<Map<String, Object>> workload(int days) {
        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        Map<String, Map<String, Object>> m = new LinkedHashMap<>();
        java.util.function.BiConsumer<String, String> inc = (name, key) -> {
            if (StringUtils.isBlank(name)) {
                return;
            }
            Map<String, Object> row = m.computeIfAbsent(name, n -> {
                Map<String, Object> x = new LinkedHashMap<>();
                x.put("name", n);
                for (String k : List.of("followups", "alerts", "referralApplied", "referralHandled", "consults", "consultHours", "qc")) {
                    x.put(k, 0.0);
                }
                return x;
            });
            row.put(key, ((Double) row.get(key)) + 1);
        };
        recordMapper.selectList(Wrappers.<FuRecord>lambdaQuery().select(FuRecord::getId, FuRecord::getOperatorName)
                .isNotNull(FuRecord::getOperatorName).ge(FuRecord::getStartTime, from))
            .forEach(x -> inc.accept(x.getOperatorName(), "followups"));
        alertMapper.selectList(Wrappers.<FuAlert>lambdaQuery().select(FuAlert::getId, FuAlert::getHandlerName)
                .eq(FuAlert::getStatus, FuConstants.ALERT_CLOSED).ge(FuAlert::getHandleTime, from))
            .forEach(x -> inc.accept(x.getHandlerName(), "alerts"));
        referralMapper.selectList(Wrappers.<FuReferral>lambdaQuery().ge(FuReferral::getApplyTime, from)).forEach(x -> {
            if (x.getApplicantName() != null && !x.getApplicantName().startsWith("系统")) {
                inc.accept(x.getApplicantName(), "referralApplied");
            }
            inc.accept(x.getReceiverName(), "referralHandled");
        });
        consultMapper.selectList(Wrappers.<FuConsult>lambdaQuery().ge(FuConsult::getConsultTime, from)).forEach(x -> {
            inc.accept(x.getExpertName(), "consults");
            if (x.getHours() != null) {
                Map<String, Object> row = m.get(x.getExpertName());
                row.put("consultHours", ((Double) row.get("consultHours")) + x.getHours().doubleValue());
            }
        });
        qcMapper.selectList(Wrappers.<FuQc>lambdaQuery().select(FuQc::getId, FuQc::getReviewerName)
                .eq(FuQc::getStatus, "DONE").ge(FuQc::getReviewTime, from))
            .forEach(x -> inc.accept(x.getReviewerName(), "qc"));
        return m.values().stream().filter(Objects::nonNull).toList();
    }
}
