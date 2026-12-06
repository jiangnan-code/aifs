package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuCompany;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 合作企业视图对象 fu_company
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuCompany.class)
public class FuCompanyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 企业名称
     */
    @ExcelProperty(value = "企业名称")
    private String name;

    /**
     * 简介
     */
    @ExcelProperty(value = "简介")
    private String intro;

    /**
     * 官方网站
     */
    @ExcelProperty(value = "官方网站")
    private String website;

    /**
     * 联系人姓名
     */
    @ExcelProperty(value = "联系人姓名")
    private String contactName;

    /**
     * 联系电子邮件
     */
    @ExcelProperty(value = "联系电子邮件")
    private String contactEmail;

    /**
     * 联系电话号码
     */
    @ExcelProperty(value = "联系电话号码")
    private String contactPhone;

    /**
     * 状态(0正常 1停用)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
