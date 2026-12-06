package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuFollowupTask;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 随访任务视图对象 fu_followup_task
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuFollowupTask.class)
public class FuFollowupTaskVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 患者健康方案ID
     */
    @ExcelProperty(value = "患者健康方案ID")
    private Long patientPlanId;

    /**
     * 随访方案ID
     */
    @ExcelProperty(value = "随访方案ID")
    private Long planFollowupId;

    /**
     * 患者ID
     */
    @ExcelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 负责医生ID
     */
    @ExcelProperty(value = "负责医生ID")
    private Long doctorId;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 组别ID
     */
    @ExcelProperty(value = "组别ID")
    private Long groupId;

    /**
     * 任务名称
     */
    @ExcelProperty(value = "任务名称")
    private String taskName;

    /**
     * 填写方式(1医生 2患者)
     */
    @ExcelProperty(value = "填写方式")
    private String fillMode;

    /**
     * 第几次
     */
    @ExcelProperty(value = "第几次")
    private Integer seqNo;

    /**
     * 计划执行时间
     */
    @ExcelProperty(value = "计划执行时间")
    private LocalDateTime planTime;

    /**
     * 实际执行时间
     */
    @ExcelProperty(value = "实际执行时间")
    private LocalDateTime actualTime;

    /**
     * 状态(0待执行 1已执行 2已取消)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;


    /**
     * 患者姓名（派生）
     */
    private String patientName;

    /**
     * 显示状态（派生）：done已完成 todo未完成 overdue已延期
     */
    private String displayStatus;

    /**
     * 显示文案（派生，患者端）：具体日期之前完成 / 逾期未完成 / 已完成
     */
    private String displayText;
}
