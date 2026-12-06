package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPlanDrug;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 用药方案视图对象 fu_plan_drug
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPlanDrug.class)
public class FuPlanDrugVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 项目组别ID
     */
    @ExcelProperty(value = "项目组别ID")
    private Long groupId;

    /**
     * 用药字典ID
     */
    @ExcelProperty(value = "用药字典ID")
    private Long dictId;

    /**
     * 药物名称
     */
    @ExcelProperty(value = "药物名称")
    private String drugName;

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
     * 提醒时间(HH
     */
    @ExcelProperty(value = "提醒时间")
    private String remindTime;

    /**
     * 持续天数
     */
    @ExcelProperty(value = "持续天数")
    private Integer durationDays;

    /**
     * 生效状态(0生效 1失效)
     */
    @ExcelProperty(value = "生效状态")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
