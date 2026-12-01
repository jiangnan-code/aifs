package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuCheckin;
import org.dromara.followup.domain.FuEducation;
import org.dromara.followup.domain.FuEducationRecord;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPlan;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.dromara.followup.domain.dto.PlanNode;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuPlanMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 科研数据服务：把随访对话沉淀为可直接统计分析的队列数据集。
 * <ul>
 *     <li>变量字典（Codebook）：每个题目即一个变量，含取值编码、单位、术语编码、缺失值编码；</li>
 *     <li>数据集：长格式（患者 × 时间点一行）/ 宽格式（患者一行，时间点_变量 为列）；</li>
 *     <li>去标识化：HMAC 假名 ID、只输出年龄与“出院后天数”而非日期、默认仅导出签署科研知情同意者；</li>
 *     <li>队列质量：各时间点应访 / 完成 / 失访 / 保留率，变量描述性统计。</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class FuResearchService {

    private static final List<String> DONE = java.util.Arrays.asList(FuConstants.TASK_COMPLETED, FuConstants.TASK_ESCALATED);

    private final FuPlanMapper planMapper;
    private final FuFormMapper formMapper;
    private final FuTaskMapper taskMapper;
    private final FuRecordMapper recordMapper;
    private final FuPatientMapper patientMapper;
    private final FollowupProperties properties;
    private final org.dromara.followup.mapper.FuCheckinMapper checkinMapper;
    private final org.dromara.followup.mapper.FuChatLogMapper chatLogMapper;
    private final org.dromara.followup.mapper.FuEducationMapper educationMapper;
    private final org.dromara.followup.mapper.FuEducationRecordMapper educationRecordMapper;

    /** 数据集上下文 */
    private record Data(FuPlan plan, List<PlanNode> nodes, Map<Long, FuForm> forms, List<FuTask> tasks,
                        Map<Long, FuPatient> patients, Map<Long, FuRecord> records, List<FormItem> variables) {
    }

    // ------------------------------------------------------------------ 变量字典

    public List<Map<String, Object>> codebook(Long planId) {
        Data d = load(planId, false);
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(var("pid", "假名化患者ID", "TEXT", null, "HMAC-SHA256 截断，同一盐值下稳定", null));
        list.add(var("gender", "性别", "SINGLE", null, "0=男;1=女;2=未知", null));
        list.add(var("age", "出院时年龄", "NUMBER", "岁", null, null));
        list.add(var("diag_code", "主诊断 ICD-10", "TEXT", null, null, "ICD-10"));
        list.add(var("dept", "出院科室", "TEXT", null, null, null));
        list.add(var("los", "住院天数", "NUMBER", "天", null, null));
        list.add(var("timepoint", "随访时间点", "TEXT", null,
            d.nodes.stream().map(n -> n.getTimepoint() + "=" + n.getName()).collect(Collectors.joining(";")), null));
        list.add(var("days_after_discharge", "实际随访距出院天数", "NUMBER", "天", null, null));
        list.add(var("channel", "随访方式", "SINGLE", null, "AI_CALL=AI 电话;SMS_FORM=患者自填;MANUAL=人工", null));
        list.add(var("form_version", "表单版本", "NUMBER", null, null, null));
        list.add(var("risk_level", "随访风险等级", "SINGLE", null, "NONE;LOW;MEDIUM;HIGH", null));
        list.add(var("total_score", "量表总分", "NUMBER", null, null, null));
        list.add(var("vital_status", "生存状态", "SINGLE", null, "0=随访中;1=结案;2=失访;3=死亡", null));
        for (FormItem it : d.variables) {
            String values = null;
            if ("YESNO".equals(it.getType()) && (it.getOptions() == null || it.getOptions().isEmpty())) {
                values = "1=是;0=否";
            } else if (it.getOptions() != null && !it.getOptions().isEmpty()) {
                values = it.getOptions().stream().map(o -> o.getValue() + "=" + o.getLabel()
                    + (o.getScore() == null ? "" : "(" + o.getScore().stripTrailingZeros().toPlainString() + "分)"))
                    .collect(Collectors.joining(";"));
            } else if (it.getMin() != null || it.getMax() != null) {
                values = "正常范围 " + (it.getMin() == null ? "" : it.getMin()) + "~" + (it.getMax() == null ? "" : it.getMax());
            }
            Map<String, Object> m = var(varName(it), it.getTitle(), it.getType(), it.getUnit(), values, it.getTermCode());
            m.put("missing", "UNK=不知道;REFUSED=拒答;NA=未获取;空=未询问(跳题)");
            list.add(m);
        }
        return list;
    }

    private Map<String, Object> var(String name, String label, String type, String unit, String values, String term) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("variable", name);
        m.put("label", label);
        m.put("type", type);
        m.put("unit", unit);
        m.put("values", values);
        m.put("termCode", term);
        return m;
    }

    // ------------------------------------------------------------------ 数据集

    /**
     * @param format long | wide
     * @return 表头 + 行
     */
    public List<List<String>> dataset(Long planId, String format, boolean includeAll) {
        Data d = load(planId, !includeAll && properties.getResearch().isConsentOnly());
        List<String> base = List.of("pid", "gender", "age", "diag_code", "dept", "los", "vital_status", "group", "surgery_type");
        List<String> visit = List.of("days_after_discharge", "channel", "form_version", "risk_level", "total_score");
        List<String> vars = d.variables.stream().map(this::varName).toList();
        List<List<String>> rows = new ArrayList<>();
        Map<Long, List<FuTask>> byPatient = d.tasks.stream().collect(Collectors.groupingBy(FuTask::getPatientId,
            LinkedHashMap::new, Collectors.toList()));

        if ("wide".equalsIgnoreCase(format)) {
            List<String> header = new ArrayList<>(base);
            for (PlanNode n : d.nodes) {
                for (String c : visit) {
                    header.add(n.getTimepoint() + "_" + c);
                }
                for (String v : vars) {
                    header.add(n.getTimepoint() + "_" + v);
                }
            }
            rows.add(header);
            byPatient.forEach((pid, tasks) -> {
                FuPatient p = d.patients.get(pid);
                if (p == null) {
                    return;
                }
                List<String> row = new ArrayList<>(patientCols(p));
                Map<String, FuTask> byTp = tasks.stream().collect(Collectors.toMap(FuTask::getTimepoint, Function.identity(), (a, b) -> a));
                for (PlanNode n : d.nodes) {
                    FuTask t = byTp.get(n.getTimepoint());
                    FuRecord r = t == null ? null : d.records.get(t.getRecordId());
                    row.addAll(visitCols(p, t, r));
                    row.addAll(varCols(d.variables, r));
                }
                rows.add(row);
            });
        } else {
            List<String> header = new ArrayList<>(base);
            header.add("timepoint");
            header.addAll(visit);
            header.addAll(vars);
            rows.add(header);
            byPatient.forEach((pid, tasks) -> {
                FuPatient p = d.patients.get(pid);
                if (p == null) {
                    return;
                }
                for (FuTask t : tasks) {
                    FuRecord r = d.records.get(t.getRecordId());
                    if (r == null) {
                        continue;
                    }
                    List<String> row = new ArrayList<>(patientCols(p));
                    row.add(t.getTimepoint());
                    row.addAll(visitCols(p, t, r));
                    row.addAll(varCols(d.variables, r));
                    rows.add(row);
                }
            });
        }
        return rows;
    }

    private List<String> patientCols(FuPatient p) {
        Integer age = p.getBirthDate() == null ? null
            : Period.between(p.getBirthDate(), p.getDischargeDate() == null ? java.time.LocalDate.now() : p.getDischargeDate()).getYears();
        Long los = p.getAdmissionDate() == null || p.getDischargeDate() == null ? null
            : ChronoUnit.DAYS.between(p.getAdmissionDate(), p.getDischargeDate());
        return List.of(pseudonym(p.getId()), s(p.getGender()), s(age), s(p.getDiagCode()), s(p.getDeptName()), s(los), s(p.getStatus()),
            s(p.getStudyGroup()), s(p.getSurgeryType()));
    }

    private List<String> visitCols(FuPatient p, FuTask t, FuRecord r) {
        if (t == null || r == null) {
            return List.of("", "", "", "", "");
        }
        LocalDateTime at = r.getEndTime() != null ? r.getEndTime() : r.getStartTime();
        Long days = p.getDischargeDate() == null || at == null ? null : ChronoUnit.DAYS.between(p.getDischargeDate(), at.toLocalDate());
        return List.of(s(days), s(r.getChannel()), s(r.getFormVersion()), s(r.getRiskLevel()),
            r.getTotalScore() == null ? "" : r.getTotalScore().stripTrailingZeros().toPlainString());
    }

    private List<String> varCols(List<FormItem> variables, FuRecord r) {
        Map<String, Answer> answers = r == null ? Map.of() : FormSupport.answers(r.getAnswers());
        List<String> cols = new ArrayList<>();
        for (FormItem it : variables) {
            Answer a = answers.get(it.getCode());
            cols.add(a == null ? "" : s(a.getValue()));
        }
        return cols;
    }

    // ------------------------------------------------------------------ 队列概览

    public Map<String, Object> overview(Long planId, String timepoint) {
        Data d = load(planId, false);
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> tps = new ArrayList<>();
        for (PlanNode n : d.nodes) {
            List<FuTask> list = d.tasks.stream().filter(t -> n.getTimepoint().equals(t.getTimepoint())).toList();
            long done = list.stream().filter(t -> DONE.contains(t.getStatus())).count();
            long lost = list.stream().filter(t -> FuConstants.TASK_LOST.equals(t.getStatus())).count();
            long cancelled = list.stream().filter(t -> FuConstants.TASK_CANCELLED.equals(t.getStatus())).count();
            long open = list.size() - done - lost - cancelled;
            long matured = list.stream().filter(t -> DONE.contains(t.getStatus()) || FuConstants.TASK_LOST.equals(t.getStatus())
                || t.getDeadline() != null && t.getDeadline().isBefore(now)).count();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("timepoint", n.getTimepoint());
            m.put("name", n.getName());
            m.put("offsetDays", n.getOffsetDays());
            m.put("total", list.size());
            m.put("completed", done);
            m.put("lost", lost);
            m.put("cancelled", cancelled);
            m.put("inProgress", open);
            m.put("retentionRate", matured == 0 ? null : Math.round(done * 1000.0 / matured) / 10.0);
            tps.add(m);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("planName", d.plan.getPlanName());
        result.put("patients", d.patients.size());
        result.put("consented", d.patients.values().stream().filter(p -> "1".equals(p.getResearchConsent())).count());
        result.put("deceased", d.patients.values().stream().filter(p -> "3".equals(p.getStatus())).count());
        result.put("timepoints", tps);

        String tp = StringUtils.defaultIfBlank(timepoint, d.nodes.isEmpty() ? null : d.nodes.get(0).getTimepoint());
        List<Map<String, Answer>> answerSets = d.tasks.stream()
            .filter(t -> tp != null && tp.equals(t.getTimepoint()) && t.getRecordId() != null)
            .map(t -> d.records.get(t.getRecordId())).filter(java.util.Objects::nonNull)
            .map(r -> FormSupport.answers(r.getAnswers())).toList();
        List<Map<String, Object>> stats = new ArrayList<>();
        for (FormItem it : d.variables) {
            stats.add(describe(it, answerSets));
        }
        result.put("timepoint", tp);
        result.put("n", answerSets.size());
        result.put("variables", stats);
        return result;
    }

    private Map<String, Object> describe(FormItem it, List<Map<String, Answer>> sets) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("variable", varName(it));
        m.put("label", it.getTitle());
        m.put("type", it.getType());
        List<Answer> answers = sets.stream().map(s -> s.get(it.getCode())).filter(java.util.Objects::nonNull).toList();
        Set<String> missingCodes = new java.util.HashSet<>(List.of(FuConstants.MISSING_UNKNOWN, FuConstants.MISSING_REFUSED, FuConstants.MISSING_NOT_ASKED));
        long missing = answers.stream().filter(a -> missingCodes.contains(a.getValue())).count();
        m.put("answered", answers.size() - missing);
        m.put("missing", missing);
        m.put("abnormal", answers.stream().filter(a -> StringUtils.isNotBlank(a.getAbnormal())).count());
        if ("NUMBER".equals(it.getType()) || "SCALE".equals(it.getType())) {
            List<BigDecimal> nums = answers.stream().map(Answer::getNumber).filter(java.util.Objects::nonNull).sorted().toList();
            if (!nums.isEmpty()) {
                double mean = nums.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0);
                double sd = nums.size() < 2 ? 0 : Math.sqrt(nums.stream().mapToDouble(x -> Math.pow(x.doubleValue() - mean, 2)).sum() / (nums.size() - 1));
                m.put("mean", round(mean));
                m.put("sd", round(sd));
                m.put("median", nums.size() % 2 == 1 ? nums.get(nums.size() / 2)
                    : nums.get(nums.size() / 2 - 1).add(nums.get(nums.size() / 2)).divide(BigDecimal.TWO, 2, RoundingMode.HALF_UP));
                m.put("min", nums.get(0));
                m.put("max", nums.get(nums.size() - 1));
            }
        } else if (!"TEXT".equals(it.getType())) {
            Map<String, Long> dist = new LinkedHashMap<>();
            List<FormOption> opts = it.getOptions() == null || it.getOptions().isEmpty() ? List.of() : it.getOptions();
            for (FormOption o : opts) {
                dist.put(o.getLabel(), 0L);
            }
            for (Answer a : answers) {
                if (missingCodes.contains(a.getValue())) {
                    continue;
                }
                if (a.getLabel() != null && a.getValues() != null) {
                    for (String v : a.getValues()) {
                        String label = opts.stream().filter(o -> v.equals(o.getValue())).map(FormOption::getLabel).findFirst().orElse(v);
                        dist.merge(label, 1L, Long::sum);
                    }
                } else {
                    dist.merge(StringUtils.defaultIfBlank(a.getLabel(), a.getValue()), 1L, Long::sum);
                }
            }
            m.put("distribution", dist);
        }
        return m;
    }

    private double round(double v) {
        return Math.round(v * 100) / 100.0;
    }

    // ------------------------------------------------------------------ 患者端智能体干预数据

    /**
     * 智能体干预过程数据（长格式）：打卡（疼痛 NRS / 用药 / 锻炼 / 情绪）、问答、宣教阅读。
     * 每行带研究分组与距手术小时数，可直接做 GEE / 重复测量分析与干预依从性分析。
     *
     * @param kind checkin | chat | reading
     */
    public List<List<String>> agentData(String kind, String cohortTag, boolean includeAll) {
        boolean consentOnly = !includeAll && properties.getResearch().isConsentOnly();
        List<FuPatient> patients = patientMapper.selectList(Wrappers.<FuPatient>lambdaQuery()
            .like(StringUtils.isNotBlank(cohortTag), FuPatient::getCohortTags, cohortTag)
            .eq(consentOnly, FuPatient::getResearchConsent, "1"));
        Map<Long, FuPatient> pm = patients.stream().collect(Collectors.toMap(FuPatient::getId, Function.identity()));
        List<List<String>> rows = new ArrayList<>();
        if (pm.isEmpty()) {
            rows.add(List.of("pid"));
            return rows;
        }
        switch (kind) {
            case "chat" -> {
                rows.add(List.of("pid", "group", "surgery_type", "hours_after_surgery", "question", "mode", "pmt_dimensions", "helpful", "time"));
                chatLogMapper.selectList(Wrappers.<org.dromara.followup.domain.FuChatLog>lambdaQuery()
                        .in(org.dromara.followup.domain.FuChatLog::getPatientId, pm.keySet())
                        .orderByAsc(org.dromara.followup.domain.FuChatLog::getId))
                    .forEach(c -> {
                        FuPatient p = pm.get(c.getPatientId());
                        rows.add(List.of(pseudonym(p.getId()), s(p.getStudyGroup()), s(p.getSurgeryType()), s(c.getHoursAfterSurgery()),
                            s(c.getQuestion()), s(c.getMode()), s(c.getPmtDimensions()), s(c.getHelpful()), s(c.getCreateTime())));
                    });
            }
            case "reading" -> {
                Map<Long, FuEducation> edu = educationMapper.selectList(Wrappers.<FuEducation>lambdaQuery()
                        .select(FuEducation::getId, FuEducation::getPmtDimension, FuEducation::getCategory))
                    .stream().collect(Collectors.toMap(FuEducation::getId, Function.identity()));
                rows.add(List.of("pid", "group", "education_id", "title", "pmt_dimension", "source", "send_time", "first_read_time", "read_count"));
                educationRecordMapper.selectList(Wrappers.<FuEducationRecord>lambdaQuery()
                        .in(FuEducationRecord::getPatientId, pm.keySet()).orderByAsc(FuEducationRecord::getId))
                    .forEach(r -> {
                        FuPatient p = pm.get(r.getPatientId());
                        FuEducation e = edu.get(r.getEducationId());
                        rows.add(List.of(pseudonym(p.getId()), s(p.getStudyGroup()), s(r.getEducationId()), s(r.getTitle()),
                            e == null ? "" : s(e.getPmtDimension()), s(r.getSource()), s(r.getSendTime()), s(r.getReadTime()), s(r.getReadCount())));
                    });
            }
            default -> {
                rows.add(List.of("pid", "group", "surgery_type", "type", "score", "done", "hours_after_surgery", "time"));
                checkinMapper.selectList(Wrappers.<FuCheckin>lambdaQuery()
                        .in(FuCheckin::getPatientId, pm.keySet()).orderByAsc(FuCheckin::getCheckinTime))
                    .forEach(c -> {
                        FuPatient p = pm.get(c.getPatientId());
                        rows.add(List.of(pseudonym(p.getId()), s(p.getStudyGroup()), s(p.getSurgeryType()), s(c.getCheckinType()),
                            c.getScore() == null ? "" : c.getScore().stripTrailingZeros().toPlainString(), s(c.getDone()),
                            s(c.getHoursAfterSurgery()), s(c.getCheckinTime())));
                    });
            }
        }
        return rows;
    }

    // ------------------------------------------------------------------ 加载

    private Data load(Long planId, boolean consentOnly) {
        FuPlan plan = planMapper.selectById(planId);
        if (plan == null) {
            throw new ServiceException("随访计划不存在");
        }
        List<PlanNode> nodes = FormSupport.nodes(plan.getNodes());
        Set<Long> formIds = nodes.stream().map(PlanNode::getFormId).collect(Collectors.toSet());
        Map<Long, FuForm> forms = formIds.isEmpty() ? Map.of()
            : formMapper.selectByIds(formIds).stream().collect(Collectors.toMap(FuForm::getId, Function.identity()));
        // 变量 = 计划内各表单题目的并集（按 varCode 去重，保持出现顺序）
        Map<String, FormItem> vars = new LinkedHashMap<>();
        for (PlanNode n : nodes) {
            FuForm f = forms.get(n.getFormId());
            if (f != null) {
                for (FormItem it : FormSupport.items(f.getItems())) {
                    vars.putIfAbsent(varName(it), it);
                }
            }
        }
        List<FuTask> tasks = taskMapper.selectList(Wrappers.<FuTask>lambdaQuery().eq(FuTask::getPlanId, planId)
            .orderByAsc(FuTask::getPatientId).orderByAsc(FuTask::getPlanTime));
        Set<Long> pids = tasks.stream().map(FuTask::getPatientId).collect(Collectors.toSet());
        Map<Long, FuPatient> patients = pids.isEmpty() ? new LinkedHashMap<>()
            : patientMapper.selectByIds(pids).stream()
            .filter(p -> !consentOnly || "1".equals(p.getResearchConsent()))
            .collect(Collectors.toMap(FuPatient::getId, Function.identity()));
        List<FuTask> kept = tasks.stream().filter(t -> patients.containsKey(t.getPatientId())).toList();
        Set<Long> rids = kept.stream().filter(t -> DONE.contains(t.getStatus())).map(FuTask::getRecordId)
            .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, FuRecord> records = rids.isEmpty() ? Map.of()
            : recordMapper.selectByIds(rids).stream().collect(Collectors.toMap(FuRecord::getId, Function.identity()));
        return new Data(plan, nodes, forms, kept, patients, records, new ArrayList<>(vars.values()));
    }

    private String varName(FormItem it) {
        return StringUtils.defaultIfBlank(it.getVarCode(), it.getCode());
    }

    /**
     * 假名化：HMAC-SHA256(盐, 患者ID) 截断 12 位。
     */
    public String pseudonym(Long id) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(properties.getResearch().getSalt().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] h = mac.doFinal(String.valueOf(id).getBytes(StandardCharsets.UTF_8));
            return "P" + HexFormat.of().formatHex(h).substring(0, 12).toUpperCase();
        } catch (Exception e) {
            throw new ServiceException("假名化失败");
        }
    }

    private static String s(Object o) {
        if (o instanceof java.time.LocalDateTime t) {
            return t.withNano(0).toString().replace('T', ' ');
        }
        return o == null ? "" : String.valueOf(o);
    }

    /**
     * 行转 CSV（RFC 4180）。
     */
    public static String toCsv(Collection<List<String>> rows) {
        StringBuilder sb = new StringBuilder("﻿");
        for (List<String> row : rows) {
            sb.append(row.stream().map(FuResearchService::escape).collect(Collectors.joining(","))).append("\r\n");
        }
        return sb.toString();
    }

    private static String escape(String v) {
        if (v == null) {
            return "";
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
