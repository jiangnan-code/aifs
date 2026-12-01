package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.followup.domain.FuAlert;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuAlertMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 随访运营看板统计（覆盖率 / 完成率 / 异常闭环 / 科室排名 / 趋势）。
 */
@Service
@RequiredArgsConstructor
public class FuStatsService {

    private final FuTaskMapper taskMapper;
    private final FuPatientMapper patientMapper;
    private final FuAlertMapper alertMapper;
    private final FuRecordMapper recordMapper;
    private final org.dromara.followup.mapper.FuFormMapper formMapper;
    private final org.dromara.followup.mapper.FuAnswerMapper answerMapper;

    /**
     * @param days 统计最近 N 天到期的任务
     */
    public Map<String, Object> dashboard(int days) {
        return dashboard(days, null);
    }

    /**
     * @param orgName 机构（医共体成员院），空表示全部
     */
    public Map<String, Object> dashboard(int days, String orgName) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        List<FuTask> tasks = taskMapper.selectList(Wrappers.<FuTask>lambdaQuery()
            .select(FuTask::getId, FuTask::getStatus, FuTask::getDeptName, FuTask::getChannel, FuTask::getRiskLevel,
                FuTask::getPlanTime, FuTask::getCompleteTime, FuTask::getAttempts, FuTask::getOrgName)
            .eq(org.dromara.common.core.utils.StringUtils.isNotBlank(orgName), FuTask::getOrgName, orgName)
            .between(FuTask::getPlanTime, from, now));
        List<FuTask> due = tasks.stream().filter(t -> !FuConstants.TASK_CANCELLED.equals(t.getStatus())).toList();
        long completed = due.stream().filter(t -> FuConstants.TASK_COMPLETED.equals(t.getStatus())).count();
        long escalated = due.stream().filter(t -> FuConstants.TASK_ESCALATED.equals(t.getStatus())).count();
        long lost = due.stream().filter(t -> FuConstants.TASK_LOST.equals(t.getStatus())).count();
        long attempted = due.stream().filter(t -> t.getAttempts() != null && t.getAttempts() > 0
            || !FuConstants.TASK_PENDING.equals(t.getStatus())).count();
        long abnormal = due.stream().filter(t -> FuConstants.riskRank(t.getRiskLevel()) >= 1).count();

        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("patients", patientMapper.selectCount(Wrappers.<FuPatient>lambdaQuery().eq(FuPatient::getStatus, "0")));
        kpi.put("due", due.size());
        kpi.put("completed", completed + escalated);
        kpi.put("coverageRate", rate(completed + escalated, due.size()));
        kpi.put("contactRate", rate(completed + escalated, attempted));
        kpi.put("lost", lost);
        kpi.put("abnormalRate", rate(abnormal, completed + escalated));
        kpi.put("todayPending", taskMapper.selectCount(Wrappers.<FuTask>lambdaQuery()
            .in(FuTask::getStatus, FuConstants.TASK_OPEN)
            .le(FuTask::getPlanTime, LocalDate.now().atTime(LocalTime.MAX))));

        List<FuAlert> openAlerts = alertMapper.selectList(Wrappers.<FuAlert>lambdaQuery()
            .select(FuAlert::getId, FuAlert::getAlertLevel, FuAlert::getDueTime)
            .ne(FuAlert::getStatus, FuConstants.ALERT_CLOSED));
        kpi.put("openAlerts", openAlerts.size());
        kpi.put("openHigh", openAlerts.stream().filter(a -> FuConstants.RISK_HIGH.equals(a.getAlertLevel())).count());
        kpi.put("overdueAlerts", openAlerts.stream().filter(a -> a.getDueTime() != null && a.getDueTime().isBefore(now)).count());
        // 异常闭环率：统计期内生成的工单中已关闭比例
        long alertsInRange = alertMapper.selectCount(Wrappers.<FuAlert>lambdaQuery().ge(FuAlert::getCreateTime, from));
        long closedInRange = alertMapper.selectCount(Wrappers.<FuAlert>lambdaQuery().ge(FuAlert::getCreateTime, from)
            .eq(FuAlert::getStatus, FuConstants.ALERT_CLOSED));
        kpi.put("alertCloseRate", rate(closedInRange, alertsInRange));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpi", kpi);

