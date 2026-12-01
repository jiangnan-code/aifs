package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuForm;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访表单视图对象
 */
@Data
@AutoMapper(target = FuForm.class)
public class FuFormVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 表单名称 */
    private String formName;

    /** 表单类型（FOLLOWUP 随访 / SATISFACTION 满意度 / SCALE 量表） */
    private String formType;

    /** 适用诊断编码前缀，逗号分隔 */
    private String diagCodes;

    /** AI 开场白（支持 {name} {dept} {dischargeDate} {hospital} 变量） */
    private String openingText;

    /** AI 结束语 */
    private String closingText;

    /** 题目定义 JSON（见 FormItem） */
    private String items;

    /** 总分分级规则 JSON：[{min, max, label, level, tip}]，如 PHQ-9 10-14 中度 */
    private String scoreRules;

    /** 版本号，题目变更自动 +1，记录保存提交时的版本以保证科研数据可追溯 */
    private Integer version;

    /** 状态（0启用 1停用） */
    private String status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

}
