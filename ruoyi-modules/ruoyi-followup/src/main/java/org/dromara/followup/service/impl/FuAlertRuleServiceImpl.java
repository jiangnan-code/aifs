package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuAlertRule;
import org.dromara.followup.domain.bo.FuAlertRuleBo;
import org.dromara.followup.domain.vo.FuAlertRuleVo;
import org.dromara.followup.mapper.FuAlertRuleMapper;
import org.dromara.followup.service.IFuAlertRuleService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 预警规则Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuAlertRuleServiceImpl implements IFuAlertRuleService {

    private final FuAlertRuleMapper alertRuleMapper;

    /**
     * 查询预警规则
     *
     * @param id 主键
     * @return 预警规则
     */
    @Override
    public FuAlertRuleVo queryById(Long id) {
        return alertRuleMapper.selectVoById(id);
    }

    /**
     * 分页查询预警规则列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 预警规则分页列表
     */
    @Override
    public PageResult<FuAlertRuleVo> queryPageList(FuAlertRuleBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuAlertRule> lqw = buildQueryWrapper(bo);
        Page<FuAlertRuleVo> result = alertRuleMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的预警规则列表
     *
     * @param bo 查询条件
     * @return 预警规则列表
     */
    @Override
    public List<FuAlertRuleVo> queryList(FuAlertRuleBo bo) {
        return alertRuleMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuAlertRule> buildQueryWrapper(FuAlertRuleBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuAlertRule.class)
            .eqIfPresent(FuAlertRule::getProjectId, bo.getProjectId())
            .eqIfPresent(FuAlertRule::getFormId, bo.getFormId())
            .likeIfText(FuAlertRule::getRuleName, bo.getRuleName())
            .eqIfText(FuAlertRule::getVarCode, bo.getVarCode())
            .eqIfText(FuAlertRule::getLevel, bo.getLevel())
            .eqIfText(FuAlertRule::getStatus, bo.getStatus())
            .betweenParams(FuAlertRule::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuAlertRule::getCreateTime)
            .build();
    }

    /**
     * 新增预警规则
     *
     * @param bo 预警规则
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuAlertRuleBo bo) {
        FuAlertRule add = MapstructUtils.convert(bo, FuAlertRule.class);
        validEntityBeforeSave(add);
        boolean flag = alertRuleMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改预警规则
     *
     * @param bo 预警规则
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuAlertRuleBo bo) {
        FuAlertRule update = MapstructUtils.convert(bo, FuAlertRule.class);
        validEntityBeforeSave(update);
        return alertRuleMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuAlertRule entity) {
        if (entity.getOperator() != null && !java.util.Set.of("gt", "ge", "lt", "le", "eq", "ne", "contains").contains(entity.getOperator())) {
            throw new org.dromara.common.core.exception.ServiceException("比较符只能是 gt/ge/lt/le/eq/ne/contains");
        }
    }

    /**
     * 校验并批量删除预警规则信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return alertRuleMapper.deleteByIds(ids) > 0;
    }
}
