package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 随访患者（出院患者 / 专病队列成员）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_patient")
public class FuPatient extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 住院号 / 门诊号 */
    private String patientNo;
    /** 姓名 */
    private String patientName;
    /** 性别（0男 1女 2未知） */
    private String gender;
    /** 出生日期 */
    private LocalDate birthDate;
    /** 联系电话 */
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
    /** 删除标志 */
    @TableLogic
    private String delFlag;
}
