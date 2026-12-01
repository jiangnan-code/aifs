package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuForm;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访表单业务对象
 */
@Data
@AutoMapper(target = FuForm.class, reverseConvertGenerate = false)
public class FuFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /** 表单名称 */
    @NotBlank(message = "表单名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String formName;

    /** 表单类型（FOLLOWUP 随访 / SATISFACTION 满意度 / SCALE 量表） */
    @NotBlank(message = "表单类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String formType;

    /** 适用诊断编码前缀，逗号分隔 */
    private String diagCodes;

    /** AI 开场白（支持 {name} {dept} {dischargeDate} {hospital} 变量） */
    private String openingText;

    /** AI 结束语 */
    private String closingText;

    /** 题目定义 JSON（见 FormItem） */
    @NotBlank(message = "题目定义 JSON不能为空", groups = {AddGroup.class, EditGroup.class})
    private String items;

    /** 总分分级规则 JSON：[{min, max, label, level, tip}]，如 PHQ-9 10-14 中度 */
    private String scoreRules;

    /** 版本号，题目变更自动 +1，记录保存提交时的版本以保证科研数据可追溯 */
    private Integer version;

    /** 状态（0启用 1停用） */
    private String status;

    /** 备注 */
    private String remark;

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
