package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPatientPlan;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;

/**
 * 患者健康方案业务对象 fu_patient_plan
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPatientPlan.class, reverseConvertGenerate = false)
public class FuPatientPlanBo implements Serializable {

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
    private Long patientId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目组别ID
     */
    private Long groupId;

    /**
     * 负责医生ID
     */
    private Long doctorId;

    /**
     * 状态(0进行中 1已切换 2已取消)
     */
    private String status;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 终止日期
     */
    private LocalDate endDate;

    /**
     * 上一个方案ID
     */
    private Long prevPlanId;

    /**
     * 取消/切换原因
     */
    private String cancelReason;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
