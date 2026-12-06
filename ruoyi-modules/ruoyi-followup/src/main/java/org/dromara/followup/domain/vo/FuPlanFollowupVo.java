package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPlanFollowup;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 随访方案视图对象 fu_plan_followup
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPlanFollowup.class)
public class FuPlanFollowupVo implements Serializable {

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
     * 随访名称
     */
    @ExcelProperty(value = "随访名称")
    private String planName;

    /**
     * 随访类型(1单次 2周期)
     */
    @ExcelProperty(value = "随访类型")
    private String followupType;

    /**
     * 随访方式(1医生填写 2患者填写)
     */
    @ExcelProperty(value = "随访方式")
    private String followupMode;

    /**
     * 首次随访距方案开始天数
     */
    @ExcelProperty(value = "首次随访距方案开始天数")
    private Integer startOffsetDays;

    /**
     * 周期间隔天数
     */
    @ExcelProperty(value = "周期间隔天数")
    private Integer periodDays;

    /**
     * 随访次数(0不限)
     */
    @ExcelProperty(value = "随访次数")
    private Integer times;

    /**
     * 前置条件(SpEL)
     */
    @ExcelProperty(value = "前置条件")
    private String preCondition;

    /**
     * 生效条件(SpEL)
     */
    @ExcelProperty(value = "生效条件")
    private String effectCondition;

    /**
     * 提前提醒天数
     */
    @ExcelProperty(value = "提前提醒天数")
    private Integer remindBeforeDays;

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
