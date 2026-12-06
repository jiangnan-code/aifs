package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanDrug;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 用药方案业务对象 fu_plan_drug
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanDrug.class, reverseConvertGenerate = false)
public class FuPlanDrugBo implements Serializable {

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
     * 用药字典ID
     */
    private Long dictId;

    /**
     * 药物名称
     */
    @NotBlank(message = "药物名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String drugName;

    /**
     * 剂量
     */
    private String dosage;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 用法
     */
    private String usageMethod;

    /**
     * 提醒时间(HH
     */
    private String remindTime;

    /**
     * 持续天数
     */
    private Integer durationDays;

    /**
     * 生效状态(0生效 1失效)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
