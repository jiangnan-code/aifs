package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPatientRelative;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 就诊人视图对象 fu_patient_relative
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPatientRelative.class)
public class FuPatientRelativeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 账号用户ID
     */
    @ExcelProperty(value = "账号用户ID")
    private Long userId;

    /**
     * 患者ID
     */
    @ExcelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 关系(self/parent/child/spouse/other)
     */
    @ExcelProperty(value = "关系")
    private String relation;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
