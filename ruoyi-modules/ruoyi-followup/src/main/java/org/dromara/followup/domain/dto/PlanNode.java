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
    /** 出院后天数（anchor=DISCHARGE） */
    private Integer offsetDays;
    /** 时间锚点：DISCHARGE 出院日期（按天） / SURGERY 手术时间（按小时，围术期研究用） */
    private String anchor = "DISCHARGE";
    /** 距手术的小时数（anchor=SURGERY，可为负，如 -24 = 术前 1 天） */
    private Integer offsetHours;
    /** 小时级时间窗（anchor=SURGERY，默认 6 小时） */
    private Integer windowHours;
    /** 时间窗（天），超过视为该时间点失访 */
    private Integer windowDays = 7;
    /** 表单ID */
    private Long formId;
    /** 首选通道 AI_CALL / SMS_FORM / MANUAL / REMIND（仅提醒，不做问卷） */
    private String channel = "AI_CALL";
    /** 提醒内容（REMIND 节点，支持 {name} {dept} {hospital}） */
    private String message;
    /** 该节点完成后推送的宣教ID */
    private java.util.List<Long> educationIds = new java.util.ArrayList<>();
}
