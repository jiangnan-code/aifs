package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.common.sensitive.annotation.Sensitive;
import org.dromara.common.sensitive.core.SensitiveStrategy;
import org.dromara.followup.domain.FuPatient;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 患者视图对象 fu_patient
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPatient.class)
public class FuPatientVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 患者账号ID
     */
    @ExcelProperty(value = "患者账号ID")
    private Long userId;

    /**
     * 姓名
     */
    @ExcelProperty(value = "姓名")
    private String name;

    /**
     * 性别(0男 1女 2未知)
     */
    @ExcelProperty(value = "性别")
    private String gender;

    /**
     * 出生日期
     */
    @ExcelProperty(value = "出生日期")
    private LocalDate birthDate;

    /**
     * 手机号
     */
    @ExcelProperty(value = "手机号")
    private String phone;

    /**
     * 身份证号
     */
    @ExcelProperty(value = "身份证号")
    @Sensitive(strategy = SensitiveStrategy.ID_CARD)
    private String idCard;

    /**
     * 疾病信息
     */
    @ExcelProperty(value = "疾病信息")
    private String diseaseInfo;

    /**
     * 身高(cm)
     */
    @ExcelProperty(value = "身高")
    private BigDecimal height;

    /**
     * 体重(kg)
     */
    @ExcelProperty(value = "体重")
    private BigDecimal weight;

    /**
     * BMI
     */
    @ExcelProperty(value = "BMI")
    private BigDecimal bmi;

    /**
     * 住址
     */
    @ExcelProperty(value = "住址")
    private String address;

    /**
     * 来源(1医生新增 2患者注册 3导入)
     */
    @ExcelProperty(value = "来源")
    private String source;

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


    /**
     * 年龄（派生）
     */
    private Integer age;

    /**
     * 当前项目组别名称（派生，医生视角）
     */
    private String groupName;

    /**
     * 加入项目时间（派生，医生视角）
     */
    private LocalDateTime bindTime;

    /**
     * 已执行随访次数（派生）
     */
    private Long followupCount;
}
