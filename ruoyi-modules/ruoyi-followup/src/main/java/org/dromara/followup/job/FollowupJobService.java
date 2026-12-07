package org.dromara.followup.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.engine.HealthPlanEngine;
import org.dromara.followup.mapper.*;
import org.dromara.followup.support.RemindSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.dromara.common.core.utils.StreamUtils;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

/**
 * 随访定时任务业务逻辑（由 SnailJob 执行器调用，也可在后台手动触发）
 *
 * @author followup
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FollowupJobService {

    private static final int BATCH = 500;

    private final FuPatientPlanMapper patientPlanMapper;
    private final FuPatientMapper patientMapper;
    private final FuPlanDrugMapper planDrugMapper;
    private final FuPlanExerciseMapper planExerciseMapper;
    private final FuPlanDietMapper planDietMapper;
    private final FuVisitRecordMapper visitRecordMapper;
    private final FuRemindMapper remindMapper;
    private final HealthPlanEngine engine;
    private final RemindSender remindSender;

    /**
     * 滚动生成周期随访任务：为所有进行中的方案补齐未来 90 天的任务（幂等）
     *
     * @return 生成任务数
     */
    public int rollingGenerate() {
        int total = 0;
        long lastId = 0L;
        while (true) {
            List<FuPatientPlan> plans = patientPlanMapper.selectList(QueryBuilder.lambda(FuPatientPlan.class)
                .eq(FuPatientPlan::getStatus, FollowupConstants.PLAN_ACTIVE)
                .gt(FuPatientPlan::getId, lastId)
                .orderByAsc(FuPatientPlan::getId)
                .last("limit " + BATCH)
                .build());
            if (plans.isEmpty()) {
                break;
            }
            for (FuPatientPlan plan : plans) {
                try {
                    total += engine.generate(plan);
                } catch (Exception e) {
                    log.error("滚动生成随访任务失败 planId={}", plan.getId(), e);
                }
            }
            lastId = plans.get(plans.size() - 1).getId();
        }
        return total;
    }

    /**
     * 生成当日用药/运动/饮食提醒，以及明日复诊提醒（幂等）
     *
     * @return 生成提醒数
     */
    public int dailyReminds() {
        LocalDate today = LocalDate.now();
        int total = 0;
        long lastId = 0L;
        // 同一组别的用药/运动/饮食方案在本次任务内只查询一次
        Map<Long, List<GroupItem>> groupCache = new HashMap<>();
        while (true) {
            List<FuPatientPlan> plans = patientPlanMapper.selectList(QueryBuilder.lambda(FuPatientPlan.class)
                .eq(FuPatientPlan::getStatus, FollowupConstants.PLAN_ACTIVE)
                .le(FuPatientPlan::getStartDate, today)
                .gt(FuPatientPlan::getId, lastId)
                .orderByAsc(FuPatientPlan::getId)
                .last("limit " + BATCH)
                .build());
            if (plans.isEmpty()) {
                break;
            }
            Map<Long, FuPatient> patients = loadPatients(StreamUtils.toSet(plans, FuPatientPlan::getPatientId));
            List<FuRemind> reminds = new ArrayList<>();
            for (FuPatientPlan plan : plans) {
                FuPatient patient = patients.get(plan.getPatientId());
                if (patient == null || patient.getUserId() == null || plan.getGroupId() == null) {
                    continue;
                }
                for (GroupItem item : groupCache.computeIfAbsent(plan.getGroupId(), this::loadGroupItems)) {
                    if (item.durationDays() != null && plan.getStartDate().plusDays(item.durationDays()).isBefore(today)) {
                        continue;
                    }
                    addTimes(reminds, patient, item.type(), item.bizId(), item.times(), item.title(), item.content());
                }
            }
            total += saveNew(reminds);
            lastId = plans.get(plans.size() - 1).getId();
        }
        // 复诊提醒：下次复诊日期为明天
        List<FuVisitRecord> visitList = visitRecordMapper.selectList(QueryBuilder.lambda(FuVisitRecord.class)
            .eq(FuVisitRecord::getNextVisitDate, today.plusDays(1)).build());
        Map<Long, FuPatient> visitPatients = loadPatients(StreamUtils.toSet(visitList, FuVisitRecord::getPatientId));
        List<FuRemind> visits = new ArrayList<>();
        for (FuVisitRecord v : visitList) {
            FuPatient patient = visitPatients.get(v.getPatientId());
            if (patient == null || patient.getUserId() == null) {
                continue;
            }
            visits.add(build(patient, FollowupConstants.REMIND_VISIT, v.getId(), LocalDateTime.of(today, LocalTime.of(18, 0)),
                "复诊提醒", "您预约了明天（" + v.getNextVisitDate() + "）在" + StringUtils.defaultString(v.getHospital()) + "复诊"));
        }
        total += saveNew(visits);
        return total;
    }

    /**
     * 组别下需要每日提醒的方案项
     */
    private record GroupItem(String type, Long bizId, String times, String title, String content, Integer durationDays) {
    }

    private List<GroupItem> loadGroupItems(Long groupId) {
        List<GroupItem> items = new ArrayList<>();
        for (FuPlanDrug d : planDrugMapper.selectList(QueryBuilder.lambda(FuPlanDrug.class)
            .eq(FuPlanDrug::getGroupId, groupId).eq(FuPlanDrug::getStatus, FollowupConstants.ENABLE).build())) {
            items.add(new GroupItem(FollowupConstants.REMIND_DRUG, d.getId(), d.getRemindTime(), "用药提醒",
                d.getDrugName() + " " + StringUtils.defaultString(d.getDosage()) + " " + StringUtils.defaultString(d.getUsageMethod()), d.getDurationDays()));
        }
        for (FuPlanExercise e : planExerciseMapper.selectList(QueryBuilder.lambda(FuPlanExercise.class)
            .eq(FuPlanExercise::getGroupId, groupId).eq(FuPlanExercise::getStatus, FollowupConstants.ENABLE).build())) {
            items.add(new GroupItem(FollowupConstants.REMIND_EXERCISE, e.getId(), e.getRemindTime(), "运动提醒",
                e.getExerciseName() + " " + StringUtils.defaultString(e.getDuration()), null));
        }
        for (FuPlanDiet d : planDietMapper.selectList(QueryBuilder.lambda(FuPlanDiet.class)
            .eq(FuPlanDiet::getGroupId, groupId).eq(FuPlanDiet::getStatus, FollowupConstants.ENABLE).build())) {
            items.add(new GroupItem(FollowupConstants.REMIND_DIET, d.getId(), d.getRemindTime(), "饮食提醒", d.getDietDesc(), null));
        }
        return items;
    }

    private Map<Long, FuPatient> loadPatients(Set<Long> ids) {
        ids.remove(null);
        return ids.isEmpty() ? Map.of() : StreamUtils.toIdentityMap(patientMapper.selectByIds(ids), FuPatient::getId);
    }

    private void addTimes(List<FuRemind> list, FuPatient patient, String type, Long bizId, String times, String title, String content) {
        if (StringUtils.isBlank(times)) {
            return;
        }
        for (String t : times.split("[,，]")) {
            try {
                LocalTime time = LocalTime.parse(t.trim().length() == 4 ? "0" + t.trim() : t.trim());
                list.add(build(patient, type, bizId, LocalDateTime.of(LocalDate.now(), time), title, content));
            } catch (DateTimeParseException e) {
                log.warn("提醒时间格式错误：{}", t);
            }
        }
    }

    private static FuRemind build(FuPatient patient, String type, Long bizId, LocalDateTime at, String title, String content) {
        FuRemind r = new FuRemind();
        r.setPatientId(patient.getId());
        r.setUserId(patient.getUserId());
        r.setRemindType(type);
        r.setBizId(bizId);
        r.setRemindTime(at);
        r.setTitle(title);
        r.setContent(content);
        r.setSendStatus(FollowupConstants.SEND_WAIT);
        return r;
    }

    /**
     * 按（患者、类型、业务ID、提醒时间）去重后保存
     */
    private int saveNew(List<FuRemind> reminds) {
        if (reminds.isEmpty()) {
            return 0;
        }
        // 一次查询本批患者在相关时间范围内已有的提醒，内存去重后批量插入
        LocalDateTime min = reminds.stream().map(FuRemind::getRemindTime).min(LocalDateTime::compareTo).orElseThrow();
        LocalDateTime max = reminds.stream().map(FuRemind::getRemindTime).max(LocalDateTime::compareTo).orElseThrow();
        Set<String> exist = StreamUtils.toSet(remindMapper.selectList(QueryBuilder.lambda(FuRemind.class)
            .in(FuRemind::getPatientId, StreamUtils.toSet(reminds, FuRemind::getPatientId))
            .between(FuRemind::getRemindTime, min, max)
            .build()), FollowupJobService::remindKey);
        List<FuRemind> adds = new ArrayList<>();
        for (FuRemind r : reminds) {
            if (exist.add(remindKey(r))) {
                adds.add(r);
            }
        }
        if (!adds.isEmpty()) {
            remindMapper.insertBatch(adds);
        }
        return adds.size();
    }

    private static String remindKey(FuRemind r) {
        return r.getPatientId() + "|" + r.getRemindType() + "|" + r.getBizId() + "|" + r.getRemindTime();
    }

    /**
     * 发送到期提醒；未注册账号的患者提醒标记失败，过期超过 3 天的不再发送
     *
     * @return 发送成功数
     */
    public int dispatch() {
        LocalDateTime now = LocalDateTime.now();
        List<FuRemind> due = remindMapper.selectList(QueryBuilder.lambda(FuRemind.class)
            .eq(FuRemind::getSendStatus, FollowupConstants.SEND_WAIT)
            .le(FuRemind::getRemindTime, now)
            .orderByAsc(FuRemind::getRemindTime)
            .last("limit " + BATCH)
            .build());
        int sent = 0;
        Map<Long, FuPatient> patients = loadPatients(StreamUtils.toSet(StreamUtils.filter(due, r -> r.getUserId() == null), FuRemind::getPatientId));
        for (FuRemind r : due) {
            if (r.getUserId() == null && r.getPatientId() != null) {
                FuPatient p = patients.get(r.getPatientId());
                r.setUserId(p == null ? null : p.getUserId());
            }
            boolean ok = !r.getRemindTime().isBefore(now.minusDays(3)) && remindSender.send(r);
            FuRemind update = new FuRemind();
            update.setId(r.getId());
            update.setUserId(r.getUserId());
            update.setSendStatus(ok ? FollowupConstants.SEND_DONE : FollowupConstants.SEND_FAIL);
            update.setSendTime(now);
            remindMapper.updateById(update);
            if (ok) {
                sent++;
            }
        }
        return sent;
    }
}
