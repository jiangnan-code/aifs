package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 随访计划节点：出院后第 N 天，用某张表单，经某通道随访。
 */
@Data
public class PlanNode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 节点名称，如 出院后7天 */
    private String name;
    /** 科研时间点编码，如 D7 */
    private String timepoint;
    /** 出院后天数 */
    private Integer offsetDays;
    /** 时间窗（天），超过视为该时间点失访 */
    private Integer windowDays = 7;
    /** 表单ID */
    private Long formId;
    /** 首选通道 AI_CALL / SMS_FORM / MANUAL */
    private String channel = "AI_CALL";
}
