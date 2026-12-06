package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPatientArchive;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 健康档案视图对象 fu_patient_archive
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPatientArchive.class)
public class FuPatientArchiveVo implements Serializable {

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
     * 疾病诊断
     */
    @ExcelProperty(value = "疾病诊断")
    private String diagnosis;

    /**
     * 病程
     */
    @ExcelProperty(value = "病程")
    private String diseaseCourse;

    /**
     * 并发症
     */
    @ExcelProperty(value = "并发症")
    private String complication;

    /**
     * 过敏史
     */
    @ExcelProperty(value = "过敏史")
    private String allergy;

    /**
     * 既往史
     */
    @ExcelProperty(value = "既往史")
    private String medicalHistory;

    /**
     * 家族史
     */
    @ExcelProperty(value = "家族史")
    private String familyHistory;

    /**
     * 吸烟(0否 1是)
     */
    @ExcelProperty(value = "吸烟")
    private String smoking;

    /**
     * 饮酒(0否 1是)
     */
    @ExcelProperty(value = "饮酒")
    private String drinking;

    /**
     * 扩展数据(JSON)
     */
    private String extData;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
