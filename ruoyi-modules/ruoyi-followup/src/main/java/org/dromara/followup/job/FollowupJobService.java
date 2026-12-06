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
            for (FuPatientPlan plan : plans) {
                FuPatient patient = patientMapper.selectById(plan.getPatientId());
                if (patient == null || patient.getUserId() == null) {
                    continue;
                }
                List<FuRemind> reminds = new ArrayList<>();
                for (FuPlanDrug d : planDrugMapper.selectList(QueryBuilder.lambda(FuPlanDrug.class)
                    .eq(FuPlanDrug::getGroupId, plan.getGroupId()).eq(FuPlanDrug::getStatus, FollowupConstants.ENABLE).build())) {
                    if (d.getDurationDays() != null && plan.getStartDate().plusDays(d.getDurationDays()).isBefore(today)) {
                        continue;
                    }
                    addTimes(reminds, patient, FollowupConstants.REMIND_DRUG, d.getId(), d.getRemindTime(), "用药提醒",
                        d.getDrugName() + " " + StringUtils.defaultString(d.getDosage()) + " " + StringUtils.defaultString(d.getUsageMethod()));
                }
                for (FuPlanExercise e : planExerciseMapper.selectList(QueryBuilder.lambda(FuPlanExercise.class)
                    .eq(FuPlanExercise::getGroupId, plan.getGroupId()).eq(FuPlanExercise::getStatus, FollowupConstants.ENABLE).build())) {
                    addTimes(reminds, patient, FollowupConstants.REMIND_EXERCISE, e.getId(), e.getRemindTime(), "运动提醒",
                        e.getExerciseName() + " " + StringUtils.defaultString(e.getDuration()));
                }
                for (FuPlanDiet d : planDietMapper.selectList(QueryBuilder.lambda(FuPlanDiet.class)
                    .eq(FuPlanDiet::getGroupId, plan.getGroupId()).eq(FuPlanDiet::getStatus, FollowupConstants.ENABLE).build())) {
                    addTimes(reminds, patient, FollowupConstants.REMIND_DIET, d.getId(), d.getRemindTime(), "饮食提醒", d.getDietDesc());
                }
                total += saveNew(reminds);
            }
            lastId = plans.get(plans.size() - 1).getId();
        }
        // 复诊提醒：下次复诊日期为明天
        List<FuRemind> visits = new ArrayList<>();
        for (FuVisitRecord v : visitRecordMapper.selectList(QueryBuilder.lambda(FuVisitRecord.class)
            .eq(FuVisitRecord::getNextVisitDate, today.plusDays(1)).build())) {
            FuPatient patient = patientMapper.selectById(v.getPatientId());
            if (patient == null || patient.getUserId() == null) {
                continue;
            }
            visits.add(build(patient, FollowupConstants.REMIND_VISIT, v.getId(), LocalDateTime.of(today, LocalTime.of(18, 0)),
                "复诊提醒", "您预约了明天（" + v.getNextVisitDate() + "）在" + StringUtils.defaultString(v.getHospital()) + "复诊"));
        }
        total += saveNew(visits);
        return total;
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
        int count = 0;
        for (FuRemind r : reminds) {
            boolean exist = remindMapper.exists(QueryBuilder.lambda(FuRemind.class)
                .eq(FuRemind::getPatientId, r.getPatientId())
                .eq(FuRemind::getRemindType, r.getRemindType())
                .eq(FuRemind::getBizId, r.getBizId())
                .eq(FuRemind::getRemindTime, r.getRemindTime())
                .build());
            if (!exist) {
                remindMapper.insert(r);
                count++;
            }
        }
        return count;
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
        for (FuRemind r : due) {
            if (r.getUserId() == null && r.getPatientId() != null) {
                FuPatient p = patientMapper.selectById(r.getPatientId());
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
