package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 专家下沉 / 会诊记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_consult")
public class FuConsult extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    private Long patientId;
    private String patientName;
    private Long referralId;
    /** 类型 ONSITE 下沉会诊 / ONLINE 线上会诊 / CASE 病例研讨 / TEACH 带教 */
    private String consultType;
    private String expertName;
    private String expertOrg;
    private String orgName;
    private LocalDateTime consultTime;
    /** 会诊意见 */
    private String opinion;
    /** 时长（小时） */
    private BigDecimal hours;
}
