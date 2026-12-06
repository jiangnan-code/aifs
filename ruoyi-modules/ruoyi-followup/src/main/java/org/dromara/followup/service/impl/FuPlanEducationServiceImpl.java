package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPlanEducation;
import org.dromara.followup.domain.bo.FuPlanEducationBo;
import org.dromara.followup.domain.vo.FuPlanEducationVo;
import org.dromara.followup.mapper.FuPlanEducationMapper;
import org.dromara.followup.service.IFuPlanEducationService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 宣教方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPlanEducationServiceImpl implements IFuPlanEducationService {

    private final FuPlanEducationMapper planEducationMapper;
    private final PlanGuard planGuard;

    /**
     * 查询宣教方案
     *
     * @param id 主键
     * @return 宣教方案
     */
    @Override
    public FuPlanEducationVo queryById(Long id) {
        return planEducationMapper.selectVoById(id);
    }

    /**
     * 分页查询宣教方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 宣教方案分页列表
     */
    @Override
    public PageResult<FuPlanEducationVo> queryPageList(FuPlanEducationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPlanEducation> lqw = buildQueryWrapper(bo);
        Page<FuPlanEducationVo> result = planEducationMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的宣教方案列表
     *
     * @param bo 查询条件
     * @return 宣教方案列表
     */
    @Override
    public List<FuPlanEducationVo> queryList(FuPlanEducationBo bo) {
        return planEducationMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlanEducation> buildQueryWrapper(FuPlanEducationBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPlanEducation.class)
            .eqIfPresent(FuPlanEducation::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPlanEducation::getGroupId, bo.getGroupId())
            .eqIfPresent(FuPlanEducation::getArticleId, bo.getArticleId())
            .likeIfText(FuPlanEducation::getTags, bo.getTags())
            .eqIfText(FuPlanEducation::getStatus, bo.getStatus())
            .betweenParams(FuPlanEducation::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPlanEducation::getCreateTime)
            .build();
    }

    /**
     * 新增宣教方案
     *
     * @param bo 宣教方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPlanEducationBo bo) {
        FuPlanEducation add = MapstructUtils.convert(bo, FuPlanEducation.class);
        if (add.getStatus() == null) {
            add.setStatus(org.dromara.followup.constant.FollowupConstants.ENABLE);
        }
        validEntityBeforeSave(add);
        boolean flag = planEducationMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改宣教方案
     *
     * @param bo 宣教方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPlanEducationBo bo) {
        FuPlanEducation update = MapstructUtils.convert(bo, FuPlanEducation.class);
        validEntityBeforeSave(update);
        return planEducationMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPlanEducation entity) {
        if (entity.getId() != null && entity.getGroupId() == null) {
            FuPlanEducation db = planEducationMapper.selectById(entity.getId());
            entity.setProjectId(db.getProjectId());
            entity.setGroupId(db.getGroupId());
        }
        planGuard.check(entity.getProjectId(), entity.getGroupId());
    }

    /**
     * 校验并批量删除宣教方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return planEducationMapper.deleteByIds(ids) > 0;
    }
}
