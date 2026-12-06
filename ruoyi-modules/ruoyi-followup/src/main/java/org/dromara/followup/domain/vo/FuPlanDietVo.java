package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPlanDiet;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 饮食方案视图对象 fu_plan_diet
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPlanDiet.class)
public class FuPlanDietVo implements Serializable {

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
     * 饮食字典ID
     */
    @ExcelProperty(value = "饮食字典ID")
    private Long dictId;

    /**
     * 饮食说明
     */
    @ExcelProperty(value = "饮食说明")
    private String dietDesc;

    /**
     * 餐次
     */
    @ExcelProperty(value = "餐次")
    private String mealType;

    /**
     * 提醒时间(HH
     */
    @ExcelProperty(value = "提醒时间")
    private String remindTime;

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
