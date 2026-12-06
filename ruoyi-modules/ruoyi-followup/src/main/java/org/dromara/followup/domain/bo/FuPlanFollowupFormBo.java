package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanFollowupForm;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 随访方案表单业务对象 fu_plan_followup_form
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanFollowupForm.class, reverseConvertGenerate = false)
public class FuPlanFollowupFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 随访方案ID
     */
    private Long planId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 排序
     */
    private Integer orderNum;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
