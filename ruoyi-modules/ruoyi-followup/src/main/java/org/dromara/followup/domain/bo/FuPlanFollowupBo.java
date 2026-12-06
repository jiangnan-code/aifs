package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanFollowup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 随访方案业务对象 fu_plan_followup
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanFollowup.class, reverseConvertGenerate = false)
public class FuPlanFollowupBo implements Serializable {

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
     * 随访名称
     */
    @NotBlank(message = "随访名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String planName;

    /**
     * 随访类型(1单次 2周期)
     */
    @NotBlank(message = "随访类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String followupType;

    /**
     * 随访方式(1医生填写 2患者填写)
     */
    @NotBlank(message = "随访方式不能为空", groups = {AddGroup.class, EditGroup.class})
    private String followupMode;

    /**
     * 首次随访距方案开始天数
     */
    private Integer startOffsetDays;

    /**
     * 周期间隔天数
     */
    private Integer periodDays;

    /**
     * 随访次数(0不限)
     */
    private Integer times;

    /**
     * 前置条件(SpEL)
     */
    private String preCondition;

    /**
     * 生效条件(SpEL)
     */
    private String effectCondition;

    /**
     * 提前提醒天数
     */
    private Integer remindBeforeDays;

    /**
     * 生效状态(0生效 1失效)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
