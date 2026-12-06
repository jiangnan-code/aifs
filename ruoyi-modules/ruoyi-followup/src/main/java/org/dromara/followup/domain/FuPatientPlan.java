package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;

/**
 * 患者健康方案对象 fu_patient_plan
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_patient_plan")
public class FuPatientPlan extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目组别ID
     */
    private Long groupId;

    /**
     * 负责医生ID
     */
    private Long doctorId;

    /**
     * 状态(0进行中 1已切换 2已取消)
     */
    private String status;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 终止日期
     */
    private LocalDate endDate;

    /**
     * 上一个方案ID
     */
    private Long prevPlanId;

    /**
     * 取消/切换原因
     */
    private String cancelReason;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
