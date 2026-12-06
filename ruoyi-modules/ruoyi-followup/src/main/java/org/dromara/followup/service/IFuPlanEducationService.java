package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanEducationBo;
import org.dromara.followup.domain.vo.FuPlanEducationVo;

import java.util.Collection;
import java.util.List;

/**
 * 宣教方案Service接口
 *
 * @author followup
 */
public interface IFuPlanEducationService {

    /**
     * 查询宣教方案
     *
     * @param id 主键
     * @return 宣教方案
     */
    FuPlanEducationVo queryById(Long id);

    /**
     * 分页查询宣教方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 宣教方案分页列表
     */
    PageResult<FuPlanEducationVo> queryPageList(FuPlanEducationBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的宣教方案列表
     *
     * @param bo 查询条件
     * @return 宣教方案列表
     */
    List<FuPlanEducationVo> queryList(FuPlanEducationBo bo);

    /**
     * 新增宣教方案
     *
     * @param bo 宣教方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPlanEducationBo bo);

    /**
     * 修改宣教方案
     *
     * @param bo 宣教方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPlanEducationBo bo);

    /**
     * 校验并批量删除宣教方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
