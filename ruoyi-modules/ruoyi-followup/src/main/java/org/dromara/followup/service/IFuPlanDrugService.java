package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanDrugBo;
import org.dromara.followup.domain.vo.FuPlanDrugVo;

import java.util.Collection;
import java.util.List;

/**
 * 用药方案Service接口
 *
 * @author followup
 */
public interface IFuPlanDrugService {

    /**
     * 查询用药方案
     *
     * @param id 主键
     * @return 用药方案
     */
    FuPlanDrugVo queryById(Long id);

    /**
     * 分页查询用药方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用药方案分页列表
     */
    PageResult<FuPlanDrugVo> queryPageList(FuPlanDrugBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的用药方案列表
     *
     * @param bo 查询条件
     * @return 用药方案列表
     */
    List<FuPlanDrugVo> queryList(FuPlanDrugBo bo);

    /**
     * 新增用药方案
     *
     * @param bo 用药方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPlanDrugBo bo);

    /**
     * 修改用药方案
     *
     * @param bo 用药方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPlanDrugBo bo);

    /**
     * 校验并批量删除用药方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
