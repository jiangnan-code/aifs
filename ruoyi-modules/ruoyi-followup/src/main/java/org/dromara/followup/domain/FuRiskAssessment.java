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
 * 风险评估结果
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_risk_assessment")
public class FuRiskAssessment extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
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
}
