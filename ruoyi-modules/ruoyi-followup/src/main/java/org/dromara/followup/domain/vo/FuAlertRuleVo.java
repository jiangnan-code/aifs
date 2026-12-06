package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuAlertRule;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 预警规则视图对象 fu_alert_rule
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuAlertRule.class)
public class FuAlertRuleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 项目ID(空为全部)
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 表单ID
     */
    @ExcelProperty(value = "表单ID")
    private Long formId;

    /**
     * 规则名称
     */
    @ExcelProperty(value = "规则名称")
    private String ruleName;

    /**
     * 变量编码
     */
    @ExcelProperty(value = "变量编码")
    private String varCode;

    /**
     * 比较符(gt/ge/lt/le/eq/ne)
     */
    @ExcelProperty(value = "比较符")
    private String operator;

    /**
     * 阈值
     */
    @ExcelProperty(value = "阈值")
    private String threshold;

    /**
     * 级别(1提示 2警告 3危急)
     */
    @ExcelProperty(value = "级别")
    private String level;

    /**
     * 状态(0启用 1停用)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
