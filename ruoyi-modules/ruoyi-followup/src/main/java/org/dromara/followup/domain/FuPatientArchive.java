package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 健康档案对象 fu_patient_archive
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_patient_archive")
public class FuPatientArchive extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 疾病诊断
     */
    private String diagnosis;

    /**
     * 病程
     */
    private String diseaseCourse;

    /**
     * 并发症
     */
    private String complication;

    /**
     * 过敏史
     */
    private String allergy;

    /**
     * 既往史
     */
    private String medicalHistory;

    /**
     * 家族史
     */
    private String familyHistory;

    /**
     * 吸烟(0否 1是)
     */
    private String smoking;

    /**
     * 饮酒(0否 1是)
     */
    private String drinking;

    /**
     * 扩展数据(JSON)
     */
    private String extData;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
