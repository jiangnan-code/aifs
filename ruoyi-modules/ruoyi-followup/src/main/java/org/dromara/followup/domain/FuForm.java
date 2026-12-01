package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 随访表单 / AI 话术（问卷 + 外呼脚本一体）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_form")
public class FuForm extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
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
    /** 删除标志 */
    @TableLogic
    private String delFlag;
}
