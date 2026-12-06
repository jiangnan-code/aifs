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
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.bo.FuPatientPlanBo;
import org.dromara.followup.domain.dto.PlanAssignBo;
import org.dromara.followup.domain.vo.FuPatientPlanVo;
import org.dromara.followup.engine.HealthPlanEngine;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuPatientPlanService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 患者健康方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientPlanServiceImpl implements IFuPatientPlanService {

    private final FuPatientPlanMapper patientPlanMapper;
    private final FuPatientMapper patientMapper;
    private final FuProjectMapper projectMapper;
    private final FuProjectGroupMapper groupMapper;
    private final HealthPlanEngine engine;
    private final FollowupContext context;

    @Override
    public FuPatientPlanVo queryById(Long id) {
        FuPatientPlanVo vo = patientPlanMapper.selectVoById(id);
        if (vo != null) {
            context.checkPatientAccess(vo.getPatientId());
            fill(List.of(vo));
        }
        return vo;
    }

    @Override
    public PageResult<FuPatientPlanVo> queryPageList(FuPatientPlanBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatientPlan> lqw = buildQueryWrapper(bo);
        Page<FuPatientPlanVo> result = patientPlanMapper.selectVoPage(pageQuery.build(), lqw);
        fill(result.getRecords());
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuPatientPlanVo> queryList(FuPatientPlanBo bo) {
        List<FuPatientPlanVo> list = patientPlanMapper.selectVoList(buildQueryWrapper(bo));
        fill(list);
        return list;
    }

    /**
     * 查询条件：params.patientName 按患者姓名模糊查询；医生只看自己负责的方案；终止日期降序
     */
    private LambdaQueryWrapper<FuPatientPlan> buildQueryWrapper(FuPatientPlanBo bo) {
        Map<String, Object> params = bo.getParams();
        Long doctorScope = context.doctorScope();
        String patientName = Objects.toString(params.getOrDefault("patientName", ""), "");
        return QueryBuilder.lambda(FuPatientPlan.class)
            .eqIfPresent(FuPatientPlan::getPatientId, bo.getPatientId())
            .eqIfPresent(FuPatientPlan::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPatientPlan::getGroupId, bo.getGroupId())
            .eqIfPresent(FuPatientPlan::getDoctorId, doctorScope != null ? doctorScope : bo.getDoctorId())
            .eqIfText(FuPatientPlan::getStatus, bo.getStatus())
            .apply(StringUtils.isNotBlank(patientName),
                "patient_id in (select id from fu_patient where del_flag = '0' and name like {0})", "%" + patientName + "%")
            .betweenParams(FuPatientPlan::getEndDate, params, "beginEndDate", "endEndDate")
            .betweenParams(FuPatientPlan::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatientPlan::getEndDate, FuPatientPlan::getCreateTime)
            .build();
    }

    private void fill(List<FuPatientPlanVo> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, String> patients = StreamUtils.toMap(patientMapper.selectByIds(StreamUtils.toSet(list, FuPatientPlanVo::getPatientId)),
            FuPatient::getId, FuPatient::getName);
        Map<Long, String> projects = StreamUtils.toMap(projectMapper.selectByIds(StreamUtils.toSet(list, FuPatientPlanVo::getProjectId)),
            FuProject::getId, FuProject::getProjectName);
        Map<Long, String> groups = StreamUtils.toMap(groupMapper.selectByIds(StreamUtils.toSet(list, FuPatientPlanVo::getGroupId)),
            FuProjectGroup::getId, FuProjectGroup::getGroupName);
        for (FuPatientPlanVo vo : list) {
            vo.setPatientName(patients.get(vo.getPatientId()));
            vo.setProjectName(projects.get(vo.getProjectId()));
            vo.setGroupName(groups.get(vo.getGroupId()));
        }
    }

    /**
     * 新增即为分配健康方案，走方案引擎生成随访任务
     */
    @Override
    public Boolean insertByBo(FuPatientPlanBo bo) {
        PlanAssignBo assign = new PlanAssignBo();
        assign.setPatientId(bo.getPatientId());
        assign.setProjectId(bo.getProjectId());
        assign.setGroupId(bo.getGroupId());
        assign.setDoctorId(bo.getDoctorId());
        assign.setStartDate(bo.getStartDate());
        bo.setId(assign(assign).getId());
        return true;
    }

    /**
     * 只允许修改终止日期（组别变更请使用切换）
     */
    @Override
    public Boolean updateByBo(FuPatientPlanBo bo) {
        FuPatientPlan db = patientPlanMapper.selectById(bo.getId());
        if (db == null) {
            throw new ServiceException("健康方案不存在");
        }
        context.checkPatientAccess(db.getPatientId());
        FuPatientPlan update = new FuPatientPlan();
        update.setId(bo.getId());
        update.setEndDate(bo.getEndDate());
        return patientPlanMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        throw new ServiceException("健康方案不允许删除，请使用取消");
    }

    @Override
    public FuPatientPlan assign(PlanAssignBo bo) {
        context.checkPatientAccess(bo.getPatientId());
        if (bo.getDoctorId() == null) {
            bo.setDoctorId(context.doctorScope());
        }
        return engine.assign(bo);
    }

    @Override
    public FuPatientPlan switchPlan(Long id, PlanAssignBo bo) {
        FuPatientPlan plan = patientPlanMapper.selectById(id);
        if (plan == null) {
            throw new ServiceException("健康方案不存在");
        }
        context.checkPatientAccess(plan.getPatientId());
        return engine.switchPlan(id, bo);
    }

    @Override
    public void cancel(Long id, String reason) {
        FuPatientPlan plan = patientPlanMapper.selectById(id);
        if (plan == null) {
            throw new ServiceException("健康方案不存在");
        }
        context.checkPatientAccess(plan.getPatientId());
        engine.cancel(id, reason);
    }

    @Override
    public Map<String, Long> statusCount() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (String s : List.of(FollowupConstants.PLAN_ACTIVE, FollowupConstants.PLAN_CANCELED, FollowupConstants.PLAN_SWITCHED)) {
            FuPatientPlanBo bo = new FuPatientPlanBo();
            bo.setStatus(s);
            result.put(s, patientPlanMapper.selectCount(buildQueryWrapper(bo)));
        }
        return result;
    }
}