        // 科室排名
        List<Map<String, Object>> depts = new ArrayList<>();
        due.stream().collect(Collectors.groupingBy(t -> t.getDeptName() == null ? "未知" : t.getDeptName()))
            .forEach((dept, list) -> {
                long c = list.stream().filter(t -> FuConstants.TASK_COMPLETED.equals(t.getStatus())
                    || FuConstants.TASK_ESCALATED.equals(t.getStatus())).count();
                long ab = list.stream().filter(t -> FuConstants.riskRank(t.getRiskLevel()) >= 1).count();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("deptName", dept);
                m.put("due", list.size());
                m.put("completed", c);
                m.put("coverageRate", rate(c, list.size()));
                m.put("abnormal", ab);
                depts.add(m);
            });
        depts.sort((a, b) -> Integer.compare((Integer) b.get("due"), (Integer) a.get("due")));
        result.put("depts", depts);

        // 医共体：成员院排名
        List<Map<String, Object>> orgs = new ArrayList<>();
        due.stream().filter(t -> t.getOrgName() != null).collect(Collectors.groupingBy(FuTask::getOrgName))
            .forEach((org, list) -> {
                long c = list.stream().filter(t -> FuConstants.TASK_COMPLETED.equals(t.getStatus())
                    || FuConstants.TASK_ESCALATED.equals(t.getStatus())).count();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("orgName", org);
                m.put("due", list.size());
                m.put("completed", c);
                m.put("coverageRate", rate(c, list.size()));
                m.put("abnormal", list.stream().filter(t -> FuConstants.riskRank(t.getRiskLevel()) >= 1).count());
                orgs.add(m);
            });
        orgs.sort((a, b) -> Double.compare((Double) a.get("coverageRate"), (Double) b.get("coverageRate")));
        result.put("orgs", orgs);

