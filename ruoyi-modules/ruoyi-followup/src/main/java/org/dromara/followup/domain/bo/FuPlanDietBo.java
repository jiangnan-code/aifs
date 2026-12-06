package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanDiet;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 饮食方案业务对象 fu_plan_diet
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanDiet.class, reverseConvertGenerate = false)
public class FuPlanDietBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long projectId;

    /**
     * 项目组别ID
     */
    @NotNull(message = "项目组别ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long groupId;

    /**
     * 饮食字典ID
     */
    private Long dictId;

    /**
     * 饮食说明
     */
    @NotBlank(message = "饮食说明不能为空", groups = {AddGroup.class, EditGroup.class})
    private String dietDesc;

    /**
     * 餐次
     */
    private String mealType;

    /**
     * 提醒时间(HH
     */
    private String remindTime;

    /**
     * 生效状态(0生效 1失效)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
