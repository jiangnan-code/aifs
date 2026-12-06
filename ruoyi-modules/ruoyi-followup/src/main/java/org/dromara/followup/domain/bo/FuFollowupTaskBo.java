package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuFollowupTask;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 随访任务业务对象 fu_followup_task
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuFollowupTask.class, reverseConvertGenerate = false)
public class FuFollowupTaskBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 患者健康方案ID
     */
    private Long patientPlanId;

    /**
     * 随访方案ID
     */
    private Long planFollowupId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 负责医生ID
     */
    private Long doctorId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 组别ID
     */
    private Long groupId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 填写方式(1医生 2患者)
     */
    private String fillMode;

    /**
     * 第几次
     */
    private Integer seqNo;

    /**
     * 计划执行时间
     */
    private LocalDateTime planTime;

    /**
     * 实际执行时间
     */
    private LocalDateTime actualTime;

    /**
     * 状态(0待执行 1已执行 2已取消)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
