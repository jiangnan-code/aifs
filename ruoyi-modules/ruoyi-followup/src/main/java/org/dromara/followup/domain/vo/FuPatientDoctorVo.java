package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPatientDoctor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 患者医生绑定视图对象 fu_patient_doctor
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPatientDoctor.class)
public class FuPatientDoctorVo implements Serializable {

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
     * 医生用户ID
     */
    @ExcelProperty(value = "医生用户ID")
    private Long doctorId;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 组别ID(空为待分配)
     */
    @ExcelProperty(value = "组别ID")
    private Long groupId;

    /**
     * 绑定状态(0已绑定 1已解绑)
     */
    @ExcelProperty(value = "绑定状态")
    private String bindStatus;

    /**
     * 绑定时间
     */
    @ExcelProperty(value = "绑定时间")
    private LocalDateTime bindTime;

    /**
     * 来源(1医生新增 2扫码)
     */
    @ExcelProperty(value = "来源")
    private String source;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
