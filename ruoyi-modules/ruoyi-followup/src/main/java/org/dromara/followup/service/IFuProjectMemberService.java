package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuProjectMemberBo;
import org.dromara.followup.domain.vo.FuProjectMemberVo;

import java.util.Collection;
import java.util.List;

/**
 * 项目人员Service接口
 *
 * @author followup
 */
public interface IFuProjectMemberService {

    /**
     * 查询项目人员
     *
     * @param id 主键
     * @return 项目人员
     */
    FuProjectMemberVo queryById(Long id);

    /**
     * 分页查询项目人员列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 项目人员分页列表
     */
    PageResult<FuProjectMemberVo> queryPageList(FuProjectMemberBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的项目人员列表
     *
     * @param bo 查询条件
     * @return 项目人员列表
     */
    List<FuProjectMemberVo> queryList(FuProjectMemberBo bo);

    /**
     * 新增项目人员
     *
     * @param bo 项目人员
     * @return 是否新增成功
     */
    Boolean insertByBo(FuProjectMemberBo bo);

    /**
     * 修改项目人员
     *
     * @param bo 项目人员
     * @return 是否修改成功
     */
    Boolean updateByBo(FuProjectMemberBo bo);

    /**
     * 校验并批量删除项目人员信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
