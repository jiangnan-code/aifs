package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 结构化答案。
 */
@Data
public class Answer implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 题目编码 */
    private String code;
    /** 科研变量名 */
    private String varCode;
    /** 标准化取值（选项 value / 数值 / 文本），多选逗号分隔 */
    private String value;
    /** 展示文字 */
    private String label;
    /** 多选值 */
    private List<String> values;
    /** 数值 */
    private BigDecimal number;
    /** 分值 */
    private BigDecimal score;
    /** 患者原话 */
    private String raw;
    /** 抽取置信度 0-1 */
    private Double confidence;
    /** 抽取来源 RULE / LLM / FORM / MANUAL */
    private String source;
    /** 异常级别 */
    private String abnormal;
    /** 异常提示 */
    private String tip;
}
