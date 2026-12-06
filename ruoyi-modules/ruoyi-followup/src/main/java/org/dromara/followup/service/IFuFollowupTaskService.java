package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;

import java.util.Collection;
import java.util.List;

/**
 * 随访任务Service接口
 *
 * @author followup
 */
public interface IFuFollowupTaskService {

    /**
     * 查询随访任务
     *
     * @param id 主键
     * @return 随访任务
     */
    FuFollowupTaskVo queryById(Long id);

    /**
     * 分页查询随访任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访任务分页列表
     */
    PageResult<FuFollowupTaskVo> queryPageList(FuFollowupTaskBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的随访任务列表
     *
     * @param bo 查询条件
     * @return 随访任务列表
     */
    List<FuFollowupTaskVo> queryList(FuFollowupTaskBo bo);

    /**
     * 新增随访任务
     *
     * @param bo 随访任务
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFollowupTaskBo bo);

    /**
     * 修改随访任务
     *
     * @param bo 随访任务
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFollowupTaskBo bo);

    /**
     * 校验并批量删除随访任务信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
