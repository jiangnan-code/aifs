package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPlanDrug;
import org.dromara.followup.domain.bo.FuPlanDrugBo;
import org.dromara.followup.domain.vo.FuPlanDrugVo;
import org.dromara.followup.mapper.FuPlanDrugMapper;
import org.dromara.followup.service.IFuPlanDrugService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用药方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPlanDrugServiceImpl implements IFuPlanDrugService {

    private final FuPlanDrugMapper planDrugMapper;
    private final PlanGuard planGuard;

    /**
     * 查询用药方案
     *
     * @param id 主键
     * @return 用药方案
     */
    @Override
    public FuPlanDrugVo queryById(Long id) {
        return planDrugMapper.selectVoById(id);
    }

    /**
     * 分页查询用药方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用药方案分页列表
     */
    @Override
    public PageResult<FuPlanDrugVo> queryPageList(FuPlanDrugBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPlanDrug> lqw = buildQueryWrapper(bo);
        Page<FuPlanDrugVo> result = planDrugMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的用药方案列表
     *
     * @param bo 查询条件
     * @return 用药方案列表
     */
    @Override
    public List<FuPlanDrugVo> queryList(FuPlanDrugBo bo) {
        return planDrugMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlanDrug> buildQueryWrapper(FuPlanDrugBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPlanDrug.class)
            .eqIfPresent(FuPlanDrug::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPlanDrug::getGroupId, bo.getGroupId())
            .likeIfText(FuPlanDrug::getDrugName, bo.getDrugName())
            .eqIfText(FuPlanDrug::getStatus, bo.getStatus())
            .betweenParams(FuPlanDrug::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPlanDrug::getCreateTime)
            .build();
    }

    /**
     * 新增用药方案
     *
     * @param bo 用药方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPlanDrugBo bo) {
        FuPlanDrug add = MapstructUtils.convert(bo, FuPlanDrug.class);
        if (add.getStatus() == null) {
            add.setStatus(org.dromara.followup.constant.FollowupConstants.ENABLE);
        }
        validEntityBeforeSave(add);
        boolean flag = planDrugMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改用药方案
     *
     * @param bo 用药方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPlanDrugBo bo) {
        FuPlanDrug update = MapstructUtils.convert(bo, FuPlanDrug.class);
        validEntityBeforeSave(update);
        return planDrugMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPlanDrug entity) {
        if (entity.getId() != null && entity.getGroupId() == null) {
            FuPlanDrug db = planDrugMapper.selectById(entity.getId());
            entity.setProjectId(db.getProjectId());
            entity.setGroupId(db.getGroupId());
        }
        planGuard.check(entity.getProjectId(), entity.getGroupId());
    }

    /**
     * 校验并批量删除用药方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return planDrugMapper.deleteByIds(ids) > 0;
    }
}
