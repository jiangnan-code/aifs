package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuVisitRecordBo;
import org.dromara.followup.domain.vo.FuVisitRecordVo;

import java.util.Collection;
import java.util.List;

/**
 * 就诊记录Service接口
 *
 * @author followup
 */
public interface IFuVisitRecordService {

    /**
     * 查询就诊记录
     *
     * @param id 主键
     * @return 就诊记录
     */
    FuVisitRecordVo queryById(Long id);

    /**
     * 分页查询就诊记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 就诊记录分页列表
     */
    PageResult<FuVisitRecordVo> queryPageList(FuVisitRecordBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的就诊记录列表
     *
     * @param bo 查询条件
     * @return 就诊记录列表
     */
    List<FuVisitRecordVo> queryList(FuVisitRecordBo bo);

    /**
     * 新增就诊记录
     *
     * @param bo 就诊记录
     * @return 是否新增成功
     */
    Boolean insertByBo(FuVisitRecordBo bo);

    /**
     * 修改就诊记录
     *
     * @param bo 就诊记录
     * @return 是否修改成功
     */
    Boolean updateByBo(FuVisitRecordBo bo);

    /**
     * 校验并批量删除就诊记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
