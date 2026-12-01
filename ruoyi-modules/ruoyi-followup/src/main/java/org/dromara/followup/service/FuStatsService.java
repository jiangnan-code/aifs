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

    /**
     * @param days 统计最近 N 天到期的任务
     */
    public Map<String, Object> dashboard(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        List<FuTask> tasks = taskMapper.selectList(Wrappers.<FuTask>lambdaQuery()
            .select(FuTask::getId, FuTask::getStatus, FuTask::getDeptName, FuTask::getChannel, FuTask::getRiskLevel,
                FuTask::getPlanTime, FuTask::getCompleteTime, FuTask::getAttempts)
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
