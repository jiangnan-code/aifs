package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuDictDietBo;
import org.dromara.followup.domain.vo.FuDictDietVo;

import java.util.Collection;
import java.util.List;

/**
 * 饮食字典Service接口
 *
 * @author followup
 */
public interface IFuDictDietService {

    /**
     * 查询饮食字典
     *
     * @param id 主键
     * @return 饮食字典
     */
    FuDictDietVo queryById(Long id);

    /**
     * 分页查询饮食字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 饮食字典分页列表
     */
    PageResult<FuDictDietVo> queryPageList(FuDictDietBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的饮食字典列表
     *
     * @param bo 查询条件
     * @return 饮食字典列表
     */
    List<FuDictDietVo> queryList(FuDictDietBo bo);

    /**
     * 新增饮食字典
     *
     * @param bo 饮食字典
     * @return 是否新增成功
     */
    Boolean insertByBo(FuDictDietBo bo);

    /**
     * 修改饮食字典
     *
     * @param bo 饮食字典
     * @return 是否修改成功
     */
    Boolean updateByBo(FuDictDietBo bo);

    /**
     * 校验并批量删除饮食字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
