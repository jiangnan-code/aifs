package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuAlert;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 异常工单业务对象
 */
@Data
@AutoMapper(target = FuAlert.class, reverseConvertGenerate = false)
public class FuAlertBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /** 患者ID */
    private Long patientId;

    /** 患者姓名 */
    private String patientName;

    /** 科室 */
    private String deptName;

    /** 机构（医共体成员院 / 院区） */
    private String orgName;

    /** 任务ID */
    private Long taskId;

    /** 记录ID */
    private Long recordId;

    /** 级别（HIGH / MEDIUM / LOW） */
    private String alertLevel;

    /** 类型（SYMPTOM 症状 / SAFETY 安全 / CONSULT 咨询 / EMOTION 情绪 / NO_CONTACT 失联 / COMPLAINT 投诉） */
    private String alertType;

    /** 题目编码 */
    private String itemCode;

    /** 异常描述 */
    private String content;

    /** 证据（患者原话） */
    private String evidence;

    /** 建议处置 */
    private String suggestion;

    /** 状态（OPEN / PROCESSING / CLOSED） */
    private String status;

    /** 处置截止时间（按级别 SLA） */
    private LocalDateTime dueTime;

    /** 处置人 */
    private String handlerName;

    /** 处置时间 */
    private LocalDateTime handleTime;

    /** 处置结果 */
    private String handleResult;

    /** 合并的预警条数 */
    private Integer mergedCount;

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
