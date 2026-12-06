package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuProjectGroup;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 项目组别视图对象 fu_project_group
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuProjectGroup.class)
public class FuProjectGroupVo implements Serializable {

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
     * 组别名称
     */
    @ExcelProperty(value = "组别名称")
    private String groupName;

    /**
     * 适用病程/严重度
     */
    @ExcelProperty(value = "适用病程/严重度")
    private String diseaseStage;

    /**
     * 自动分组规则(SpEL)
     */
    @ExcelProperty(value = "自动分组规则")
    private String autoAssignRule;

    /**
     * 显示顺序
     */
    @ExcelProperty(value = "显示顺序")
    private Integer orderNum;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
