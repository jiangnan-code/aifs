package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuAlertBo;
import org.dromara.followup.domain.vo.FuAlertVo;

import java.util.List;

/**
 * 异常工单服务
 */
public interface IFuAlertService {

    FuAlertVo queryById(Long id);

    PageResult<FuAlertVo> queryPageList(FuAlertBo bo, PageQuery pageQuery);

    List<FuAlertVo> queryList(FuAlertBo bo);

    /**
     * 认领工单
     */
    Boolean claim(Long id, String handlerName);

    /**
     * 处置工单（填写结果并关闭）
     */
    Boolean handle(Long id, String handlerName, String handleResult);
}
