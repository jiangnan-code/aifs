package org.dromara.followup.domain.vo;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.io.Serial;
import java.io.Serializable;

/**
 * 出院患者 Excel 导入模板（日期列兼容 yyyy-MM-dd / yyyy/M/d / yyyyMMdd）
 */
@Data
public class FuPatientImportVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("住院号")
    private String patientNo;
    @ExcelProperty("姓名*")
    private String patientName;
    @ExcelProperty("性别(男/女)")
    private String gender;
    @ExcelProperty("出生日期")
    private String birthDate;
    @ExcelProperty("联系电话*")
    private String phone;
    @ExcelProperty("家属电话")
    private String contactPhone;
    @ExcelProperty("机构/院区")
    private String orgName;
    @ExcelProperty("出院科室")
    private String deptName;
    @ExcelProperty("主诊断编码(ICD-10)")
    private String diagCode;
    @ExcelProperty("主诊断名称")
    private String diagName;
    @ExcelProperty("手术/操作")
    private String operationName;
    @ExcelProperty("入院日期")
    private String admissionDate;
    @ExcelProperty("出院日期*")
    private String dischargeDate;
    @ExcelProperty("主管医生")
    private String doctorName;
    @ExcelProperty("科研知情同意(是/否)")
    private String researchConsent;
}
