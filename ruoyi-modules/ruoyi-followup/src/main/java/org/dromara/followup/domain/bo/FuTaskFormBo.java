package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuTaskForm;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 任务表单业务对象 fu_task_form
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuTaskForm.class, reverseConvertGenerate = false)
public class FuTaskFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 填写记录ID
     */
    private Long recordId;

    /**
     * 状态(0未填 1暂存 2已提交)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
