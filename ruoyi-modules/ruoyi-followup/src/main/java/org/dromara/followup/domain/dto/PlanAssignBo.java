package org.dromara.followup.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 分配/切换健康方案请求
 *
 * @author followup
 */
@Data
public class PlanAssignBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 患者ID（分配时必填）
     */
    private Long patientId;

    /**
     * 项目组别ID（为空且 auto=true 时按组别自动分配规则选择）
     */
    private Long groupId;

    /**
     * 项目ID（自动分配时必填）
     */
    private Long projectId;

    /**
     * 负责医生用户ID（为空取当前登录医生）
     */
    private Long doctorId;

    /**
     * 方案开始日期（默认今天）
     */
    private LocalDate startDate;

    /**
     * 是否按规则自动选择组别
     */
    private Boolean auto;

    /**
     * 切换/取消原因
     */
    private String reason;
}
