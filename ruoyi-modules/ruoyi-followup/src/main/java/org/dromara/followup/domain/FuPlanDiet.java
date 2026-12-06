package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 饮食方案对象 fu_plan_diet
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_plan_diet")
public class FuPlanDiet extends BaseEntity {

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
     * 饮食字典ID
     */
    private Long dictId;

    /**
     * 饮食说明
     */
    private String dietDesc;

    /**
     * 餐次
     */
    private String mealType;

    /**
     * 提醒时间(HH
     */
    private String remindTime;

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
