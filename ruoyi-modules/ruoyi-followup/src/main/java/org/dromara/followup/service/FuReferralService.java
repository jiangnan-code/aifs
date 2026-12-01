package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuReferral;
import org.dromara.followup.domain.FuRiskAssessment;
import org.dromara.followup.domain.bo.FuReferralBo;
import org.dromara.followup.domain.vo.FuReferralVo;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuReferralMapper;
import org.dromara.followup.mapper.FuRiskAssessmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 医联体双向转诊：上转（社区 → 三级医院专科，含绿色通道）与下转（三级医院 → 社区接续管理），全流程留痕闭环。
 * <pre>
 * 上转：PENDING 待接收 → ACCEPTED 已接收（预约） → VISITED 已就诊（填写诊疗结果与回转建议） → CLOSED 已回社区闭环
 * 下转：PENDING 待接收 → ACCEPTED 社区已接收（自动入组社区随访计划） → CLOSED 已接续管理
 * 任意未闭环状态可 REJECTED 拒绝（需原因）或 CANCELLED 撤销
 * </pre>
 */
@Service
@RequiredArgsConstructor
public class FuReferralService {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<String> ACTIVE = java.util.Arrays.asList("PENDING", "ACCEPTED", "VISITED");

    private final FuReferralMapper referralMapper;
    private final FuPatientMapper patientMapper;
    private final FuRecordMapper recordMapper;
    private final FuRiskAssessmentMapper assessmentMapper;
    private final IFuPatientService patientService;

