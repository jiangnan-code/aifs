package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuFormVariable;
import org.dromara.followup.domain.bo.FuFormVariableBo;
import org.dromara.followup.domain.vo.FuFormVariableVo;
import org.dromara.followup.mapper.FuFormVariableMapper;
import org.dromara.followup.service.IFuFormVariableService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 表单变量Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFormVariableServiceImpl implements IFuFormVariableService {

    private final FuFormVariableMapper formVariableMapper;

    /**
     * 查询表单变量
     *
     * @param id 主键
     * @return 表单变量
     */
    @Override
    public FuFormVariableVo queryById(Long id) {
        return formVariableMapper.selectVoById(id);
    }

    /**
     * 分页查询表单变量列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 表单变量分页列表
     */
    @Override
    public PageResult<FuFormVariableVo> queryPageList(FuFormVariableBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuFormVariable> lqw = buildQueryWrapper(bo);
        Page<FuFormVariableVo> result = formVariableMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的表单变量列表
     *
     * @param bo 查询条件
     * @return 表单变量列表
     */
    @Override
    public List<FuFormVariableVo> queryList(FuFormVariableBo bo) {
        return formVariableMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuFormVariable> buildQueryWrapper(FuFormVariableBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuFormVariable.class)
            .eqIfPresent(FuFormVariable::getFormId, bo.getFormId())
            .likeIfText(FuFormVariable::getVarCode, bo.getVarCode())
            .likeIfText(FuFormVariable::getVarName, bo.getVarName())
            .eqIfText(FuFormVariable::getVarType, bo.getVarType())
            .betweenParams(FuFormVariable::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuFormVariable::getCreateTime)
            .build();
    }

    /**
     * 新增表单变量
     *
     * @param bo 表单变量
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuFormVariableBo bo) {
        FuFormVariable add = MapstructUtils.convert(bo, FuFormVariable.class);
        validEntityBeforeSave(add);
        boolean flag = formVariableMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改表单变量
     *
     * @param bo 表单变量
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuFormVariableBo bo) {
        FuFormVariable update = MapstructUtils.convert(bo, FuFormVariable.class);
        validEntityBeforeSave(update);
        return formVariableMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuFormVariable entity) {
    }

    /**
     * 校验并批量删除表单变量信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return formVariableMapper.deleteByIds(ids) > 0;
    }
}
