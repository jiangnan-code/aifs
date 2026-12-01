package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuTask;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访任务业务对象
 */
@Data
@AutoMapper(target = FuTask.class, reverseConvertGenerate = false)
public class FuTaskBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /** 患者ID */
    @NotNull(message = "患者ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long patientId;

    /** 患者姓名（冗余，便于列表） */
    private String patientName;

    /** 科室（冗余） */
    private String deptName;

    /** 机构（医共体成员院 / 院区） */
    private String orgName;

    /** 诊断（冗余） */
    private String diagName;

    /** 计划ID */
    private Long planId;

    /** 表单ID */
    @NotNull(message = "表单ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long formId;

    /** 节点名称，如 出院后7天 */
    private String nodeName;

    /** 科研时间点编码，如 D7 / M1 / M3 */
    private String timepoint;

    /** 首选通道（AI_CALL / SMS_FORM / MANUAL） */
    private String channel;

    /** 计划执行时间 */
    @NotNull(message = "计划执行时间不能为空", groups = {AddGroup.class, EditGroup.class})
    private LocalDateTime planTime;

    /** 时间窗截止（超过视为该时间点失访） */
    private LocalDateTime deadline;

    /** 状态（PENDING / CALLING / COMPLETED / NO_ANSWER / SMS_SENT / ESCALATED / CANCELLED / LOST） */
    private String status;

    /** 已尝试次数 */
    private Integer attempts;

    /** 下次重试时间 */
    private LocalDateTime nextRetryTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 风险等级 */
    private String riskLevel;

    /** 关联随访记录ID */
    private Long recordId;

    /** 患者自填链接令牌 */
    private String accessToken;

    /** 备注 */
    private String remark;

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
