package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuEducationRecord;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 宣教推送记录视图
 */
@Data
@AutoMapper(target = FuEducationRecord.class)
public class FuEducationRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 宣教ID */
    private Long educationId;
    /** 宣教标题（冗余） */
    private String title;
    /** 患者ID */
    private Long patientId;
    /** 患者姓名 */
    private String patientName;
    /** 关联任务 */
    private Long taskId;
    /** 触发来源（OPTION 答案触发 / PLAN 计划节点 / MANUAL 手工） */
    private String source;
    /** 触发说明，如 题目=用药依从性 答案=已停药 */
    private String reason;
    /** 阅读令牌 */
    private String accessToken;
    /** 发送时间 */
    private LocalDateTime sendTime;
    /** 首次阅读时间 */
    private LocalDateTime readTime;
    /** 阅读次数 */
    private Integer readCount;
    private LocalDateTime createTime;
}
