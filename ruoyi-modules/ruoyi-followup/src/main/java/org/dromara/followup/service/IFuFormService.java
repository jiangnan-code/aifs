package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.vo.FuFormVo;

import java.util.Collection;
import java.util.List;

/**
 * CRF表单Service接口
 *
 * @author followup
 */
public interface IFuFormService {

    /**
     * 查询CRF表单
     *
     * @param id 主键
     * @return CRF表单
     */
    FuFormVo queryById(Long id);

    /**
     * 分页查询CRF表单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return CRF表单分页列表
     */
    PageResult<FuFormVo> queryPageList(FuFormBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的CRF表单列表
     *
     * @param bo 查询条件
     * @return CRF表单列表
     */
    List<FuFormVo> queryList(FuFormBo bo);

    /**
     * 新增CRF表单
     *
     * @param bo CRF表单
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFormBo bo);

    /**
     * 修改CRF表单
     *
     * @param bo CRF表单
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFormBo bo);

    /**
     * 校验并批量删除CRF表单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
