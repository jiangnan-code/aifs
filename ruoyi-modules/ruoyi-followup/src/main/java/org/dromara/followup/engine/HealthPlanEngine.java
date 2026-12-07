package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.dto.PlanAssignBo;
import org.dromara.followup.mapper.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 健康方案引擎：分配、切换、取消健康方案，并按随访方案自动生成随访任务与提醒。
 * <p>
 * 任务生成规则：
 * <ul>
 *     <li>单次随访：计划时间 = 方案开始日期 + 首次随访天数</li>
 *     <li>周期随访：第 n 次计划时间 = 开始日期 + 首次随访天数 + (n-1) × 周期间隔，最多生成 times 次（0 为不限）</li>
 *     <li>只生成 {@link FollowupConstants#ROLLING_DAYS} 天内的任务，之后由每日定时任务滚动补齐</li>
 *     <li>生效条件不满足时整条随访方案不生效；前置条件在生成每次任务前判断</li>
 * </ul>
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HealthPlanEngine {

    /**
     * 随访任务默认计划执行时刻
     */
    private static final LocalTime TASK_TIME = LocalTime.of(9, 0);

    private final FuPatientPlanMapper patientPlanMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuPatientMapper patientMapper;
    private final FuProjectMapper projectMapper;
    private final FuProjectGroupMapper groupMapper;
    private final FuPlanFollowupMapper planFollowupMapper;
    private final FuPlanFollowupFormMapper planFollowupFormMapper;
    private final FuPlanEducationMapper planEducationMapper;
    private final FuArticleMapper articleMapper;
    private final FuFollowupTaskMapper taskMapper;
    private final FuTaskFormMapper taskFormMapper;
    private final FuRemindMapper remindMapper;
    private final ConditionEvaluator conditionEvaluator;

    /**
     * 按组别自动分配规则为患者推荐组别：按组别顺序取第一个规则满足的组别
     *
     * @param patientId 患者ID
     * @param projectId 项目ID
     * @return 组别，无匹配返回 null
     */
    public FuProjectGroup suggestGroup(Long patientId, Long projectId) {
        List<FuProjectGroup> groups = groupMapper.selectList(QueryBuilder.lambda(FuProjectGroup.class)
            .eq(FuProjectGroup::getProjectId, projectId)
            .orderByAsc(FuProjectGroup::getOrderNum, FuProjectGroup::getId)
            .build());
        Map<String, Object> vars = conditionEvaluator.buildVariables(patientId);
        for (FuProjectGroup g : groups) {
            if (StringUtils.isNotBlank(g.getAutoAssignRule()) && conditionEvaluator.test(g.getAutoAssignRule(), vars)) {
                return g;
            }
        }
        return null;
    }

    /**
     * 为患者分配健康方案
     *
     * @param bo 分配请求
     * @return 新建的患者健康方案
     */
    @Transactional(rollbackFor = Exception.class)
    public FuPatientPlan assign(PlanAssignBo bo) {
        if (bo.getPatientId() == null || patientMapper.selectById(bo.getPatientId()) == null) {
            throw new ServiceException("患者不存在");
        }
        FuProjectGroup group = resolveGroup(bo);
        FuProject project = projectMapper.selectById(group.getProjectId());
        if (project == null || !FollowupConstants.PROJECT_PUBLISHED.equals(project.getStatus())) {
            throw new ServiceException("项目未发布，不能分配健康方案");
        }
        boolean active = patientPlanMapper.exists(QueryBuilder.lambda(FuPatientPlan.class)
            .eq(FuPatientPlan::getPatientId, bo.getPatientId())
            .eq(FuPatientPlan::getProjectId, project.getId())
            .eq(FuPatientPlan::getStatus, FollowupConstants.PLAN_ACTIVE)
            .build());
        if (active) {
            throw new ServiceException("患者在该项目下已有进行中的健康方案，请使用切换");
        }
        FuPatientPlan plan = newPlan(bo.getPatientId(), group, bo.getDoctorId(), bo.getStartDate(), null);
        bindGroup(plan);
        generate(plan);
        return plan;
    }

    /**
     * 切换健康方案：原方案置为已切换并取消未执行任务，按新组别生成新方案与任务
     *
     * @param patientPlanId 原方案ID
     * @param bo            新组别等参数
     * @return 新方案
     */
    @Transactional(rollbackFor = Exception.class)
    public FuPatientPlan switchPlan(Long patientPlanId, PlanAssignBo bo) {
        FuPatientPlan old = requireActive(patientPlanId);
        bo.setPatientId(old.getPatientId());
        bo.setProjectId(old.getProjectId());
        FuProjectGroup group = resolveGroup(bo);
        if (!Objects.equals(group.getProjectId(), old.getProjectId())) {
            throw new ServiceException("只能切换到同一项目下的组别");
        }
        if (Objects.equals(group.getId(), old.getGroupId())) {
            throw new ServiceException("新组别与当前组别相同");
        }
        close(old, FollowupConstants.PLAN_SWITCHED, bo.getReason());
        Long doctorId = bo.getDoctorId() != null ? bo.getDoctorId() : old.getDoctorId();
        FuPatientPlan plan = newPlan(old.getPatientId(), group, doctorId, bo.getStartDate(), old.getId());
        bindGroup(plan);
        generate(plan);
        return plan;
    }

    /**
     * 取消健康方案并取消未执行任务
     *
     * @param patientPlanId 方案ID
     * @param reason        原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long patientPlanId, String reason) {
        FuPatientPlan plan = requireActive(patientPlanId);
        close(plan, FollowupConstants.PLAN_CANCELED, reason);
        // 解除组别分配，患者回到待分配
        patientDoctorMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<FuPatientDoctor>()
            .set(FuPatientDoctor::getGroupId, null)
            .eq(FuPatientDoctor::getPatientId, plan.getPatientId())
            .eq(FuPatientDoctor::getProjectId, plan.getProjectId()));
    }

    /**
     * 为进行中的方案滚动生成任务（定时任务调用，幂等）
     *
     * @param plan 患者方案
     * @return 新生成任务数
     */
    @Transactional(rollbackFor = Exception.class)
    public int generate(FuPatientPlan plan) {
        if (!FollowupConstants.PLAN_ACTIVE.equals(plan.getStatus())) {
            return 0;
        }
        LocalDate until = LocalDate.now().plusDays(FollowupConstants.ROLLING_DAYS);
        if (plan.getEndDate() != null && plan.getEndDate().isBefore(until)) {
            until = plan.getEndDate();
        }
        List<FuPlanFollowup> followups = planFollowupMapper.selectList(QueryBuilder.lambda(FuPlanFollowup.class)
            .eq(FuPlanFollowup::getGroupId, plan.getGroupId())
            .eq(FuPlanFollowup::getStatus, FollowupConstants.ENABLE)
            .build());
        if (followups.isEmpty()) {
            return 0;
        }
        Map<String, Object> vars = conditionEvaluator.buildVariables(plan.getPatientId());
        int created = 0;
        for (FuPlanFollowup f : followups) {
            if (!conditionEvaluator.test(f.getEffectCondition(), vars)) {
                continue;
            }
            created += generateForFollowup(plan, f, until, vars);
        }
        return created;
    }

    private int generateForFollowup(FuPatientPlan plan, FuPlanFollowup f, LocalDate until, Map<String, Object> vars) {
        FuFollowupTask last = taskMapper.selectOne(QueryBuilder.lambda(FuFollowupTask.class)
            .eq(FuFollowupTask::getPatientPlanId, plan.getId())
            .eq(FuFollowupTask::getPlanFollowupId, f.getId())
            .orderByDesc(FuFollowupTask::getSeqNo)
            .last("limit 1")
            .build(), false);
        int seq = last == null ? 0 : last.getSeqNo();
        boolean periodic = FollowupConstants.FOLLOWUP_PERIODIC.equals(f.getFollowupType());
        int maxTimes = periodic ? (f.getTimes() == null || f.getTimes() <= 0 ? FollowupConstants.MAX_TIMES : f.getTimes()) : 1;
        int offset = f.getStartOffsetDays() == null ? 0 : f.getStartOffsetDays();
        int period = f.getPeriodDays() == null ? 0 : f.getPeriodDays();
        List<Long> formIds = StreamUtils.toList(planFollowupFormMapper.selectList(QueryBuilder.lambda(FuPlanFollowupForm.class)
            .eq(FuPlanFollowupForm::getPlanId, f.getId())
            .orderByAsc(FuPlanFollowupForm::getOrderNum)
            .build()), FuPlanFollowupForm::getFormId);
        int created = 0;
        while (seq < maxTimes) {
            int next = seq + 1;
            LocalDate date = plan.getStartDate().plusDays(offset + (long) (next - 1) * period);
            if (date.isAfter(until)) {
                break;
            }
            vars.put("taskCount", seq);
            if (!conditionEvaluator.test(f.getPreCondition(), vars)) {
                break;
            }
            FuFollowupTask task = new FuFollowupTask();
            task.setPatientPlanId(plan.getId());
            task.setPlanFollowupId(f.getId());
            task.setPatientId(plan.getPatientId());
            task.setDoctorId(plan.getDoctorId());
            task.setProjectId(plan.getProjectId());
            task.setGroupId(plan.getGroupId());
            task.setTaskName(periodic ? f.getPlanName() + "（第" + next + "次）" : f.getPlanName());
            task.setFillMode(f.getFollowupMode());
            task.setSeqNo(next);
            task.setPlanTime(LocalDateTime.of(date, TASK_TIME));
            task.setStatus(FollowupConstants.TASK_PENDING);
            taskMapper.insert(task);
            List<FuTaskForm> tfs = new ArrayList<>();
            for (Long formId : formIds) {
                FuTaskForm tf = new FuTaskForm();
                tf.setTaskId(task.getId());
                tf.setFormId(formId);
                tf.setStatus(FollowupConstants.TASK_FORM_EMPTY);
                tfs.add(tf);
            }
            if (!tfs.isEmpty()) {
                taskFormMapper.insertBatch(tfs);
            }
            addTaskRemind(task, f);
            seq = next;
            created++;
        }
        return created;
    }

    /**
     * 患者填写的任务：在计划时间前 N 天提醒患者；医生填写的任务：提醒负责医生
     */
    private void addTaskRemind(FuFollowupTask task, FuPlanFollowup f) {
        int before = f.getRemindBeforeDays() == null ? 0 : f.getRemindBeforeDays();
        LocalDateTime at = task.getPlanTime().minusDays(before);
        if (at.isBefore(LocalDateTime.now())) {
            at = LocalDateTime.now();
        }
        boolean patientFill = FollowupConstants.FILL_PATIENT.equals(task.getFillMode());
        Long userId = patientFill ? patientUserId(task.getPatientId()) : task.getDoctorId();
        FuRemind r = new FuRemind();
        r.setPatientId(task.getPatientId());
        r.setUserId(userId);
        r.setRemindType(FollowupConstants.REMIND_FOLLOWUP);
        r.setBizId(task.getId());
        r.setRemindTime(at);
        r.setTitle(patientFill ? "随访提醒" : "待执行随访");
        r.setContent("【" + task.getTaskName() + "】计划于 " + task.getPlanTime().toLocalDate() + " 执行，请及时填写");
        r.setSendStatus(FollowupConstants.SEND_WAIT);
        remindMapper.insert(r);
    }

    /**
     * 宣教方案：按推送天数为患者生成宣教提醒（仅正式文章）
     */
    private void addEducationReminds(FuPatientPlan plan) {
        List<FuPlanEducation> list = planEducationMapper.selectList(QueryBuilder.lambda(FuPlanEducation.class)
            .eq(FuPlanEducation::getGroupId, plan.getGroupId())
            .eq(FuPlanEducation::getStatus, FollowupConstants.ENABLE)
            .build());
        if (list.isEmpty()) {
            return;
        }
        Long userId = patientUserId(plan.getPatientId());
        Map<Long, FuArticle> articles = StreamUtils.toIdentityMap(
            articleMapper.selectByIds(StreamUtils.toSet(list, FuPlanEducation::getArticleId)), FuArticle::getId);
        for (FuPlanEducation e : list) {
            FuArticle article = articles.get(e.getArticleId());
            if (article == null || !FollowupConstants.ARTICLE_FORMAL.equals(article.getStatus())) {
                continue;
            }
            int offset = e.getPushOffsetDays() == null ? 0 : e.getPushOffsetDays();
            LocalDateTime at = LocalDateTime.of(plan.getStartDate().plusDays(offset), TASK_TIME);
            FuRemind r = new FuRemind();
            r.setPatientId(plan.getPatientId());
            r.setUserId(userId);
            r.setRemindType(FollowupConstants.REMIND_EDUCATION);
            r.setBizId(article.getId());
            r.setRemindTime(at.isBefore(LocalDateTime.now()) ? LocalDateTime.now() : at);
            r.setTitle("健康宣教");
            r.setContent(StringUtils.blankToDefault(e.getTitle(), article.getTitle()));
            r.setSendStatus(FollowupConstants.SEND_WAIT);
            remindMapper.insert(r);
        }
    }

    private Long patientUserId(Long patientId) {
        FuPatient p = patientMapper.selectById(patientId);
        return p == null ? null : p.getUserId();
    }

    private FuProjectGroup resolveGroup(PlanAssignBo bo) {
        if (bo.getGroupId() == null && Boolean.TRUE.equals(bo.getAuto())) {
            if (bo.getProjectId() == null) {
                throw new ServiceException("自动分配需要指定项目");
            }
            FuProjectGroup g = suggestGroup(bo.getPatientId(), bo.getProjectId());
            if (g == null) {
                throw new ServiceException("没有符合患者情况的组别，请手动选择");
            }
            return g;
        }
        if (bo.getGroupId() == null) {
            throw new ServiceException("请选择项目组别");
        }
        FuProjectGroup group = groupMapper.selectById(bo.getGroupId());
        if (group == null) {
            throw new ServiceException("项目组别不存在");
        }
        return group;
    }

    private FuPatientPlan newPlan(Long patientId, FuProjectGroup group, Long doctorId, LocalDate start, Long prevId) {
        if (doctorId == null) {
            FuPatientDoctor bind = patientDoctorMapper.selectOne(QueryBuilder.lambda(FuPatientDoctor.class)
                .eq(FuPatientDoctor::getPatientId, patientId)
                .eq(FuPatientDoctor::getProjectId, group.getProjectId())
                .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
                .last("limit 1")
                .build(), false);
            if (bind == null) {
                throw new ServiceException("患者未绑定该项目的医生，请指定负责医生");
            }
            doctorId = bind.getDoctorId();
        }
        FuPatientPlan plan = new FuPatientPlan();
        plan.setPatientId(patientId);
        plan.setProjectId(group.getProjectId());
        plan.setGroupId(group.getId());
        plan.setDoctorId(doctorId);
        plan.setStatus(FollowupConstants.PLAN_ACTIVE);
        plan.setStartDate(start == null ? LocalDate.now() : start);
        plan.setPrevPlanId(prevId);
        patientPlanMapper.insert(plan);
        addEducationReminds(plan);
        return plan;
    }

    /**
     * 患者医生绑定关系上记录当前组别（为空表示待分配）
     */
    private void bindGroup(FuPatientPlan plan) {
        FuPatientDoctor bind = patientDoctorMapper.selectOne(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, plan.getPatientId())
            .eq(FuPatientDoctor::getDoctorId, plan.getDoctorId())
            .last("limit 1")
            .build(), false);
        if (bind == null) {
            bind = new FuPatientDoctor();
            bind.setPatientId(plan.getPatientId());
            bind.setDoctorId(plan.getDoctorId());
            bind.setProjectId(plan.getProjectId());
            bind.setGroupId(plan.getGroupId());
            bind.setBindStatus(FollowupConstants.BIND_ON);
            bind.setBindTime(LocalDateTime.now());
            bind.setSource(FollowupConstants.SOURCE_DOCTOR);
            patientDoctorMapper.insert(bind);
            return;
        }
        FuPatientDoctor update = new FuPatientDoctor();
        update.setId(bind.getId());
        update.setProjectId(plan.getProjectId());
        update.setGroupId(plan.getGroupId());
        update.setBindStatus(FollowupConstants.BIND_ON);
        patientDoctorMapper.updateById(update);
    }

    private FuPatientPlan requireActive(Long patientPlanId) {
        FuPatientPlan plan = patientPlanMapper.selectById(patientPlanId);
        if (plan == null) {
            throw new ServiceException("健康方案不存在");
        }
        if (!FollowupConstants.PLAN_ACTIVE.equals(plan.getStatus())) {
            throw new ServiceException("只能操作进行中的健康方案");
        }
        return plan;
    }

    /**
     * 结束方案：更新状态、终止日期，取消未执行任务及其未发送提醒
     */
    private void close(FuPatientPlan plan, String status, String reason) {
        FuPatientPlan update = new FuPatientPlan();
        update.setId(plan.getId());
        update.setStatus(status);
        update.setEndDate(LocalDate.now());
        update.setCancelReason(reason);
        patientPlanMapper.updateById(update);
        List<FuFollowupTask> pending = taskMapper.selectList(QueryBuilder.lambda(FuFollowupTask.class)
            .select(FuFollowupTask::getId)
            .eq(FuFollowupTask::getPatientPlanId, plan.getId())
            .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_PENDING)
            .build());
        if (pending.isEmpty()) {
            return;
        }
        List<Long> ids = StreamUtils.toList(pending, FuFollowupTask::getId);
        FuFollowupTask cancel = new FuFollowupTask();
        cancel.setStatus(FollowupConstants.TASK_CANCELED);
        taskMapper.update(cancel, QueryBuilder.lambda(FuFollowupTask.class).in(FuFollowupTask::getId, ids).build());
        remindMapper.delete(QueryBuilder.lambda(FuRemind.class)
            .eq(FuRemind::getRemindType, FollowupConstants.REMIND_FOLLOWUP)
            .in(FuRemind::getBizId, ids)
            .eq(FuRemind::getSendStatus, FollowupConstants.SEND_WAIT)
            .build());
    }
}
