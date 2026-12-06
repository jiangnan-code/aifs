package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPatientPlan;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 患者健康方案视图对象 fu_patient_plan
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPatientPlan.class)
public class FuPatientPlanVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 患者ID
     */
    @ExcelProperty(value = "患者ID")
    private Long patientId;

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
     * 负责医生ID
     */
    @ExcelProperty(value = "负责医生ID")
    private Long doctorId;

    /**
     * 状态(0进行中 1已切换 2已取消)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 开始日期
     */
    @ExcelProperty(value = "开始日期")
    private LocalDate startDate;

    /**
     * 终止日期
     */
    @ExcelProperty(value = "终止日期")
    private LocalDate endDate;

    /**
     * 上一个方案ID
     */
    @ExcelProperty(value = "上一个方案ID")
    private Long prevPlanId;

    /**
     * 取消/切换原因
     */
    @ExcelProperty(value = "取消/切换原因")
    private String cancelReason;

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
     * 项目名称（派生）
     */
    private String projectName;

    /**
     * 组别名称（派生）
     */
    private String groupName;
}
