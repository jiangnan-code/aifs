package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPlanExercise;
import org.dromara.followup.domain.bo.FuPlanExerciseBo;
import org.dromara.followup.domain.vo.FuPlanExerciseVo;
import org.dromara.followup.mapper.FuPlanExerciseMapper;
import org.dromara.followup.service.IFuPlanExerciseService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 运动方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPlanExerciseServiceImpl implements IFuPlanExerciseService {

    private final FuPlanExerciseMapper planExerciseMapper;
    private final PlanGuard planGuard;

    /**
     * 查询运动方案
     *
     * @param id 主键
     * @return 运动方案
     */
    @Override
    public FuPlanExerciseVo queryById(Long id) {
        return planExerciseMapper.selectVoById(id);
    }

    /**
     * 分页查询运动方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 运动方案分页列表
     */
    @Override
    public PageResult<FuPlanExerciseVo> queryPageList(FuPlanExerciseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPlanExercise> lqw = buildQueryWrapper(bo);
        Page<FuPlanExerciseVo> result = planExerciseMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的运动方案列表
     *
     * @param bo 查询条件
     * @return 运动方案列表
     */
    @Override
    public List<FuPlanExerciseVo> queryList(FuPlanExerciseBo bo) {
        return planExerciseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlanExercise> buildQueryWrapper(FuPlanExerciseBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPlanExercise.class)
            .eqIfPresent(FuPlanExercise::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPlanExercise::getGroupId, bo.getGroupId())
            .likeIfText(FuPlanExercise::getExerciseName, bo.getExerciseName())
            .eqIfText(FuPlanExercise::getStatus, bo.getStatus())
            .betweenParams(FuPlanExercise::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPlanExercise::getCreateTime)
            .build();
    }

    /**
     * 新增运动方案
     *
     * @param bo 运动方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPlanExerciseBo bo) {
        FuPlanExercise add = MapstructUtils.convert(bo, FuPlanExercise.class);
        if (add.getStatus() == null) {
            add.setStatus(org.dromara.followup.constant.FollowupConstants.ENABLE);
        }
        validEntityBeforeSave(add);
        boolean flag = planExerciseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改运动方案
     *
     * @param bo 运动方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPlanExerciseBo bo) {
        FuPlanExercise update = MapstructUtils.convert(bo, FuPlanExercise.class);
        validEntityBeforeSave(update);
        return planExerciseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPlanExercise entity) {
        if (entity.getId() != null && entity.getGroupId() == null) {
            FuPlanExercise db = planExerciseMapper.selectById(entity.getId());
            entity.setProjectId(db.getProjectId());
            entity.setGroupId(db.getGroupId());
        }
        planGuard.check(entity.getProjectId(), entity.getGroupId());
    }

    /**
     * 校验并批量删除运动方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return planExerciseMapper.deleteByIds(ids) > 0;
    }
}
