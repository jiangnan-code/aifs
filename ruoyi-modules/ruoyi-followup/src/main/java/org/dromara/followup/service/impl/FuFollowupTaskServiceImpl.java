package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuFollowupTask;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.dto.CalendarItemVo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;
import org.dromara.followup.mapper.FuFollowupTaskMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.service.IFuFollowupTaskService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 随访任务Service业务层处理
 * <p>
 * 显示状态规则：已执行=已完成（按实际执行时间显示）；计划日期&ge;今天且未执行=未完成；计划日期&lt;今天且未执行=已延期（均按计划时间显示）。
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFollowupTaskServiceImpl implements IFuFollowupTaskService {

    private static final DateTimeFormatter CN_DATE = DateTimeFormatter.ofPattern("yyyy年M月d日");

    private final FuFollowupTaskMapper followupTaskMapper;
    private final FuPatientMapper patientMapper;
    private final FollowupContext context;

    @Override
    public FuFollowupTaskVo queryById(Long id) {
        FuFollowupTaskVo vo = followupTaskMapper.selectVoById(id);
        if (vo != null) {
            context.checkPatientAccess(vo.getPatientId());
            fill(List.of(vo));
        }
        return vo;
    }

    @Override
    public PageResult<FuFollowupTaskVo> queryPageList(FuFollowupTaskBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuFollowupTask> lqw = buildQueryWrapper(bo);
        Page<FuFollowupTaskVo> result = followupTaskMapper.selectVoPage(pageQuery.build(), lqw);
        fill(result.getRecords());
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuFollowupTaskVo> queryList(FuFollowupTaskBo bo) {
        List<FuFollowupTaskVo> list = followupTaskMapper.selectVoList(buildQueryWrapper(bo));
        fill(list);
        return list;
    }

    /**
     * 查询条件。params 支持：
     * tab=pending待执行/week未来一周待执行/done已执行/due待执行(未来一周及之前)；
     * patientName 患者姓名；beginPlanTime/endPlanTime 计划随访时间范围；
     * 医生只看自己负责的任务；计划随访时间倒序
     */
    private LambdaQueryWrapper<FuFollowupTask> buildQueryWrapper(FuFollowupTaskBo bo) {
        Map<String, Object> params = bo.getParams();
        String tab = Objects.toString(params.get("tab"), "");
        String patientName = Objects.toString(params.getOrDefault("patientName", ""), "");
        Long doctorScope = context.doctorScope();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekEnd = LocalDate.now().plusDays(8).atStartOfDay();
        boolean pendingTab = List.of("pending", "week", "due").contains(tab);
        return QueryBuilder.lambda(FuFollowupTask.class)
            .eqIfPresent(FuFollowupTask::getPatientPlanId, bo.getPatientPlanId())
            .eqIfPresent(FuFollowupTask::getPlanFollowupId, bo.getPlanFollowupId())
            .eqIfPresent(FuFollowupTask::getPatientId, bo.getPatientId())
            .eqIfPresent(FuFollowupTask::getDoctorId, doctorScope != null ? doctorScope : bo.getDoctorId())
            .eqIfPresent(FuFollowupTask::getProjectId, bo.getProjectId())
            .eqIfPresent(FuFollowupTask::getGroupId, bo.getGroupId())
            .likeIfText(FuFollowupTask::getTaskName, bo.getTaskName())
            .eqIfText(FuFollowupTask::getFillMode, bo.getFillMode())
            .eqIfText(FuFollowupTask::getStatus, pendingTab ? FollowupConstants.TASK_PENDING
                : "done".equals(tab) ? FollowupConstants.TASK_DONE : bo.getStatus())
            .between("week".equals(tab), FuFollowupTask::getPlanTime, now, weekEnd)
            .lt("due".equals(tab), FuFollowupTask::getPlanTime, weekEnd)
            .apply(StringUtils.isNotBlank(patientName),
                "patient_id in (select id from fu_patient where del_flag = '0' and name like {0})", "%" + patientName + "%")
            .betweenParams(FuFollowupTask::getPlanTime, params, "beginPlanTime", "endPlanTime")
            .orderByDesc(FuFollowupTask::getPlanTime)
            .build();
    }

    @Override
    public void fill(List<FuFollowupTaskVo> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, String> names = StreamUtils.toMap(patientMapper.selectByIds(StreamUtils.toSet(list, FuFollowupTaskVo::getPatientId)),
            FuPatient::getId, FuPatient::getName);
        for (FuFollowupTaskVo vo : list) {
            vo.setPatientName(names.get(vo.getPatientId()));
            vo.setDisplayStatus(displayStatus(vo.getStatus(), vo.getPlanTime()));
            vo.setDisplayText(switch (vo.getDisplayStatus()) {
                case FollowupConstants.DISPLAY_DONE -> "已完成";
                case FollowupConstants.DISPLAY_OVERDUE -> "逾期未完成";
                default -> vo.getPlanTime().format(CN_DATE) + "之前完成";
            });
        }
    }

    /**
     * 计算显示状态
     */
    public static String displayStatus(String status, LocalDateTime planTime) {
        if (FollowupConstants.TASK_DONE.equals(status)) {
            return FollowupConstants.DISPLAY_DONE;
        }
        return planTime != null && planTime.toLocalDate().isBefore(LocalDate.now())
            ? FollowupConstants.DISPLAY_OVERDUE : FollowupConstants.DISPLAY_TODO;
    }

    @Override
    public List<CalendarItemVo> calendar(LocalDate start, LocalDate end, String type, String displayStatus, Long patientId) {
        if (start == null || end == null || end.isBefore(start) || start.plusDays(62).isBefore(end)) {
            throw new ServiceException("日历时间范围不正确（最多两个月）");
        }
        Long doctorScope = context.doctorScope();
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = end.plusDays(1).atStartOfDay();
        List<FuFollowupTask> tasks = followupTaskMapper.selectList(QueryBuilder.lambda(FuFollowupTask.class)
            .eqIfPresent(FuFollowupTask::getDoctorId, doctorScope)
            .eqIfPresent(FuFollowupTask::getPatientId, patientId)
            .eqIfText(FuFollowupTask::getFillMode, type)
            .ne(FuFollowupTask::getStatus, FollowupConstants.TASK_CANCELED)
            .and(w -> w.between(FuFollowupTask::getPlanTime, from, to).or().between(FuFollowupTask::getActualTime, from, to))
            .orderByAsc(FuFollowupTask::getPlanTime)
            .build());
        Map<Long, String> names = tasks.isEmpty() ? Map.of()
            : StreamUtils.toMap(patientMapper.selectByIds(StreamUtils.toSet(tasks, FuFollowupTask::getPatientId)), FuPatient::getId, FuPatient::getName);
        List<CalendarItemVo> items = new ArrayList<>();
        for (FuFollowupTask t : tasks) {
            CalendarItemVo item = new CalendarItemVo();
            item.setTaskId(t.getId());
            item.setPatientId(t.getPatientId());
            item.setTitle(names.getOrDefault(t.getPatientId(), "") + "-" + t.getTaskName());
            item.setPlanTime(t.getPlanTime());
            item.setActualTime(t.getActualTime());
            item.setFillMode(t.getFillMode());
            item.setDisplayStatus(displayStatus(t.getStatus(), t.getPlanTime()));
            item.setTime(FollowupConstants.DISPLAY_DONE.equals(item.getDisplayStatus()) && t.getActualTime() != null ? t.getActualTime() : t.getPlanTime());
            if (item.getTime().isBefore(from) || !item.getTime().isBefore(to)) {
                continue;
            }
            if (StringUtils.isNotBlank(displayStatus) && !displayStatus.equals(item.getDisplayStatus())) {
                continue;
            }
            items.add(item);
        }
        return items;
    }

    @Override
    public Map<String, Long> tabCount(Long patientId) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (String tab : List.of("pending", "week", "done")) {
            FuFollowupTaskBo bo = new FuFollowupTaskBo();
            bo.setPatientId(patientId);
            bo.getParams().put("tab", tab);
            result.put(tab, followupTaskMapper.selectCount(buildQueryWrapper(bo)));
        }
        return result;
    }

    /**
     * 任务由方案引擎生成，不支持手工新增
     */
    @Override
    public Boolean insertByBo(FuFollowupTaskBo bo) {
        throw new ServiceException("随访任务由健康方案自动生成，不支持手工新增");
    }

    /**
     * 只允许调整计划执行时间
     */
    @Override
    public Boolean updateByBo(FuFollowupTaskBo bo) {
        FuFollowupTask db = followupTaskMapper.selectById(bo.getId());
        if (db == null) {
            throw new ServiceException("随访任务不存在");
        }
        context.checkPatientAccess(db.getPatientId());
        if (!FollowupConstants.TASK_PENDING.equals(db.getStatus())) {
            throw new ServiceException("只能调整待执行的任务");
        }
        FuFollowupTask update = new FuFollowupTask();
        update.setId(bo.getId());
        update.setPlanTime(bo.getPlanTime());
        return followupTaskMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        throw new ServiceException("随访任务不允许删除");
    }
}
