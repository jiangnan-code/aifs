package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.followup.domain.FuEducation;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康宣教内容视图
 */
@Data
@AutoMapper(target = FuEducation.class)
public class FuEducationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
    private LocalDateTime createTime;
}
