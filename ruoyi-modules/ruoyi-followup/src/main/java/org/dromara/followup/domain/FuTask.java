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
 * 随访任务（计划节点实例化）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_task")
public class FuTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 患者ID */
    private Long patientId;
    /** 患者姓名（冗余，便于列表） */
    private String patientName;
    /** 科室（冗余） */
    private String deptName;

    /** 机构（医共体成员院 / 院区） */
    private String orgName;
    /** 诊断（冗余） */
    private String diagName;
    /** 计划ID */
    private Long planId;
    /** 表单ID */
    private Long formId;
    /** 节点名称，如 出院后7天 */
    private String nodeName;
    /** 科研时间点编码，如 D7 / M1 / M3 */
    private String timepoint;
    /** 首选通道（AI_CALL / SMS_FORM / MANUAL） */
    private String channel;
    /** 计划执行时间 */
    private LocalDateTime planTime;
    /** 时间窗截止（超过视为该时间点失访） */
    private LocalDateTime deadline;
    /** 状态（PENDING / CALLING / COMPLETED / NO_ANSWER / SMS_SENT / ESCALATED / CANCELLED / LOST） */
    private String status;
    /** 已尝试次数 */
    private Integer attempts;
    /** 下次重试时间 */
    private LocalDateTime nextRetryTime;
    /** 完成时间 */
    private LocalDateTime completeTime;
    /** 风险等级 */
    private String riskLevel;
    /** 关联随访记录ID */
    private Long recordId;
    /** 患者自填链接令牌 */
    private String accessToken;
    /** 备注 */
    private String remark;
}
