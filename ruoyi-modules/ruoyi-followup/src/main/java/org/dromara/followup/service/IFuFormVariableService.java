package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFormVariableBo;
import org.dromara.followup.domain.vo.FuFormVariableImportVo;
import org.dromara.followup.domain.vo.FuFormVariableVo;

import java.util.Collection;
import java.util.List;

/**
 * 表单变量Service接口
 *
 * @author followup
 */
public interface IFuFormVariableService {

    /**
     * 查询表单变量
     *
     * @param id 主键
     * @return 表单变量
     */
    FuFormVariableVo queryById(Long id);

    /**
     * 分页查询表单变量列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 表单变量分页列表
     */
    PageResult<FuFormVariableVo> queryPageList(FuFormVariableBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的表单变量列表
     *
     * @param bo 查询条件
     * @return 表单变量列表
     */
    List<FuFormVariableVo> queryList(FuFormVariableBo bo);

    /**
     * 新增表单变量
     *
     * @param bo 表单变量
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFormVariableBo bo);

    /**
     * 修改表单变量
     *
     * @param bo 表单变量
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFormVariableBo bo);

    /**
     * 校验并批量删除表单变量信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * Excel 导入表单变量明细（追加，变量编码重复则报错）
     *
     * @param formId 表单ID
     * @param list   导入数据
     * @return 导入数量
     */
    int importVariables(Long formId, List<FuFormVariableImportVo> list);

    /**
     * 查询表单全部变量（按分组、排序）
     */
    List<FuFormVariableVo> listByForm(Long formId);
}
