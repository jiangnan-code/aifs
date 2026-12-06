package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuDictDrugBo;
import org.dromara.followup.domain.vo.FuDictDrugVo;

import java.util.Collection;
import java.util.List;

/**
 * 用药字典Service接口
 *
 * @author followup
 */
public interface IFuDictDrugService {

    /**
     * 查询用药字典
     *
     * @param id 主键
     * @return 用药字典
     */
    FuDictDrugVo queryById(Long id);

    /**
     * 分页查询用药字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用药字典分页列表
     */
    PageResult<FuDictDrugVo> queryPageList(FuDictDrugBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的用药字典列表
     *
     * @param bo 查询条件
     * @return 用药字典列表
     */
    List<FuDictDrugVo> queryList(FuDictDrugBo bo);

    /**
     * 新增用药字典
     *
     * @param bo 用药字典
     * @return 是否新增成功
     */
    Boolean insertByBo(FuDictDrugBo bo);

    /**
     * 修改用药字典
     *
     * @param bo 用药字典
     * @return 是否修改成功
     */
    Boolean updateByBo(FuDictDrugBo bo);

    /**
     * 校验并批量删除用药字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
