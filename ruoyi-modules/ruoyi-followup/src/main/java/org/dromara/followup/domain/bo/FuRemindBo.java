package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuRemind;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 提醒业务对象 fu_remind
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuRemind.class, reverseConvertGenerate = false)
public class FuRemindBo implements Serializable {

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
     * 接收用户ID
     */
    private Long userId;

    /**
     * 提醒类型(followup/visit/drug/exercise/diet/education/alert)
     */
    private String remindType;

    /**
     * 业务ID
     */
    private Long bizId;

    /**
     * 提醒时间
     */
    private LocalDateTime remindTime;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 发送状态(0待发送 1已发送 2失败)
     */
    private String sendStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
