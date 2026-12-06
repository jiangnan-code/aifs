package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatient;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 患者业务对象 fu_patient
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPatient.class, reverseConvertGenerate = false)
public class FuPatientBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 患者账号ID
     */
    private Long userId;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空", groups = {AddGroup.class, EditGroup.class})
    private String name;

    /**
     * 性别(0男 1女 2未知)
     */
    @NotBlank(message = "性别不能为空", groups = {AddGroup.class, EditGroup.class})
    private String gender;

    /**
     * 出生日期
     */
    @NotNull(message = "出生日期不能为空", groups = {AddGroup.class, EditGroup.class})
    private LocalDate birthDate;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空", groups = {AddGroup.class, EditGroup.class})
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 疾病信息
     */
    private String diseaseInfo;

    /**
     * 身高(cm)
     */
    private BigDecimal height;

    /**
     * 体重(kg)
     */
    private BigDecimal weight;

    /**
     * BMI
     */
    private BigDecimal bmi;

    /**
     * 住址
     */
    private String address;

    /**
     * 来源(1医生新增 2患者注册 3导入)
     */
    private String source;

    /**
     * 备注
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