        // 趋势
        Map<LocalDate, long[]> trend = new TreeMap<>();
        for (int i = 0; i < days; i++) {
            trend.put(LocalDate.now().minusDays(days - 1L - i), new long[3]);
        }
        for (FuTask t : due) {
            long[] v = trend.get(t.getPlanTime().toLocalDate());
            if (v == null) {
                continue;
            }
            v[0]++;
            if (FuConstants.TASK_COMPLETED.equals(t.getStatus()) || FuConstants.TASK_ESCALATED.equals(t.getStatus())) {
                v[1]++;
            }
            if (FuConstants.riskRank(t.getRiskLevel()) >= 1) {
                v[2]++;
            }
        }
        List<Map<String, Object>> trendList = new ArrayList<>();
        trend.forEach((d, v) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", d.toString());
            m.put("due", v[0]);
            m.put("completed", v[1]);
            m.put("abnormal", v[2]);
            trendList.add(m);
        });
        result.put("trend", trendList);

        result.put("channels", count(due.stream().map(FuTask::getChannel).toList()));
        result.put("status", count(tasks.stream().map(FuTask::getStatus).toList()));
        result.put("risk", count(due.stream().filter(t -> FuConstants.TASK_COMPLETED.equals(t.getStatus())
            || FuConstants.TASK_ESCALATED.equals(t.getStatus())).map(FuTask::getRiskLevel).toList()));
        result.put("alertTypes", count(alertMapper.selectList(Wrappers.<FuAlert>lambdaQuery()
            .select(FuAlert::getId, FuAlert::getAlertType).ge(FuAlert::getCreateTime, from)).stream().map(FuAlert::getAlertType).toList()));
        result.put("sentiment", count(recordMapper.selectList(Wrappers.<FuRecord>lambdaQuery()
            .select(FuRecord::getId, FuRecord::getSentiment).ge(FuRecord::getStartTime, from).ne(FuRecord::getChannel, FuConstants.CH_SIMULATION))
            .stream().map(FuRecord::getSentiment).toList()));
        return result;
    }

    /**
     * 满意度分析：满意度类表单的总体满意率、科室排名、各题平均分（5 分制，4 分及以上计为满意）。
     */
    public Map<String, Object> satisfaction(int days) {
        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        List<Long> formIds = formMapper.selectList(Wrappers.<org.dromara.followup.domain.FuForm>lambdaQuery()
                .select(org.dromara.followup.domain.FuForm::getId)
                .eq(org.dromara.followup.domain.FuForm::getFormType, "SATISFACTION"))
            .stream().map(org.dromara.followup.domain.FuForm::getId).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        if (formIds.isEmpty()) {
            result.put("total", 0);
            return result;
        }
        List<org.dromara.followup.domain.FuAnswer> rows = answerMapper.selectList(
            Wrappers.<org.dromara.followup.domain.FuAnswer>lambdaQuery()
                .in(org.dromara.followup.domain.FuAnswer::getFormId, formIds)
                .ge(org.dromara.followup.domain.FuAnswer::getCreateTime, from)
                .isNotNull(org.dromara.followup.domain.FuAnswer::getScore));
        Map<Long, String> deptByTask = new LinkedHashMap<>();
        java.util.Set<Long> taskIds = rows.stream().map(org.dromara.followup.domain.FuAnswer::getTaskId)
            .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        if (!taskIds.isEmpty()) {
            taskMapper.selectByIds(taskIds).forEach(t -> deptByTask.put(t.getId(), t.getDeptName() == null ? "未知" : t.getDeptName()));
        }
        long satisfied = rows.stream().filter(r -> r.getScore().doubleValue() >= 4).count();
        result.put("total", rows.stream().map(org.dromara.followup.domain.FuAnswer::getRecordId).distinct().count());
        result.put("answers", rows.size());
        result.put("satisfiedRate", rate(satisfied, rows.size()));
        result.put("avgScore", rows.isEmpty() ? null
            : Math.round(rows.stream().mapToDouble(r -> r.getScore().doubleValue()).average().orElse(0) * 100) / 100.0);
        List<Map<String, Object>> depts = new ArrayList<>();
        rows.stream().collect(Collectors.groupingBy(r -> deptByTask.getOrDefault(r.getTaskId(), "未知")))
            .forEach((dept, list) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("deptName", dept);
                m.put("patients", list.stream().map(org.dromara.followup.domain.FuAnswer::getRecordId).distinct().count());
                m.put("avgScore", Math.round(list.stream().mapToDouble(r -> r.getScore().doubleValue()).average().orElse(0) * 100) / 100.0);
                m.put("satisfiedRate", rate(list.stream().filter(r -> r.getScore().doubleValue() >= 4).count(), list.size()));
                depts.add(m);
            });
        depts.sort((a, b) -> Double.compare((Double) a.get("satisfiedRate"), (Double) b.get("satisfiedRate")));
        result.put("depts", depts);
        List<Map<String, Object>> items = new ArrayList<>();
        rows.stream().collect(Collectors.groupingBy(org.dromara.followup.domain.FuAnswer::getVarCode, LinkedHashMap::new, Collectors.toList()))
            .forEach((v, list) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("variable", v);
                m.put("n", list.size());
                m.put("avgScore", Math.round(list.stream().mapToDouble(r -> r.getScore().doubleValue()).average().orElse(0) * 100) / 100.0);
                m.put("satisfiedRate", rate(list.stream().filter(r -> r.getScore().doubleValue() >= 4).count(), list.size()));
                items.add(m);
            });
        result.put("items", items);
        // 不满意原话（评分 ≤2）供医患办回访
        result.put("complaints", rows.stream().filter(r -> r.getScore().doubleValue() <= 2)
            .map(r -> Map.of("dept", deptByTask.getOrDefault(r.getTaskId(), "未知"), "variable", r.getVarCode(),
                "label", String.valueOf(r.getAnswerLabel()), "raw", String.valueOf(r.getRaw())))
            .limit(50).toList());
        return result;
    }

    /**
     * 月度随访质量报表（按机构 + 科室），用于院内质控会议与评审材料。
     */
    public List<List<String>> monthlyReport(java.time.YearMonth month) {
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay();
        List<FuTask> tasks = taskMapper.selectList(Wrappers.<FuTask>lambdaQuery()
            .select(FuTask::getId, FuTask::getOrgName, FuTask::getDeptName, FuTask::getStatus, FuTask::getRiskLevel, FuTask::getChannel)
            // 只统计已到期的任务，月中导出时不把未来任务计入应访
            .ge(FuTask::getPlanTime, from).lt(FuTask::getPlanTime, to.isBefore(LocalDateTime.now()) ? to : LocalDateTime.now())
            .ne(FuTask::getStatus, FuConstants.TASK_CANCELLED));
        List<FuAlert> alerts = alertMapper.selectList(Wrappers.<FuAlert>lambdaQuery()
            .select(FuAlert::getId, FuAlert::getOrgName, FuAlert::getDeptName, FuAlert::getStatus, FuAlert::getAlertLevel,
                FuAlert::getCreateTime, FuAlert::getHandleTime, FuAlert::getDueTime)
            .ge(FuAlert::getCreateTime, from).lt(FuAlert::getCreateTime, to));
        java.util.function.Function<String, String> nz = s -> s == null ? "未知" : s;
        Map<String, List<FuTask>> tByKey = tasks.stream().collect(Collectors.groupingBy(t -> nz.apply(t.getOrgName()) + "|" + nz.apply(t.getDeptName()), TreeMap::new, Collectors.toList()));
        Map<String, List<FuAlert>> aByKey = alerts.stream().collect(Collectors.groupingBy(a -> nz.apply(a.getOrgName()) + "|" + nz.apply(a.getDeptName())));
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("月份", "机构", "科室", "应访", "完成", "覆盖率%", "AI电话完成", "短信自填完成", "人工完成", "失访", "异常人次",
            "工单数", "高危工单", "已关闭", "闭环率%", "超时关闭", "平均处置时长(小时)"));
        java.util.Set<String> keys = new java.util.TreeSet<>(tByKey.keySet());
        keys.addAll(aByKey.keySet());
        for (String key : keys) {
            List<FuTask> ts = tByKey.getOrDefault(key, List.of());
            List<FuAlert> as = aByKey.getOrDefault(key, List.of());
            java.util.function.Predicate<FuTask> done = t -> FuConstants.TASK_COMPLETED.equals(t.getStatus()) || FuConstants.TASK_ESCALATED.equals(t.getStatus());
            long completed = ts.stream().filter(done).count();
            long closed = as.stream().filter(a -> FuConstants.ALERT_CLOSED.equals(a.getStatus())).count();
            long overdue = as.stream().filter(a -> a.getHandleTime() != null && a.getDueTime() != null && a.getHandleTime().isAfter(a.getDueTime())).count();
            double avgHours = as.stream().filter(a -> a.getHandleTime() != null && a.getCreateTime() != null)
                .mapToLong(a -> java.time.Duration.between(a.getCreateTime(), a.getHandleTime()).toMinutes()).average().orElse(0) / 60.0;
            String[] kp = key.split("\\|", 2);
            rows.add(List.of(month.toString(), kp[0], kp[1], String.valueOf(ts.size()), String.valueOf(completed),
                String.valueOf(rate(completed, ts.size())),
                String.valueOf(ts.stream().filter(done).filter(t -> FuConstants.CH_AI_CALL.equals(t.getChannel())).count()),
                String.valueOf(ts.stream().filter(done).filter(t -> FuConstants.CH_SMS_FORM.equals(t.getChannel())).count()),
                String.valueOf(ts.stream().filter(done).filter(t -> FuConstants.CH_MANUAL.equals(t.getChannel())).count()),
                String.valueOf(ts.stream().filter(t -> FuConstants.TASK_LOST.equals(t.getStatus())).count()),
                String.valueOf(ts.stream().filter(t -> FuConstants.riskRank(t.getRiskLevel()) >= 1).count()),
                String.valueOf(as.size()),
                String.valueOf(as.stream().filter(a -> FuConstants.RISK_HIGH.equals(a.getAlertLevel())).count()),
                String.valueOf(closed), String.valueOf(rate(closed, as.size())), String.valueOf(overdue),
                String.valueOf(Math.round(avgHours * 10) / 10.0)));
        }
        return rows;
    }

    private Map<String, Long> count(List<String> values) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (String v : values) {
            m.merge(v == null ? "UNKNOWN" : v, 1L, Long::sum);
        }
        return m;
    }

    private static double rate(long a, long b) {
        return b == 0 ? 0 : Math.round(a * 1000.0 / b) / 10.0;
    }
}
