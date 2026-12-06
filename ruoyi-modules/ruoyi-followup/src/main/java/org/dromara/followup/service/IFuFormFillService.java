package org.dromara.followup.service;

import org.dromara.followup.domain.dto.FormFillBo;
import org.dromara.followup.domain.dto.TaskFormDetailVo;

import java.util.Map;

/**
 * 随访任务表单填写服务
 *
 * @author followup
 */
public interface IFuFormFillService {

    /**
     * 任务填写详情（医生或患者本人）
     */
    TaskFormDetailVo taskDetail(Long taskId, boolean asPatient);

    /**
     * 保存/提交单张表单；任务下全部表单提交后任务自动变为已执行
     *
     * @param bo        填写请求
     * @param asPatient 是否患者本人填写
     * @return 表单记录ID
     */
    Long save(FormFillBo bo, boolean asPatient);

    /**
     * 提交整个随访任务（全部表单均已提交时），待执行 -> 已执行
     */
    void completeTask(Long taskId, boolean asPatient);

    /**
     * 患者随访统计：随访次数、患者填写次数、有效表单数量
     */
    Map<String, Long> patientStats(Long patientId);
}
