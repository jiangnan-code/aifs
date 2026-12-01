package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 表单题目定义。
 * <p>
 * 一个题目同时承担三种角色：患者自填问卷题、AI 外呼话术节点、科研数据集变量。
 */
@Data
public class FormItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 题目编码（表单内唯一，作为跳题目标） */
    private String code;
    /** 书面题干（问卷展示） */
    private String title;
    /** 口语化问法（AI 外呼使用，空则用题干） */
    private String ask;
    /** 题型：SINGLE 单选 / MULTI 多选 / NUMBER 数值 / TEXT 文本 / YESNO 是否 / SCALE 0-10 评分 */
    private String type;
    /** 科研变量名（数据集列名，建议英文 snake_case） */
    private String varCode;
    /** 标准术语编码（可选，LOINC / SNOMED / 院内 CDE） */
    private String termCode;
    /** 数值单位 */
    private String unit;
    /** 是否必答 */
    private Boolean required = Boolean.TRUE;
    /** 选项 */
    private List<FormOption> options = new ArrayList<>();
    /** 数值正常下限 */
    private BigDecimal min;
    /** 数值正常上限 */
    private BigDecimal max;
    /** 超出正常范围的异常级别（HIGH/MEDIUM/LOW） */
    private String abnormalLevel;
    /** 异常提示 / 建议处置 */
    private String abnormalTip;
    /** 默认跳转题目编码（空 = 下一题，END = 结束） */
    private String next;
    /** 是否计入总分 */
    private Boolean scored = Boolean.FALSE;
    /** 前置条件：仅当 dependsOn 题目的答案取值在 dependsValues 中才询问 */
    private String dependsOn;
    /** 前置条件取值 */
    private List<String> dependsValues;
}
