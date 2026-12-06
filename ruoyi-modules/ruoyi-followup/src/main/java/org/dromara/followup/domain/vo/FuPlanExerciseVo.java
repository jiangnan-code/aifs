package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPlanExercise;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 运动方案视图对象 fu_plan_exercise
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPlanExercise.class)
public class FuPlanExerciseVo implements Serializable {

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
     * 运动字典ID
     */
    @ExcelProperty(value = "运动字典ID")
    private Long dictId;

    /**
     * 运动项目
     */
    @ExcelProperty(value = "运动项目")
    private String exerciseName;

    /**
     * 强度
     */
    @ExcelProperty(value = "强度")
    private String intensity;

    /**
     * 时长
     */
    @ExcelProperty(value = "时长")
    private String duration;

    /**
     * 频次
     */
    @ExcelProperty(value = "频次")
    private String frequency;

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
