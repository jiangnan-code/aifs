package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelRequired;
import org.dromara.followup.domain.FuFormVariable;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 表单变量明细 Excel 导入对象
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuFormVariable.class)
public class FuFormVariableImportVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelRequired
    @ExcelProperty(value = "变量编码")
    private String varCode;

    @ExcelRequired
    @ExcelProperty(value = "变量名称")
    private String varName;

    /**
     * text/number/radio/checkbox/date/datetime/textarea/file
     */
    @ExcelRequired
    @ExcelProperty(value = "变量类型")
    private String varType;

    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 选项，多个用 | 分隔，导入时转换为 JSON 数组
     */
    @ExcelProperty(value = "选项")
    private String options;

    @ExcelProperty(value = "是否必填")
    private String required;

    @ExcelProperty(value = "最小值")
    private BigDecimal minValue;

    @ExcelProperty(value = "最大值")
    private BigDecimal maxValue;

    @ExcelProperty(value = "分组")
    private String groupName;

    @ExcelProperty(value = "排序")
    private Integer orderNum;

    @ExcelProperty(value = "说明")
    private String remark;
}
