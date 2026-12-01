package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 异常工单（随访发现的风险事件闭环）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_alert")
public class FuAlert extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 患者ID */
    private Long patientId;
    /** 患者姓名 */
    private String patientName;
    /** 科室 */
    private String deptName;

    /** 机构（医共体成员院 / 院区） */
    private String orgName;
    /** 任务ID */
    private Long taskId;
    /** 记录ID */
    private Long recordId;
    /** 级别（HIGH / MEDIUM / LOW） */
    private String alertLevel;
    /** 类型（SYMPTOM 症状 / SAFETY 安全 / CONSULT 咨询 / EMOTION 情绪 / NO_CONTACT 失联 / COMPLAINT 投诉） */
    private String alertType;
    /** 题目编码 */
    private String itemCode;
    /** 异常描述 */
    private String content;
    /** 证据（患者原话） */
    private String evidence;
    /** 建议处置 */
    private String suggestion;
    /** 状态（OPEN / PROCESSING / CLOSED） */
    private String status;
    /** 处置截止时间（按级别 SLA） */
    private LocalDateTime dueTime;
    /** 处置人 */
    private String handlerName;
    /** 处置时间 */
    private LocalDateTime handleTime;
    /** 处置结果 */
    private String handleResult;

    /** 合并的预警条数 */
    private Integer mergedCount;
}
