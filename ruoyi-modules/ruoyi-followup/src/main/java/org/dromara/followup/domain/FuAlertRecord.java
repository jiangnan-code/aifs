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
 * 预警记录对象 fu_alert_record
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_alert_record")
public class FuAlertRecord extends BaseEntity {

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
     * 医生ID
     */
    private Long doctorId;

    /**
     * 规则ID
     */
    private Long ruleId;

    /**
     * 表单记录ID
     */
    private Long recordId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 变量编码
     */
    private String varCode;

    /**
     * 触发值
     */
    private String value;

    /**
     * 级别(1提示 2警告 3危急)
     */
    private String level;

    /**
     * 处理状态(0待处理 1已处理 2忽略)
     */
    private String handleStatus;

    /**
     * 处理人
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理意见
     */
    private String handleNote;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
