package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlan;

import java.util.HashMap;
import java.util.Map;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访计划业务对象
 */
@Data
@AutoMapper(target = FuPlan.class, reverseConvertGenerate = false)
public class FuPlanBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /** 计划名称 */
    @NotBlank(message = "计划名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String planName;

    /** 适用科室，逗号分隔，空表示全院 */
    private String deptNames;

    /** 入组诊断编码前缀，逗号分隔，空表示不限 */
    private String diagCodes;

    /** 出院自动入组（Y/N） */
    private String autoEnroll;

    /** 随访节点 JSON（见 PlanNode） */
    @NotBlank(message = "随访节点 JSON不能为空", groups = {AddGroup.class, EditGroup.class})
    private String nodes;

    /** 状态（0启用 1停用） */
    private String status;

    /** 备注 */
    private String remark;

    /** 查询扩展参数（日期范围等） */
    private Map<String, Object> params = new HashMap<>();

}
