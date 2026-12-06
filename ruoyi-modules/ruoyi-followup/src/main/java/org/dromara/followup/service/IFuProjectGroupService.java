package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuProjectGroupBo;
import org.dromara.followup.domain.vo.FuProjectGroupVo;

import java.util.Collection;
import java.util.List;

/**
 * 项目组别Service接口
 *
 * @author followup
 */
public interface IFuProjectGroupService {

    /**
     * 查询项目组别
     *
     * @param id 主键
     * @return 项目组别
     */
    FuProjectGroupVo queryById(Long id);

    /**
     * 分页查询项目组别列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 项目组别分页列表
     */
    PageResult<FuProjectGroupVo> queryPageList(FuProjectGroupBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的项目组别列表
     *
     * @param bo 查询条件
     * @return 项目组别列表
     */
    List<FuProjectGroupVo> queryList(FuProjectGroupBo bo);

    /**
     * 新增项目组别
     *
     * @param bo 项目组别
     * @return 是否新增成功
     */
    Boolean insertByBo(FuProjectGroupBo bo);

    /**
     * 修改项目组别
     *
     * @param bo 项目组别
     * @return 是否修改成功
     */
    Boolean updateByBo(FuProjectGroupBo bo);

    /**
     * 校验并批量删除项目组别信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
