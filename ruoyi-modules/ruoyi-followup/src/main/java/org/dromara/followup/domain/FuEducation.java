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
 * 健康宣教内容
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_education")
public class FuEducation extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 标题 */
    private String title;
    /** 分类（疾病知识 / 用药指导 / 康复锻炼 / 饮食营养 / 复诊须知） */
    private String category;
    /** 适用诊断前缀 */
    private String diagCodes;
    /** 摘要（短信 / 卡片） */
    private String summary;
    /** 正文（富文本） */
    private String content;
    /** 状态（0启用 1停用） */
    private String status;

    /** PMT 维度（SEVERITY 严重性 / VULNERABILITY 易感性 / RESPONSE_EFFICACY 反应效能 / SELF_EFFICACY 自我效能 / RESPONSE_COST 反应成本） */
    private String pmtDimension;
    /** 适用手术类型，逗号分隔，空=通用 */
    private String surgeryTypes;
    /** 围术期阶段（PRE 术前 / POST 术后 / ALL） */
    private String phase;
    /** 推送窗口：术后第几天起（术前用负数） */
    private Integer dayFrom;
    /** 推送窗口：术后第几天止 */
    private Integer dayTo;
    /** 内容形式（ARTICLE 图文 / VIDEO 短视频 / STORY 案例故事 / QA 问答） */
    private String contentType;
    /** 视频地址 */
    private String mediaUrl;
}
