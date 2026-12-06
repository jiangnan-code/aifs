package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuProject;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 随访项目视图对象 fu_project
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuProject.class)
public class FuProjectVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 项目代码
     */
    @ExcelProperty(value = "项目代码")
    private String projectCode;

    /**
     * 项目名称
     */
    @ExcelProperty(value = "项目名称")
    private String projectName;

    /**
     * 所属单位(合作企业)
     */
    @ExcelProperty(value = "所属单位")
    private Long companyId;

    /**
     * 项目类型
     */
    @ExcelProperty(value = "项目类型")
    private String projectType;

    /**
     * 病种编码
     */
    @ExcelProperty(value = "病种编码")
    private String diseaseCode;

    /**
     * 是否公开(0否 1是)
     */
    @ExcelProperty(value = "是否公开")
    private String isPublic;

    /**
     * 允许单患者随访表调整(0否 1是)
     */
    @ExcelProperty(value = "允许单患者随访表调整")
    private String allowFormAdjust;

    /**
     * 状态(0初始化 1已发布 2已关闭)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 项目介绍
     */
    private String intro;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
