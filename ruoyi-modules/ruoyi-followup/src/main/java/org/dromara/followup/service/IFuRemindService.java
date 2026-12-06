package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuRemindBo;
import org.dromara.followup.domain.vo.FuRemindVo;

import java.util.Collection;
import java.util.List;

/**
 * 提醒Service接口
 *
 * @author followup
 */
public interface IFuRemindService {

    /**
     * 查询提醒
     *
     * @param id 主键
     * @return 提醒
     */
    FuRemindVo queryById(Long id);

    /**
     * 分页查询提醒列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 提醒分页列表
     */
    PageResult<FuRemindVo> queryPageList(FuRemindBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的提醒列表
     *
     * @param bo 查询条件
     * @return 提醒列表
     */
    List<FuRemindVo> queryList(FuRemindBo bo);

    /**
     * 新增提醒
     *
     * @param bo 提醒
     * @return 是否新增成功
     */
    Boolean insertByBo(FuRemindBo bo);

    /**
     * 修改提醒
     *
     * @param bo 提醒
     * @return 是否修改成功
     */
    Boolean updateByBo(FuRemindBo bo);

    /**
     * 校验并批量删除提醒信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
