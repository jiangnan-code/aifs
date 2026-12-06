package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuAlertRecord;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 预警记录业务对象 fu_alert_record
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuAlertRecord.class, reverseConvertGenerate = false)
public class FuAlertRecordBo implements Serializable {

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
     * 医生ID
     */
    private Long doctorId;

    /**
     * 规则ID
     */
    private Long ruleId;

    /**
     * 表单记录ID
     */
    private Long recordId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 变量编码
     */
    private String varCode;

    /**
     * 触发值
     */
    private String value;

    /**
     * 级别(1提示 2警告 3危急)
     */
    private String level;

    /**
     * 处理状态(0待处理 1已处理 2忽略)
     */
    private String handleStatus;

    /**
     * 处理人
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理意见
     */
    private String handleNote;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
