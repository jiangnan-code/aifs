package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatientRelative;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 就诊人业务对象 fu_patient_relative
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPatientRelative.class, reverseConvertGenerate = false)
public class FuPatientRelativeBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 账号用户ID
     */
    private Long userId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 关系(self/parent/child/spouse/other)
     */
    private String relation;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
