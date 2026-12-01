package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatient;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访患者业务对象
 */
@Data
@AutoMapper(target = FuPatient.class, reverseConvertGenerate = false)
public class FuPatientBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /** 住院号 / 门诊号 */
    private String patientNo;

    /** 姓名 */
    @NotBlank(message = "姓名不能为空", groups = {AddGroup.class, EditGroup.class})
    private String patientName;

    /** 性别（0男 1女 2未知） */
    private String gender;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 联系电话 */
    @NotBlank(message = "联系电话不能为空", groups = {AddGroup.class, EditGroup.class})
    private String phone;

    /** 紧急联系人电话（家属） */
    private String contactPhone;

    /** 出院科室 */
    private String deptName;

    /** 机构（医共体成员院 / 院区） */
    private String orgName;

    /** 主诊断 ICD-10 编码 */
    private String diagCode;

    /** 主诊断名称 */
    private String diagName;

    /** 主要手术 / 操作 */
    private String operationName;

    /** 手术类型（如 骨科 / 普外 / 胸外 / 妇科），用于个性化推送 */
    private String surgeryType;
    /** 手术开始时间（术后小时级时间点的锚点） */
    private LocalDateTime surgeryTime;
    /** 研究分组（INTERVENTION 干预组 / CONTROL 对照组） */
    private String studyGroup;
    /** 患者端智能体访问令牌 */
    private String appToken;

    /** 入院日期 */
    private LocalDate admissionDate;

    /** 出院日期（随访时间轴锚点） */
    @NotNull(message = "出院日期不能为空", groups = {AddGroup.class, EditGroup.class})
    private LocalDate dischargeDate;

    /** 主管医生 */
    private String doctorName;

    /** 患者来源（HIS 同步 / 手工 / 导入 / 开放接口） */
    private String source;

    /** 是否签署科研知情同意（0否 1是） */
    private String researchConsent;

    /** 知情同意书扫描件（OSS ID，逗号分隔） */
    private String consentFile;

    /** 拒绝随访（0否 1是），拒访患者不再外呼 */
    private String optOut;

    /** 科研队列标签，逗号分隔 */
    private String cohortTags;

    /** 随访状态（0随访中 1已结案 2失访 3死亡） */
    private String status;

    /** 最近一次随访风险等级（NONE/LOW/MEDIUM/HIGH） */
    private String riskLevel;

    /** 备注 */
    private String remark;

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
