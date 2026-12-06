package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuAlertRecordBo;
import org.dromara.followup.domain.vo.FuAlertRecordVo;

import java.util.Collection;
import java.util.List;

/**
 * 预警记录Service接口
 *
 * @author followup
 */
public interface IFuAlertRecordService {

    /**
     * 查询预警记录
     *
     * @param id 主键
     * @return 预警记录
     */
    FuAlertRecordVo queryById(Long id);

    /**
     * 分页查询预警记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 预警记录分页列表
     */
    PageResult<FuAlertRecordVo> queryPageList(FuAlertRecordBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的预警记录列表
     *
     * @param bo 查询条件
     * @return 预警记录列表
     */
    List<FuAlertRecordVo> queryList(FuAlertRecordBo bo);

    /**
     * 新增预警记录
     *
     * @param bo 预警记录
     * @return 是否新增成功
     */
    Boolean insertByBo(FuAlertRecordBo bo);

    /**
     * 修改预警记录
     *
     * @param bo 预警记录
     * @return 是否修改成功
     */
    Boolean updateByBo(FuAlertRecordBo bo);

    /**
     * 校验并批量删除预警记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 处理预警
     *
     * @param id           预警ID
     * @param handleStatus 1已处理 2忽略
     * @param note         处理意见
     */
    void handle(Long id, String handleStatus, String note);
}
