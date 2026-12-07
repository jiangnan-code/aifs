package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPlanFollowup;
import org.dromara.followup.domain.bo.FuPlanFollowupBo;
import org.dromara.followup.domain.vo.FuPlanFollowupVo;
import org.dromara.followup.mapper.FuPlanFollowupMapper;
import org.dromara.followup.service.IFuPlanFollowupService;
import org.dromara.followup.support.PlanGuard;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.mapper.FuFollowupTaskMapper;
import org.dromara.followup.domain.FuFollowupTask;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 随访方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPlanFollowupServiceImpl implements IFuPlanFollowupService {

    private final FuPlanFollowupMapper planFollowupMapper;
    private final FuFollowupTaskMapper followupTaskRefMapper;
    private final PlanGuard planGuard;
    private final org.dromara.followup.engine.ConditionEvaluator conditionEvaluator;

    /**
     * 查询随访方案
     *
     * @param id 主键
     * @return 随访方案
     */
    @Override
    public FuPlanFollowupVo queryById(Long id) {
        return planFollowupMapper.selectVoById(id);
    }

    /**
     * 分页查询随访方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访方案分页列表
     */
    @Override
    public PageResult<FuPlanFollowupVo> queryPageList(FuPlanFollowupBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPlanFollowup> lqw = buildQueryWrapper(bo);
        Page<FuPlanFollowupVo> result = planFollowupMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的随访方案列表
     *
     * @param bo 查询条件
     * @return 随访方案列表
     */
    @Override
    public List<FuPlanFollowupVo> queryList(FuPlanFollowupBo bo) {
        return planFollowupMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlanFollowup> buildQueryWrapper(FuPlanFollowupBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPlanFollowup.class)
            .eqIfPresent(FuPlanFollowup::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPlanFollowup::getGroupId, bo.getGroupId())
            .likeIfText(FuPlanFollowup::getPlanName, bo.getPlanName())
            .eqIfText(FuPlanFollowup::getFollowupType, bo.getFollowupType())
            .eqIfText(FuPlanFollowup::getFollowupMode, bo.getFollowupMode())
            .eqIfText(FuPlanFollowup::getStatus, bo.getStatus())
            .betweenParams(FuPlanFollowup::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPlanFollowup::getCreateTime)
            .build();
    }

    /**
     * 新增随访方案
     *
     * @param bo 随访方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPlanFollowupBo bo) {
        FuPlanFollowup add = MapstructUtils.convert(bo, FuPlanFollowup.class);
        if (add.getStatus() == null) {
            add.setStatus(org.dromara.followup.constant.FollowupConstants.ENABLE);
        }
        validEntityBeforeSave(add);
        boolean flag = planFollowupMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改随访方案
     *
     * @param bo 随访方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPlanFollowupBo bo) {
        FuPlanFollowup update = MapstructUtils.convert(bo, FuPlanFollowup.class);
        validEntityBeforeSave(update);
        return planFollowupMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPlanFollowup entity) {
        if (entity.getId() != null && entity.getGroupId() == null) {
            FuPlanFollowup db = planFollowupMapper.selectById(entity.getId());
            entity.setProjectId(db.getProjectId());
            entity.setGroupId(db.getGroupId());
        }
        planGuard.check(entity.getProjectId(), entity.getGroupId());
        for (String c : new String[]{entity.getPreCondition(), entity.getEffectCondition()}) {
            String err = conditionEvaluator.validate(c);
            if (err != null) {
                throw new org.dromara.common.core.exception.ServiceException("条件表达式错误：" + err);
            }
        }
        if (org.dromara.followup.constant.FollowupConstants.FOLLOWUP_PERIODIC.equals(entity.getFollowupType())
            && (entity.getPeriodDays() == null || entity.getPeriodDays() <= 0)) {
            throw new org.dromara.common.core.exception.ServiceException("周期随访必须设置大于0的周期间隔天数");
        }
    }

    /**
     * 校验并批量删除随访方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid && followupTaskRefMapper.exists(QueryBuilder.lambda(FuFollowupTask.class)
            .in(FuFollowupTask::getPlanFollowupId, ids).eq(FuFollowupTask::getStatus, FollowupConstants.TASK_PENDING).build())) {
            throw new ServiceException("该随访方案存在待执行的患者随访任务，请先将方案设为失效");
        }
        return planFollowupMapper.deleteByIds(ids) > 0;
    }
}
