package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPlanDiet;
import org.dromara.followup.domain.bo.FuPlanDietBo;
import org.dromara.followup.domain.vo.FuPlanDietVo;
import org.dromara.followup.mapper.FuPlanDietMapper;
import org.dromara.followup.service.IFuPlanDietService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 饮食方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPlanDietServiceImpl implements IFuPlanDietService {

    private final FuPlanDietMapper planDietMapper;
    private final PlanGuard planGuard;

    /**
     * 查询饮食方案
     *
     * @param id 主键
     * @return 饮食方案
     */
    @Override
    public FuPlanDietVo queryById(Long id) {
        return planDietMapper.selectVoById(id);
    }

    /**
     * 分页查询饮食方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 饮食方案分页列表
     */
    @Override
    public PageResult<FuPlanDietVo> queryPageList(FuPlanDietBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPlanDiet> lqw = buildQueryWrapper(bo);
        Page<FuPlanDietVo> result = planDietMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的饮食方案列表
     *
     * @param bo 查询条件
     * @return 饮食方案列表
     */
    @Override
    public List<FuPlanDietVo> queryList(FuPlanDietBo bo) {
        return planDietMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlanDiet> buildQueryWrapper(FuPlanDietBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPlanDiet.class)
            .eqIfPresent(FuPlanDiet::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPlanDiet::getGroupId, bo.getGroupId())
            .likeIfText(FuPlanDiet::getDietDesc, bo.getDietDesc())
            .eqIfText(FuPlanDiet::getMealType, bo.getMealType())
            .eqIfText(FuPlanDiet::getStatus, bo.getStatus())
            .betweenParams(FuPlanDiet::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPlanDiet::getCreateTime)
            .build();
    }

    /**
     * 新增饮食方案
     *
     * @param bo 饮食方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPlanDietBo bo) {
        FuPlanDiet add = MapstructUtils.convert(bo, FuPlanDiet.class);
        if (add.getStatus() == null) {
            add.setStatus(org.dromara.followup.constant.FollowupConstants.ENABLE);
        }
        validEntityBeforeSave(add);
        boolean flag = planDietMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改饮食方案
     *
     * @param bo 饮食方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPlanDietBo bo) {
        FuPlanDiet update = MapstructUtils.convert(bo, FuPlanDiet.class);
        validEntityBeforeSave(update);
        return planDietMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPlanDiet entity) {
        if (entity.getId() != null && entity.getGroupId() == null) {
            FuPlanDiet db = planDietMapper.selectById(entity.getId());
            entity.setProjectId(db.getProjectId());
            entity.setGroupId(db.getGroupId());
        }
        planGuard.check(entity.getProjectId(), entity.getGroupId());
    }

    /**
     * 校验并批量删除饮食方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return planDietMapper.deleteByIds(ids) > 0;
    }
}
