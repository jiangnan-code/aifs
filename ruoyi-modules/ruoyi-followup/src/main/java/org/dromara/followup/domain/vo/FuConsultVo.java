package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuConsult;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 专家下沉 / 会诊记录视图
 */
@Data
@AutoMapper(target = FuConsult.class)
public class FuConsultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
    private LocalDateTime createTime;
}
