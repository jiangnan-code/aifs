package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 运动方案对象 fu_plan_exercise
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_plan_exercise")
public class FuPlanExercise extends BaseEntity {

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
     * 运动字典ID
     */
    private Long dictId;

    /**
     * 运动项目
     */
    private String exerciseName;

    /**
     * 强度
     */
    private String intensity;

    /**
     * 时长
     */
    private String duration;

    /**
     * 频次
     */
    private String frequency;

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
