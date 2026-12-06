package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFormRecordBo;
import org.dromara.followup.domain.vo.FuFormRecordVo;

import java.util.Collection;
import java.util.List;

/**
 * 表单填写记录Service接口
 *
 * @author followup
 */
public interface IFuFormRecordService {

    /**
     * 查询表单填写记录
     *
     * @param id 主键
     * @return 表单填写记录
     */
    FuFormRecordVo queryById(Long id);

    /**
     * 分页查询表单填写记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 表单填写记录分页列表
     */
    PageResult<FuFormRecordVo> queryPageList(FuFormRecordBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的表单填写记录列表
     *
     * @param bo 查询条件
     * @return 表单填写记录列表
     */
    List<FuFormRecordVo> queryList(FuFormRecordBo bo);

    /**
     * 新增表单填写记录
     *
     * @param bo 表单填写记录
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFormRecordBo bo);

    /**
     * 修改表单填写记录
     *
     * @param bo 表单填写记录
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFormRecordBo bo);

    /**
     * 校验并批量删除表单填写记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
