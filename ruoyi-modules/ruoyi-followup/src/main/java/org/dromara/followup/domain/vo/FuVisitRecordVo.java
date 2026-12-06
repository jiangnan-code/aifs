package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuVisitRecord;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 就诊记录视图对象 fu_visit_record
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuVisitRecord.class)
public class FuVisitRecordVo implements Serializable {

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
     * 就诊日期
     */
    @ExcelProperty(value = "就诊日期")
    private LocalDate visitDate;

    /**
     * 医院
     */
    @ExcelProperty(value = "医院")
    private String hospital;

    /**
     * 科室
     */
    @ExcelProperty(value = "科室")
    private String dept;

    /**
     * 医生
     */
    @ExcelProperty(value = "医生")
    private String doctorName;

    /**
     * 诊断
     */
    @ExcelProperty(value = "诊断")
    private String diagnosis;

    /**
     * 下次复诊日期
     */
    @ExcelProperty(value = "下次复诊日期")
    private LocalDate nextVisitDate;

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
