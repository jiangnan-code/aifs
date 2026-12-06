package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuAlertRule;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 预警规则业务对象 fu_alert_rule
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuAlertRule.class, reverseConvertGenerate = false)
public class FuAlertRuleBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 项目ID(空为全部)
     */
    private Long projectId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String ruleName;

    /**
     * 变量编码
     */
    @NotBlank(message = "变量编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String varCode;

    /**
     * 比较符(gt/ge/lt/le/eq/ne)
     */
    @NotBlank(message = "比较符不能为空", groups = {AddGroup.class, EditGroup.class})
    private String operator;

    /**
     * 阈值
     */
    @NotBlank(message = "阈值不能为空", groups = {AddGroup.class, EditGroup.class})
    private String threshold;

    /**
     * 级别(1提示 2警告 3危急)
     */
    @NotBlank(message = "级别不能为空", groups = {AddGroup.class, EditGroup.class})
    private String level;

    /**
     * 状态(0启用 1停用)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
