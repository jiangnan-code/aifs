package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuRecord;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访记录业务对象
 */
@Data
@AutoMapper(target = FuRecord.class, reverseConvertGenerate = false)
public class FuRecordBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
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

    /** 当前题目编码（对话游标） */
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

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
