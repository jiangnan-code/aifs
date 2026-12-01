package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuAnswer;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 随访答案明细（一题一行，便于 SQL 统计与对接）视图
 */
@Data
@AutoMapper(target = FuAnswer.class)
public class FuAnswerVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long recordId;
    private Long taskId;
    private Long patientId;
    private Long formId;
    private Integer formVersion;
    /** 时间点 */
    private String timepoint;
    /** 题目编码 */
    private String itemCode;
    /** 科研变量名 */
    private String varCode;
    /** 取值编码 */
    private String answerValue;
    /** 取值文字 */
    private String answerLabel;
    /** 数值 */
    private BigDecimal answerNumber;
    /** 分值 */
    private BigDecimal score;
    /** 异常级别 */
    private String abnormal;
    /** 来源 RULE/LLM/FORM/MANUAL/QC */
    private String source;
    /** 置信度 */
    private BigDecimal confidence;
    /** 患者原话 */
    private String raw;
    private LocalDateTime createTime;
}
