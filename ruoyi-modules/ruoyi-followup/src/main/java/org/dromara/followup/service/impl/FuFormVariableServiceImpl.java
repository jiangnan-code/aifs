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
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.vo.FuFormVariableImportVo;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.service.IFuProjectService;
import org.dromara.followup.engine.ConditionEvaluator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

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
    private final FuFormMapper formMapper;
    private final IFuProjectService projectService;
    private final ConditionEvaluator conditionEvaluator;

    /**
     * 支持的变量类型
     */
    private static final Set<String> VAR_TYPES = Set.of("text", "textarea", "number", "radio", "checkbox", "select", "date", "datetime", "file");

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
            .orderByAsc(FuFormVariable::getOrderNum, FuFormVariable::getId)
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
        Long formId = entity.getFormId();
        if (formId == null && entity.getId() != null) {
            formId = formVariableMapper.selectById(entity.getId()).getFormId();
        }
        checkFormEditable(formId);
        if (entity.getVarType() != null && !VAR_TYPES.contains(entity.getVarType())) {
            throw new ServiceException("不支持的变量类型：" + entity.getVarType());
        }
        String err = conditionEvaluator.validate(entity.getShowIf());
        if (err != null) {
            throw new ServiceException("显示条件语法错误：" + err);
        }
        err = conditionEvaluator.validate(entity.getFormula());
        if (err != null) {
            throw new ServiceException("计算公式语法错误：" + err);
        }
        if (entity.getVarCode() != null) {
            boolean exist = formVariableMapper.exists(QueryBuilder.lambda(FuFormVariable.class)
                .eq(FuFormVariable::getFormId, formId)
                .eq(FuFormVariable::getVarCode, entity.getVarCode())
                .ne(entity.getId() != null, FuFormVariable::getId, entity.getId())
                .build());
            if (exist) {
                throw new ServiceException("变量编码【" + entity.getVarCode() + "】已存在");
            }
        }
    }

    /**
     * 已发布的表单锁定变量结构，修改请先生成新版本
     */
    private void checkFormEditable(Long formId) {
        FuForm form = formMapper.selectById(formId);
        if (form == null) {
            throw new ServiceException("表单不存在");
        }
        if (FollowupConstants.FORM_PUBLISHED.equals(form.getStatus())) {
            throw new ServiceException("表单已发布，变量不可修改，请先生成新版本");
        }
        projectService.checkWritable(form.getProjectId());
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
        if (isValid) {
            for (FuFormVariable v : formVariableMapper.selectByIds(ids)) {
                checkFormEditable(v.getFormId());
            }
        }
        return formVariableMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importVariables(Long formId, List<FuFormVariableImportVo> list) {
        checkFormEditable(formId);
        Set<String> codes = new HashSet<>();
        for (FuFormVariable v : formVariableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
            .select(FuFormVariable::getVarCode).eq(FuFormVariable::getFormId, formId).build())) {
            codes.add(v.getVarCode());
        }
        List<FuFormVariable> adds = new java.util.ArrayList<>();
        int row = 1;
        for (FuFormVariableImportVo vo : list) {
            row++;
            if (!codes.add(vo.getVarCode())) {
                throw new ServiceException("第" + row + "行变量编码【" + vo.getVarCode() + "】重复");
            }
            if (!VAR_TYPES.contains(vo.getVarType())) {
                throw new ServiceException("第" + row + "行变量类型【" + vo.getVarType() + "】不支持");
            }
            FuFormVariable v = MapstructUtils.convert(vo, FuFormVariable.class);
            v.setFormId(formId);
            v.setRequired("是".equals(vo.getRequired()) || FollowupConstants.YES.equals(vo.getRequired()) ? FollowupConstants.YES : FollowupConstants.NO);
            if (StringUtils.isNotBlank(vo.getOptions()) && !JsonUtils.isJsonArray(vo.getOptions())) {
                List<String> opts = Arrays.stream(vo.getOptions().split("[|｜]")).map(String::trim).filter(StringUtils::isNotBlank).toList();
                v.setOptions(JsonUtils.toJsonString(opts));
            }
            if (v.getOrderNum() == null) {
                v.setOrderNum(row - 1);
            }
            adds.add(v);
        }
        if (!adds.isEmpty()) {
            formVariableMapper.insertBatch(adds);
        }
        return adds.size();
    }

    @Override
    public List<FuFormVariableVo> listByForm(Long formId) {
        return formVariableMapper.selectVoList(QueryBuilder.lambda(FuFormVariable.class)
            .eq(FuFormVariable::getFormId, formId)
            .orderByAsc(FuFormVariable::getOrderNum, FuFormVariable::getId)
            .build());
    }
}
