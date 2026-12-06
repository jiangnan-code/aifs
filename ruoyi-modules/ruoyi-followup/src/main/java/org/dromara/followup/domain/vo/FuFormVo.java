package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuForm;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * CRF表单视图对象 fu_form
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuForm.class)
public class FuFormVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 表单名称
     */
    @ExcelProperty(value = "表单名称")
    private String formName;

    /**
     * 表单编码
     */
    @ExcelProperty(value = "表单编码")
    private String formCode;

    /**
     * 标签
     */
    @ExcelProperty(value = "标签")
    private String tags;

    /**
     * 发布状态(0草稿 1已发布)
     */
    @ExcelProperty(value = "发布状态")
    private String status;

    /**
     * 版本号
     */
    @ExcelProperty(value = "版本号")
    private Integer version;

    /**
     * 所属项目(空为平台表单库)
     */
    @ExcelProperty(value = "所属项目")
    private Long projectId;

    /**
     * 来源表单ID
     */
    @ExcelProperty(value = "来源表单ID")
    private Long sourceFormId;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 界面设置(JSON)
     */
    private String uiConfig;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
