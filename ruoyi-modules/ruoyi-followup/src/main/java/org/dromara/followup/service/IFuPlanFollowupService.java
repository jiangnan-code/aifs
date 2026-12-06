package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanFollowupBo;
import org.dromara.followup.domain.vo.FuPlanFollowupVo;

import java.util.Collection;
import java.util.List;

/**
 * 随访方案Service接口
 *
 * @author followup
 */
public interface IFuPlanFollowupService {

    /**
     * 查询随访方案
     *
     * @param id 主键
     * @return 随访方案
     */
    FuPlanFollowupVo queryById(Long id);

    /**
     * 分页查询随访方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访方案分页列表
     */
    PageResult<FuPlanFollowupVo> queryPageList(FuPlanFollowupBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的随访方案列表
     *
     * @param bo 查询条件
     * @return 随访方案列表
     */
    List<FuPlanFollowupVo> queryList(FuPlanFollowupBo bo);

    /**
     * 新增随访方案
     *
     * @param bo 随访方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPlanFollowupBo bo);

    /**
     * 修改随访方案
     *
     * @param bo 随访方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPlanFollowupBo bo);

    /**
     * 校验并批量删除随访方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
