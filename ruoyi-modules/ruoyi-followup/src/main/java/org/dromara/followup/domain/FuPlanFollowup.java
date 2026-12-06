package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 随访方案对象 fu_plan_followup
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_plan_followup")
public class FuPlanFollowup extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目组别ID
     */
    private Long groupId;

    /**
     * 随访名称
     */
    private String planName;

    /**
     * 随访类型(1单次 2周期)
     */
    private String followupType;

    /**
     * 随访方式(1医生填写 2患者填写)
     */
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
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
