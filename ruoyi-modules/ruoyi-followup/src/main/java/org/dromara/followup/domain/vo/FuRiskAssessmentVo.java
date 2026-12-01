package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuRiskAssessment;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 风险评估结果视图
 */
@Data
@AutoMapper(target = FuRiskAssessment.class)
public class FuRiskAssessmentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long patientId;
    private String patientName;
    private String orgName;
    private Long modelId;
    private String modelName;
    /** 触发的随访记录 */
    private Long recordId;
    /** 线性预测值 */
    private BigDecimal linearPredictor;
    /** 预测概率 */
    private BigDecimal probability;
    /** 风险分层 LOW / MEDIUM / HIGH */
    private String riskLevel;
    /** 变量取值与贡献 JSON */
    private String detail;
    /** 缺失变量（按 0 处理），逗号分隔 */
    private String missingVars;
    /** 自动处置说明 */
    private String actionTaken;
    private LocalDateTime createTime;
}
