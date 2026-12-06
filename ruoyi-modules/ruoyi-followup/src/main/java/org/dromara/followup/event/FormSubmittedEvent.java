package org.dromara.followup.event;

/**
 * 表单提交事件（事务提交后触发预警规则评估等异步处理）
 *
 * @param recordId  表单记录ID
 * @param patientId 患者ID
 * @param formId    表单ID
 * @param projectId 项目ID
 * @author followup
 */
public record FormSubmittedEvent(Long recordId, Long patientId, Long formId, Long projectId) {
}
