package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanExercise;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 运动方案业务对象 fu_plan_exercise
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanExercise.class, reverseConvertGenerate = false)
public class FuPlanExerciseBo implements Serializable {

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
     * 运动字典ID
     */
    private Long dictId;

    /**
     * 运动项目
     */
    @NotBlank(message = "运动项目不能为空", groups = {AddGroup.class, EditGroup.class})
    private String exerciseName;

    /**
     * 强度
     */
    private String intensity;

    /**
     * 时长
     */
    private String duration;

    /**
     * 频次
     */
    private String frequency;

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
