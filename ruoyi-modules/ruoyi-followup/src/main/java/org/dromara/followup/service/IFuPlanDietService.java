package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanDietBo;
import org.dromara.followup.domain.vo.FuPlanDietVo;

import java.util.Collection;
import java.util.List;

/**
 * 饮食方案Service接口
 *
 * @author followup
 */
public interface IFuPlanDietService {

    /**
     * 查询饮食方案
     *
     * @param id 主键
     * @return 饮食方案
     */
    FuPlanDietVo queryById(Long id);

    /**
     * 分页查询饮食方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 饮食方案分页列表
     */
    PageResult<FuPlanDietVo> queryPageList(FuPlanDietBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的饮食方案列表
     *
     * @param bo 查询条件
     * @return 饮食方案列表
     */
    List<FuPlanDietVo> queryList(FuPlanDietBo bo);

    /**
     * 新增饮食方案
     *
     * @param bo 饮食方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPlanDietBo bo);

    /**
     * 修改饮食方案
     *
     * @param bo 饮食方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPlanDietBo bo);

    /**
     * 校验并批量删除饮食方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
