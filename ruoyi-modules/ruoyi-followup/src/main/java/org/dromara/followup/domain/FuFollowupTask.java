package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 随访任务对象 fu_followup_task
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_followup_task")
public class FuFollowupTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 患者健康方案ID
     */
    private Long patientPlanId;

    /**
     * 随访方案ID
     */
    private Long planFollowupId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 负责医生ID
     */
    private Long doctorId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 组别ID
     */
    private Long groupId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 填写方式(1医生 2患者)
     */
    private String fillMode;

    /**
     * 第几次
     */
    private Integer seqNo;

    /**
     * 计划执行时间
     */
    private LocalDateTime planTime;

    /**
     * 实际执行时间
     */
    private LocalDateTime actualTime;

    /**
     * 状态(0待执行 1已执行 2已取消)
     */
    private String status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
