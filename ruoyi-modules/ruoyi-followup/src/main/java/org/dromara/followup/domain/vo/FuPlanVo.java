package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuPlan;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访计划视图对象
 */
@Data
@AutoMapper(target = FuPlan.class)
public class FuPlanVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 计划名称 */
    private String planName;

    /** 适用科室，逗号分隔，空表示全院 */
    private String deptNames;

    /** 入组诊断编码前缀，逗号分隔，空表示不限 */
    private String diagCodes;

    /** 出院自动入组（Y/N） */
    private String autoEnroll;

    /** 随访节点 JSON（见 PlanNode） */
    private String nodes;

    /** 状态（0启用 1停用） */
    private String status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

}
