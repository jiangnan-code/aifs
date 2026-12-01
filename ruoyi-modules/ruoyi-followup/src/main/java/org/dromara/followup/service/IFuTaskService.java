package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuTaskBo;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.domain.vo.FuTaskVo;

import java.util.Collection;
import java.util.List;

/**
 * 随访任务服务
 */
public interface IFuTaskService {

    FuTaskVo queryById(Long id);

    PageResult<FuTaskVo> queryPageList(FuTaskBo bo, PageQuery pageQuery);

    List<FuTaskVo> queryList(FuTaskBo bo);

    /**
     * 新增临时随访任务（不依附计划）
     */
    Boolean insertByBo(FuTaskBo bo);

    /**
     * 改期 / 改通道
     */
    Boolean updateByBo(FuTaskBo bo);

    Boolean cancel(Collection<Long> ids, String reason);

    /**
     * 发送自填问卷短信
     */
    void sendFormSms(Long taskId);

    /**
     * 任务的全部随访记录
     */
    List<FuRecordVo> records(Long taskId);

    /**
     * 患者的全部随访记录（时间轴）
     */
    List<FuRecordVo> patientRecords(Long patientId);

    FuRecordVo recordById(Long recordId);
}
