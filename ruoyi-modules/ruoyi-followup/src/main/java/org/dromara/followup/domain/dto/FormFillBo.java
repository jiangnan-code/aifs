package org.dromara.followup.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 表单填写请求
 *
 * @author followup
 */
@Data
public class FormFillBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 随访任务ID */
    @NotNull(message = "任务不能为空")
    private Long taskId;

    /** 表单ID */
    @NotNull(message = "表单不能为空")
    private Long formId;

    /** 填写数据 varCode -> 值（多选为数组） */
    private Map<String, Object> data = new HashMap<>();

    /** 是否提交（false 为暂存） */
    private Boolean submit;
}
