package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * 随访记录（一次对话 / 一次自填 / 一次人工回访）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_record")
public class FuRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 任务ID */
    private Long taskId;
    /** 患者ID */
    private Long patientId;
    /** 表单ID */
    private Long formId;
    /** 作答时表单版本 */
    private Integer formVersion;
    /** 通道（AI_CALL / SMS_FORM / MANUAL / SIMULATION） */
    private String channel;
    /** 会话状态（ACTIVE / FINISHED / ESCALATED / ABORTED） */
    private String state;
    /** 当前题目编码（对话游标；cursor 为数据库保留字，列名 cur_item） */
    @TableField("cur_item")
    private String cursor;
    /** 当前题目追问次数 */
    private Integer retryCount;
    /** 对话转写 JSON */
    private String transcript;
    /** 结构化答案 JSON（题目编码 -> Answer） */
    private String answers;
    /** 量表 / 评分总分 */
    private BigDecimal totalScore;
    /** 风险等级（NONE/LOW/MEDIUM/HIGH） */
    private String riskLevel;
    /** 情绪（POSITIVE/NEUTRAL/NEGATIVE/ANGRY/DISTRESSED） */
    private String sentiment;
    /** AI 生成的随访小结 */
    private String summary;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 录音地址 */
    private String audioUrl;
    /** 执行人（人工回访时） */
    private String operatorName;
}
