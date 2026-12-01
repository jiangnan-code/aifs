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
}
