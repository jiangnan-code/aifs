package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuFormVariable;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 表单变量视图对象 fu_form_variable
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuFormVariable.class)
public class FuFormVariableVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 表单ID
     */
    @ExcelProperty(value = "表单ID")
    private Long formId;

    /**
     * 变量编码
     */
    @ExcelProperty(value = "变量编码")
    private String varCode;

    /**
     * 变量名称
     */
    @ExcelProperty(value = "变量名称")
    private String varName;

    /**
     * 变量类型(text/number/radio/checkbox/date/datetime/textarea/file)
     */
    @ExcelProperty(value = "变量类型")
    private String varType;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 选项(JSON数组)
     */
    @ExcelProperty(value = "选项")
    private String options;

    /**
     * 是否必填(0否 1是)
     */
    @ExcelProperty(value = "是否必填")
    private String required;

    /**
     * 最小值
     */
    @ExcelProperty(value = "最小值")
    private BigDecimal minValue;

    /**
     * 最大值
     */
    @ExcelProperty(value = "最大值")
    private BigDecimal maxValue;

    /**
     * 校验正则
     */
    @ExcelProperty(value = "校验正则")
    private String regex;

    /**
     * 分组
     */
    @ExcelProperty(value = "分组")
    private String groupName;

    /**
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Integer orderNum;

    /**
     * 说明
     */
    @ExcelProperty(value = "说明")
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