    public PageResult<FuReferralVo> page(FuReferralBo bo, PageQuery pq) {
        Page<FuReferralVo> page = referralMapper.selectVoPage(pq.build(), wrapper(bo));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    private LambdaQueryWrapper<FuReferral> wrapper(FuReferralBo bo) {
        LambdaQueryWrapper<FuReferral> q = Wrappers.lambdaQuery();
        q.eq(bo.getPatientId() != null, FuReferral::getPatientId, bo.getPatientId());
        q.like(StringUtils.isNotBlank(bo.getPatientName()), FuReferral::getPatientName, bo.getPatientName());
        q.eq(StringUtils.isNotBlank(bo.getDirection()), FuReferral::getDirection, bo.getDirection());
        q.eq(StringUtils.isNotBlank(bo.getGreenChannel()), FuReferral::getGreenChannel, bo.getGreenChannel());
        q.and(StringUtils.isNotBlank(bo.getToOrg()), w -> w.eq(FuReferral::getToOrg, bo.getToOrg()).or().eq(FuReferral::getFromOrg, bo.getToOrg()));
        if (StringUtils.isNotBlank(bo.getStatus())) {
            q.in(FuReferral::getStatus, List.of(bo.getStatus().split(",")));
        }
        q.orderByDesc(FuReferral::getGreenChannel).orderByDesc(FuReferral::getId);
        return q;
    }

    public FuReferralVo get(Long id) {
        return referralMapper.selectVoById(id);
    }

    /**
     * 手工发起转诊。
     */
    @Transactional(rollbackFor = Exception.class)
    public Long create(FuReferralBo bo, String user) {
        FuPatient p = patientMapper.selectById(bo.getPatientId());
        if (p == null) {
            throw new ServiceException("患者不存在");
        }
        if (!"UP".equals(bo.getDirection()) && !"DOWN".equals(bo.getDirection())) {
            throw new ServiceException("转诊方向不正确");
        }
        if (StringUtils.isBlank(bo.getToOrg())) {
            throw new ServiceException("请填写转入机构");
        }
        if (StringUtils.isBlank(bo.getIndication())) {
            throw new ServiceException("请选择转诊指征");
        }
        boolean active = referralMapper.exists(Wrappers.<FuReferral>lambdaQuery()
            .eq(FuReferral::getPatientId, p.getId()).eq(FuReferral::getDirection, bo.getDirection())
            .in(FuReferral::getStatus, ACTIVE));
        if (active) {
            throw new ServiceException("该患者已有进行中的" + ("UP".equals(bo.getDirection()) ? "上转" : "下转") + "，请先处理");
        }
        FuReferral r = MapstructUtils.convert(bo, FuReferral.class);
        r.setPatientName(p.getPatientName());
        r.setFromOrg(StringUtils.defaultIfBlank(r.getFromOrg(), p.getOrgName()));
        r.setFromDept(StringUtils.defaultIfBlank(r.getFromDept(), p.getDeptName()));
        r.setGreenChannel(StringUtils.defaultIfBlank(r.getGreenChannel(), "N"));
        r.setSource("MANUAL");
        if (StringUtils.isBlank(r.getHandover())) {
            r.setHandover(handover(p));
        }
        r.setStatus("PENDING");
        r.setApplicantName(user);
        r.setApplyTime(LocalDateTime.now());
        r.setTimeline("[]");
        log(r, user, "发起" + ("UP".equals(r.getDirection()) ? "上转" : "下转"), r.getIndication() + ("Y".equals(r.getGreenChannel()) ? "（绿色通道）" : ""));
        referralMapper.insert(r);
        return r.getId();
    }

    /**
     * 高风险自动生成上转申请（已有进行中的上转则不重复生成）。
     */
    public FuReferral createAuto(FuPatient p, FuRiskAssessment a, String toOrg, String toDept) {
        boolean active = referralMapper.exists(Wrappers.<FuReferral>lambdaQuery()
            .eq(FuReferral::getPatientId, p.getId()).eq(FuReferral::getDirection, "UP").in(FuReferral::getStatus, ACTIVE));
        if (active) {
            return null;
        }
        FuReferral r = new FuReferral();
        r.setPatientId(p.getId());
        r.setPatientName(p.getPatientName());
        r.setDirection("UP");
        r.setGreenChannel("Y");
        r.setFromOrg(p.getOrgName());
        r.setFromDept(p.getDeptName());
        r.setToOrg(StringUtils.defaultIfBlank(toOrg, "上级医院"));
        r.setToDept(toDept);
        r.setIndication("共病风险模型评估为高风险");
        r.setReason(a.getModelName() + "：预测概率 " + a.getProbability().multiply(java.math.BigDecimal.valueOf(100)).setScale(1, java.math.RoundingMode.HALF_UP) + "%，高风险");
        r.setHandover(handover(p));
        r.setAssessmentId(a.getId());
        r.setSource("AUTO");
        r.setStatus("PENDING");
        r.setApplicantName("系统（风险模型）");
        r.setApplyTime(LocalDateTime.now());
        r.setTimeline("[]");
        log(r, "系统", "自动生成上转申请", r.getReason());
        referralMapper.insert(r);
        return r;
    }

    @Transactional(rollbackFor = Exception.class)
    public void accept(Long id, LocalDateTime visitTime, String note, String user) {
        FuReferral r = require(id, "PENDING");
        r.setStatus("ACCEPTED");
        r.setReceiverName(user);
        r.setReceiveTime(LocalDateTime.now());
        r.setVisitTime(visitTime);
        if ("DOWN".equals(r.getDirection()) && r.getFollowPlanId() != null) {
            int n = patientService.enroll(r.getPatientId(), r.getFollowPlanId());
            note = StringUtils.defaultString(note) + "（已入组社区随访计划，生成 " + n + " 个任务）";
        }
        log(r, user, "接收", (visitTime == null ? "" : "预约 " + visitTime.format(TS) + " ") + StringUtils.defaultString(note));
        referralMapper.updateById(r);
    }

    /**
     * 上转就诊结果登记（专科医生填写诊疗结果、回转建议、社区接续随访计划）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void visit(Long id, String result, String advice, Long followPlanId, String user) {
        FuReferral r = require(id, "ACCEPTED");
        if (!"UP".equals(r.getDirection())) {
            throw new ServiceException("下转无需登记就诊");
        }
        if (StringUtils.isBlank(result)) {
            throw new ServiceException("请填写就诊结果");
        }
        r.setStatus("VISITED");
        r.setVisitResult(result);
        r.setFollowAdvice(advice);
        r.setFollowPlanId(followPlanId);
        if (r.getVisitTime() == null) {
            r.setVisitTime(LocalDateTime.now());
        }
        log(r, user, "登记就诊结果", result);
        referralMapper.updateById(r);
    }

    /**
     * 闭环：上转 = 社区确认回转并接续随访；下转 = 社区确认已接续管理。
     */
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, String note, String user) {
        FuReferral r = referralMapper.selectById(id);
        if (r == null) {
            throw new ServiceException("转诊单不存在");
        }
        String need = "UP".equals(r.getDirection()) ? "VISITED" : "ACCEPTED";
        if (!need.equals(r.getStatus())) {
            throw new ServiceException("当前状态不能闭环：" + r.getStatus());
        }
        String extra = "";
        if ("UP".equals(r.getDirection()) && r.getFollowPlanId() != null) {
            int n = patientService.enroll(r.getPatientId(), r.getFollowPlanId());
            extra = "（已入组社区接续随访，生成 " + n + " 个任务）";
        }
        r.setStatus("CLOSED");
        r.setCloseTime(LocalDateTime.now());
        log(r, user, "闭环", StringUtils.defaultString(note) + extra);
        referralMapper.updateById(r);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason, boolean cancel, String user) {
        FuReferral r = referralMapper.selectById(id);
        if (r == null || !ACTIVE.contains(r.getStatus())) {
            throw new ServiceException("转诊单不存在或已结束");
        }
        if (StringUtils.isBlank(reason)) {
            throw new ServiceException("请填写原因");
        }
        r.setStatus(cancel ? "CANCELLED" : "REJECTED");
        r.setRejectReason(reason);
        r.setCloseTime(LocalDateTime.now());
        log(r, user, cancel ? "撤销" : "拒绝", reason);
        referralMapper.updateById(r);
    }

