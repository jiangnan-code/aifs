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
 * 患者智能问答记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_chat_log")
public class FuChatLog extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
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
}
