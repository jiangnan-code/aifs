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
 * 患者自我管理打卡（疼痛自评 / 用药 / 功能锻炼 / 情绪）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_checkin")
public class FuCheckin extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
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
}