    /**
     * 转诊统计：上下转人次、闭环率、绿色通道、平均接收 / 就诊时长。
     */
    public Map<String, Object> stats(int days) {
        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        List<FuReferral> all = referralMapper.selectList(Wrappers.<FuReferral>lambdaQuery().ge(FuReferral::getApplyTime, from));
        Map<String, Object> m = new LinkedHashMap<>();
        for (String dir : List.of("UP", "DOWN")) {
            List<FuReferral> list = all.stream().filter(r -> dir.equals(r.getDirection())).toList();
            long closed = list.stream().filter(r -> "CLOSED".equals(r.getStatus())).count();
            long valid = list.stream().filter(r -> !"CANCELLED".equals(r.getStatus())).count();
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("total", list.size());
            d.put("closed", closed);
            d.put("closeRate", valid == 0 ? 0 : Math.round(closed * 1000.0 / valid) / 10.0);
            d.put("pending", list.stream().filter(r -> "PENDING".equals(r.getStatus())).count());
            d.put("green", list.stream().filter(r -> "Y".equals(r.getGreenChannel())).count());
            d.put("rejected", list.stream().filter(r -> "REJECTED".equals(r.getStatus())).count());
            d.put("avgReceiveHours", avgHours(list.stream().filter(r -> r.getReceiveTime() != null)
                .map(r -> Duration.between(r.getApplyTime(), r.getReceiveTime())).toList()));
            m.put(dir, d);
        }
        m.put("byIndication", all.stream().collect(Collectors.groupingBy(r -> StringUtils.defaultIfBlank(r.getIndication(), "未填"), Collectors.counting())));
        return m;
    }

    private double avgHours(List<Duration> ds) {
        return ds.isEmpty() ? 0 : Math.round(ds.stream().mapToLong(Duration::toMinutes).average().orElse(0) / 6.0) / 10.0;
    }

    /** 自动生成交接摘要：最近量表得分、风险分层 */
    private String handover(FuPatient p) {
        StringBuilder sb = new StringBuilder();
        sb.append(p.getPatientName()).append("，").append("1".equals(p.getGender()) ? "女" : "0".equals(p.getGender()) ? "男" : "")
            .append(p.getBirthDate() == null ? "" : "，" + java.time.Period.between(p.getBirthDate(), LocalDate.now()).getYears() + "岁")
            .append("。诊断：").append(StringUtils.defaultString(p.getDiagName())).append("\n");
        List<FuRecord> recs = recordMapper.selectPage(new Page<>(1, 6, false), Wrappers.<FuRecord>lambdaQuery()
            .eq(FuRecord::getPatientId, p.getId()).eq(FuRecord::getState, FuConstants.REC_FINISHED)
            .orderByDesc(FuRecord::getEndTime)).getRecords();
        for (FuRecord r : recs) {
            if (StringUtils.isNotBlank(r.getSummary())) {
                sb.append("· ").append(r.getEndTime() == null ? "" : r.getEndTime().toLocalDate() + " ")
                    .append(r.getTotalScore() == null ? "" : "总分 " + r.getTotalScore().stripTrailingZeros().toPlainString() + "；")
                    .append(StringUtils.substring(r.getSummary(), 0, 120)).append("\n");
            }
        }
        List<FuRiskAssessment> as = assessmentMapper.selectPage(new Page<>(1, 1, false), Wrappers.<FuRiskAssessment>lambdaQuery()
            .eq(FuRiskAssessment::getPatientId, p.getId()).orderByDesc(FuRiskAssessment::getId)).getRecords();
        if (!as.isEmpty()) {
            sb.append("· 风险评估：").append(as.get(0).getModelName()).append(" ")
                .append(as.get(0).getProbability()).append("（").append(as.get(0).getRiskLevel()).append("）\n");
        }
        return sb.toString();
    }

    private FuReferral require(Long id, String status) {
        FuReferral r = referralMapper.selectById(id);
        if (r == null) {
            throw new ServiceException("转诊单不存在");
        }
        if (!status.equals(r.getStatus())) {
            throw new ServiceException("当前状态不允许该操作：" + r.getStatus());
        }
        return r;
    }

    private void log(FuReferral r, String user, String action, String note) {
        List<Map<String, String>> tl = StringUtils.isBlank(r.getTimeline()) ? new ArrayList<>()
            : new ArrayList<>(JsonUtils.parseObject(r.getTimeline(), new TypeReference<List<Map<String, String>>>() {
        }));
        Map<String, String> e = new LinkedHashMap<>();
        e.put("time", LocalDateTime.now().format(TS));
        e.put("user", StringUtils.defaultString(user));
        e.put("action", action);
        e.put("note", StringUtils.defaultString(note));
        tl.add(e);
        r.setTimeline(JsonUtils.toJsonString(tl));
    }
}
