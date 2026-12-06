package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuProjectGroup;
import org.dromara.followup.domain.bo.FuProjectGroupBo;
import org.dromara.followup.domain.vo.FuProjectGroupVo;
import org.dromara.followup.mapper.FuProjectGroupMapper;
import org.dromara.followup.service.IFuProjectGroupService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 项目组别Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuProjectGroupServiceImpl implements IFuProjectGroupService {

    private final FuProjectGroupMapper projectGroupMapper;
    private final PlanGuard planGuard;
    private final org.dromara.followup.engine.ConditionEvaluator conditionEvaluator;

    /**
     * 查询项目组别
     *
     * @param id 主键
     * @return 项目组别
     */
    @Override
    public FuProjectGroupVo queryById(Long id) {
        return projectGroupMapper.selectVoById(id);
    }

    /**
     * 分页查询项目组别列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 项目组别分页列表
     */
    @Override
    public PageResult<FuProjectGroupVo> queryPageList(FuProjectGroupBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuProjectGroup> lqw = buildQueryWrapper(bo);
        Page<FuProjectGroupVo> result = projectGroupMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的项目组别列表
     *
     * @param bo 查询条件
     * @return 项目组别列表
     */
    @Override
    public List<FuProjectGroupVo> queryList(FuProjectGroupBo bo) {
        return projectGroupMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuProjectGroup> buildQueryWrapper(FuProjectGroupBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuProjectGroup.class)
            .eqIfPresent(FuProjectGroup::getProjectId, bo.getProjectId())
            .likeIfText(FuProjectGroup::getGroupName, bo.getGroupName())
            .eqIfText(FuProjectGroup::getDiseaseStage, bo.getDiseaseStage())
            .betweenParams(FuProjectGroup::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByAsc(FuProjectGroup::getOrderNum, FuProjectGroup::getId)
            .build();
    }

    /**
     * 新增项目组别
     *
     * @param bo 项目组别
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuProjectGroupBo bo) {
        FuProjectGroup add = MapstructUtils.convert(bo, FuProjectGroup.class);
        validEntityBeforeSave(add);
        boolean flag = projectGroupMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改项目组别
     *
     * @param bo 项目组别
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuProjectGroupBo bo) {
        FuProjectGroup update = MapstructUtils.convert(bo, FuProjectGroup.class);
        validEntityBeforeSave(update);
        return projectGroupMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuProjectGroup entity) {
        Long projectId = entity.getProjectId() != null ? entity.getProjectId() : projectGroupMapper.selectById(entity.getId()).getProjectId();
        planGuard.check(projectId, null);
        String err = conditionEvaluator.validate(entity.getAutoAssignRule());
        if (err != null) {
            throw new org.dromara.common.core.exception.ServiceException("自动分组规则错误：" + err);
        }
    }

    /**
     * 校验并批量删除项目组别信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return projectGroupMapper.deleteByIds(ids) > 0;
    }
}
