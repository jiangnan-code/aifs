package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuCompanyBo;
import org.dromara.followup.domain.vo.FuCompanyVo;

import java.util.Collection;
import java.util.List;

/**
 * 合作企业Service接口
 *
 * @author followup
 */
public interface IFuCompanyService {

    /**
     * 查询合作企业
     *
     * @param id 主键
     * @return 合作企业
     */
    FuCompanyVo queryById(Long id);

    /**
     * 分页查询合作企业列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 合作企业分页列表
     */
    PageResult<FuCompanyVo> queryPageList(FuCompanyBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的合作企业列表
     *
     * @param bo 查询条件
     * @return 合作企业列表
     */
    List<FuCompanyVo> queryList(FuCompanyBo bo);

    /**
     * 新增合作企业
     *
     * @param bo 合作企业
     * @return 是否新增成功
     */
    Boolean insertByBo(FuCompanyBo bo);

    /**
     * 修改合作企业
     *
     * @param bo 合作企业
     * @return 是否修改成功
     */
    Boolean updateByBo(FuCompanyBo bo);

    /**
     * 校验并批量删除合作企业信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
