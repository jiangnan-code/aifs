package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuCheckin;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 患者自我管理打卡（疼痛自评 / 用药 / 功能锻炼 / 情绪）视图
 */
@Data
@AutoMapper(target = FuCheckin.class)
public class FuCheckinVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long patientId;
    /** 类型 PAIN 疼痛NRS / MED 用药 / EXERCISE 功能锻炼 / MOOD 情绪 */
    private String checkinType;
    /** 数值（NRS 0-10、情绪 1-5） */
    private BigDecimal score;
    /** 是否完成（用药 / 锻炼） */
    private String done;
    /** 备注 / 用药名 / 锻炼项目 */
    private String note;
    /** 术后小时数（相对手术时间，便于按时间点分析） */
    private Integer hoursAfterSurgery;
    /** 打卡时间 */
    private LocalDateTime checkinTime;
    private LocalDateTime createTime;
}
