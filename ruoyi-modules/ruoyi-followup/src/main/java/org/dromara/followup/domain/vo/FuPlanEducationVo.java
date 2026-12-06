package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuPlanEducation;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 宣教方案视图对象 fu_plan_education
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuPlanEducation.class)
public class FuPlanEducationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 项目组别ID
     */
    @ExcelProperty(value = "项目组别ID")
    private Long groupId;

    /**
     * 文章ID
     */
    @ExcelProperty(value = "文章ID")
    private Long articleId;

    /**
     * 宣教标题
     */
    @ExcelProperty(value = "宣教标题")
    private String title;

    /**
     * 标签
     */
    @ExcelProperty(value = "标签")
    private String tags;

    /**
     * 推送时间(方案开始后天数)
     */
    @ExcelProperty(value = "推送时间")
    private Integer pushOffsetDays;

    /**
     * 生效状态(0生效 1失效)
     */
    @ExcelProperty(value = "生效状态")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
