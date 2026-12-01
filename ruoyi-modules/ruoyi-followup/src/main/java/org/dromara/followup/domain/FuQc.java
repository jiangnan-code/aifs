package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 随访质控抽检
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_qc")
public class FuQc extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 被抽检的随访记录 */
    private Long recordId;
    private Long taskId;
    private String patientName;
    private String channel;
    /** 抽检批次 */
    private String batchNo;
    /** 状态（PENDING / DONE） */
    private String status;
    /** 题目数 */
    private Integer itemTotal;
    /** 识别正确题数 */
    private Integer itemCorrect;
    /** 准确率 % */
    private BigDecimal accuracy;
    /** 是否漏报异常 */
    private String missedAbnormal;
    /** 逐题结论 JSON：[{code, correct, correctedValue}] */
    private String detail;
    /** 质检意见 */
    private String comment;
    /** 质检人 */
    private String reviewerName;
    private LocalDateTime reviewTime;
}
