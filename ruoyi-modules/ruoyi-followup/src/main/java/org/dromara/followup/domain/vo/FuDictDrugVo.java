package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuDictDrug;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 用药字典视图对象 fu_dict_drug
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuDictDrug.class)
public class FuDictDrugVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 药物名称
     */
    @ExcelProperty(value = "药物名称")
    private String drugName;

    /**
     * 规格
     */
    @ExcelProperty(value = "规格")
    private String spec;

    /**
     * 剂量
     */
    @ExcelProperty(value = "剂量")
    private String dosage;

    /**
     * 频次
     */
    @ExcelProperty(value = "频次")
    private String frequency;

    /**
     * 用法
     */
    @ExcelProperty(value = "用法")
    private String usageMethod;

    /**
     * 状态(0正常 1停用)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
