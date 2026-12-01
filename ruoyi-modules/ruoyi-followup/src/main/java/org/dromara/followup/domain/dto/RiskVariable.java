package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 风险模型变量。
 * <p>
 * source 取值：
 * <ul>
 *     <li>ANSWER：随访答案（按科研变量名 varCode 取患者最近一次答案）</li>
 *     <li>FORM_SCORE：某张表单的最近一次总分（formId）</li>
 *     <li>AGE：年龄；GENDER_FEMALE：女性=1；BMI 等可作为 ANSWER 采集</li>
 * </ul>
 * transform 取值：VALUE 原值（数值或分值） / EQUALS 等于 param 记 1 / GTE 大于等于 param 记 1 / LTE 小于等于 param 记 1
 */
@Data
public class RiskVariable implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 变量显示名 */
    private String label;
    /** 取值来源 */
    private String source;
    /** ANSWER 时的科研变量名 */
    private String varCode;
    /** FORM_SCORE 时的表单ID */
    private Long formId;
    /** 变换 */
    private String transform = "VALUE";
    /** 变换参数 */
    private String param;
    /** 回归系数 β */
    private BigDecimal coef;
}
