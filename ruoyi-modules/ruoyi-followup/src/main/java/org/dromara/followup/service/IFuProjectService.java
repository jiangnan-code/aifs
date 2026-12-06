package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuProjectBo;
import org.dromara.followup.domain.vo.FuProjectVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 随访项目Service接口
 *
 * @author followup
 */
public interface IFuProjectService {

    /**
     * 查询随访项目
     *
     * @param id 主键
     * @return 随访项目
     */
    FuProjectVo queryById(Long id);

    /**
     * 分页查询随访项目列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访项目分页列表
     */
    PageResult<FuProjectVo> queryPageList(FuProjectBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的随访项目列表
     *
     * @param bo 查询条件
     * @return 随访项目列表
     */
    List<FuProjectVo> queryList(FuProjectBo bo);

    /**
     * 新增随访项目
     *
     * @param bo 随访项目
     * @return 是否新增成功
     */
    Boolean insertByBo(FuProjectBo bo);

    /**
     * 修改随访项目
     *
     * @param bo 随访项目
     * @return 是否修改成功
     */
    Boolean updateByBo(FuProjectBo bo);

    /**
     * 校验并批量删除随访项目信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 项目状态流转：初始化->已发布->已关闭->已发布
     *
     * @param id     项目ID
     * @param status 目标状态
     * @return 是否成功
     */
    Boolean changeStatus(Long id, String status);

    /**
     * 按状态统计项目数量（列表多标签页使用），key=all/0/1/2
     */
    Map<String, Long> statusCount();

    /**
     * 校验项目可写（已关闭项目禁止写入）
     *
     * @param projectId 项目ID
     */
    void checkWritable(Long projectId);
}
