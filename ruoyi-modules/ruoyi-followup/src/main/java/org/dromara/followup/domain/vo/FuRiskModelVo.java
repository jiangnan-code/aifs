package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuRiskModel;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 风险预测模型（Logistic 回归，系数来自院内建模结果）视图
 */
@Data
@AutoMapper(target = FuRiskModel.class)
public class FuRiskModelVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 模型名称 */
    private String modelName;
    /** 模型说明（来源、样本量、AUC 等） */
    private String description;
    /** 触发表单ID：该表单完成后自动计算（逗号分隔，多张表单任一完成即计算） */
    private String triggerFormIds;
    /** 截距 β0 */
    private BigDecimal intercept;
    /** 变量与系数 JSON（见 RiskVariable） */
    private String variables;
    /** 低-中风险截断（概率，≥ 为中风险） */
    private BigDecimal cutMedium;
    /** 中-高风险截断（概率，≥ 为高风险） */
    private BigDecimal cutHigh;
    /** 低风险自动入组计划 */
    private Long planLow;
    /** 中风险自动入组计划 */
    private Long planMedium;
    /** 高风险自动入组计划 */
    private Long planHigh;
    /** 高风险自动生成上转申请（Y/N） */
    private String autoReferHigh;
    /** 上转目标机构 */
    private String referToOrg;
    /** 上转目标科室 */
    private String referToDept;
    /** 状态（0启用 1停用） */
    private String status;
    private LocalDateTime createTime;
}
