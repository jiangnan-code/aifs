package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatientDoctor;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 患者医生绑定业务对象 fu_patient_doctor
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPatientDoctor.class, reverseConvertGenerate = false)
public class FuPatientDoctorBo implements Serializable {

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
     * 医生用户ID
     */
    @NotNull(message = "医生用户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long doctorId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 组别ID(空为待分配)
     */
    private Long groupId;

    /**
     * 绑定状态(0已绑定 1已解绑)
     */
    private String bindStatus;

    /**
     * 绑定时间
     */
    private LocalDateTime bindTime;

    /**
     * 来源(1医生新增 2扫码)
     */
    private String source;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
