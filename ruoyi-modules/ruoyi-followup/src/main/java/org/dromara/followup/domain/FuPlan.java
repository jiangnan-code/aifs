package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 专病随访计划（时间轴 + 入组规则）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_plan")
public class FuPlan extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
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
    /** 删除标志 */
    @TableLogic
    private String delFlag;
}
