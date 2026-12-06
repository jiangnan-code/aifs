package org.dromara.followup.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 患者端注册/就诊人信息
 *
 * @author followup
 */
@Data
public class PatientRegisterBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 姓名 */
    @NotBlank(message = "姓名不能为空")
    private String name;

    /** 性别（0男 1女 2未知） */
    @NotBlank(message = "性别不能为空")
    private String gender;

    /** 身份证号 */
    @Pattern(regexp = "^$|^\\d{17}[\\dXx]$", message = "身份证号格式不正确")
    private String idCard;

    /** 出生日期 */
    @NotNull(message = "出生日期不能为空")
    private LocalDate birthDate;

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /** 与账号本人关系（就诊人使用：parent/child/spouse/other） */
    private String relation;
}
