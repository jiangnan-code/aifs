package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuArticle;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 文章视图对象 fu_article
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuArticle.class)
public class FuArticleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 标题
     */
    @ExcelProperty(value = "标题")
    private String title;

    /**
     * 封面
     */
    @ExcelProperty(value = "封面")
    private String cover;

    /**
     * 标签
     */
    @ExcelProperty(value = "标签")
    private String tags;

    /**
     * 病种标签
     */
    @ExcelProperty(value = "病种标签")
    private String diseaseTags;

    /**
     * 文章类型(0平台 1医生)
     */
    @ExcelProperty(value = "文章类型")
    private String articleType;

    /**
     * 状态(0草稿 1待审核 2正式 3驳回)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 作者
     */
    @ExcelProperty(value = "作者")
    private Long authorId;

    /**
     * 审核人
     */
    @ExcelProperty(value = "审核人")
    private Long auditBy;

    /**
     * 审核时间
     */
    @ExcelProperty(value = "审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    private String auditRemark;

    /**
     * 发布时间
     */
    @ExcelProperty(value = "发布时间")
    private LocalDateTime publishTime;

    /**
     * 内容
     */
    private String content;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
