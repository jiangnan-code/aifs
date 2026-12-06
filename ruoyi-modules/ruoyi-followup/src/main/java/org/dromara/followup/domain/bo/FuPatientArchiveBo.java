package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatientArchive;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 健康档案业务对象 fu_patient_archive
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPatientArchive.class, reverseConvertGenerate = false)
public class FuPatientArchiveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 患者ID
     */
    @NotNull(message = "患者ID不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
