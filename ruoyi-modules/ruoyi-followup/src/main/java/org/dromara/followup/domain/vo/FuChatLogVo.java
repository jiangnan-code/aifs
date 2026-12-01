package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuChatLog;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 患者智能问答记录视图
 */
@Data
@AutoMapper(target = FuChatLog.class)
public class FuChatLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long patientId;
    /** 问题 */
    private String question;
    /** 回答 */
    private String answer;
    /** 引用知识条目ID，逗号分隔 */
    private String sourceIds;
    /** 命中的 PMT 维度 */
    private String pmtDimensions;
    /** 推荐的延伸问题 JSON */
    private String followups;
    /** 生成方式 LLM / RETRIEVAL / SAFETY */
    private String mode;
    /** 患者评价（1 有用 / 0 无用） */
    private String helpful;
    /** 术后小时数 */
    private Integer hoursAfterSurgery;
    private LocalDateTime createTime;
}
