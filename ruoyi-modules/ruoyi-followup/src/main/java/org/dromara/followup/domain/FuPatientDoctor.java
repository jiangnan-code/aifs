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
 * 患者医生绑定对象 fu_patient_doctor
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_patient_doctor")
public class FuPatientDoctor extends BaseEntity {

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
     * 医生用户ID
     */
    private Long doctorId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 组别ID(空为待分配)
     */
    private Long groupId;

    /**
     * 绑定状态(0已绑定 1已解绑)
     */
    private String bindStatus;

    /**
     * 绑定时间
     */
    private LocalDateTime bindTime;

    /**
     * 来源(1医生新增 2扫码)
     */
    private String source;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
