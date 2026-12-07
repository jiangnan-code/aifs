package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuFormVariable;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;

/**
 * 表单变量业务对象 fu_form_variable
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuFormVariable.class, reverseConvertGenerate = false)
public class FuFormVariableBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 表单ID
     */
    @NotNull(message = "表单ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long formId;

    /**
     * 变量编码
     */
    @NotBlank(message = "变量编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String varCode;

    /**
     * 变量名称
     */
    @NotBlank(message = "变量名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String varName;

    /**
     * 变量类型(text/number/radio/checkbox/date/datetime/textarea/file)
     */
    @NotBlank(message = "变量类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String varType;

    /**
     * 单位
     */
    private String unit;

    /**
     * 选项(JSON数组)
     */
    private String options;

    /**
     * 是否必填(0否 1是)
     */
    private String required;

    /**
     * 最小值
     */
    private BigDecimal minValue;

    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 校验正则
     */
    private String regex;

    /**
     * 显示条件（SpEL，以 #变量编码 引用本表单其他变量，如 #sym == '口渴'），不满足时隐藏且不校验、不保存
     */
    private String showIf;

    /**
     * 计算公式（SpEL，如 #weight / ((#height / 100) ^ 2)），配置后为只读计算字段
     */
    private String formula;

    /**
     * 分组
     */
    private String groupName;

    /**
     * 排序
     */
    private Integer orderNum;

    /**
     * 说明
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
