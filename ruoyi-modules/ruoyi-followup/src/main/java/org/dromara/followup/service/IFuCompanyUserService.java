package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuCompanyUserBo;
import org.dromara.followup.domain.vo.FuCompanyUserVo;

import java.util.Collection;
import java.util.List;

/**
 * 企业单位人员Service接口
 *
 * @author followup
 */
public interface IFuCompanyUserService {

    /**
     * 查询企业单位人员
     *
     * @param id 主键
     * @return 企业单位人员
     */
    FuCompanyUserVo queryById(Long id);

    /**
     * 分页查询企业单位人员列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 企业单位人员分页列表
     */
    PageResult<FuCompanyUserVo> queryPageList(FuCompanyUserBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的企业单位人员列表
     *
     * @param bo 查询条件
     * @return 企业单位人员列表
     */
    List<FuCompanyUserVo> queryList(FuCompanyUserBo bo);

    /**
     * 新增企业单位人员
     *
     * @param bo 企业单位人员
     * @return 是否新增成功
     */
    Boolean insertByBo(FuCompanyUserBo bo);

    /**
     * 修改企业单位人员
     *
     * @param bo 企业单位人员
     * @return 是否修改成功
     */
    Boolean updateByBo(FuCompanyUserBo bo);

    /**
     * 校验并批量删除企业单位人员信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
