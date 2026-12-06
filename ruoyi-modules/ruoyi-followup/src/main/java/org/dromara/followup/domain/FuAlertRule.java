package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 预警规则对象 fu_alert_rule
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_alert_rule")
public class FuAlertRule extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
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
    private String ruleName;

    /**
     * 变量编码
     */
    private String varCode;

    /**
     * 比较符(gt/ge/lt/le/eq/ne)
     */
    private String operator;

    /**
     * 阈值
     */
    private String threshold;

    /**
     * 级别(1提示 2警告 3危急)
     */
    private String level;

    /**
     * 状态(0启用 1停用)
     */
    private String status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
