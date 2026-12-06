package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuCompanyUser;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 企业单位人员视图对象 fu_company_user
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuCompanyUser.class)
public class FuCompanyUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 企业ID
     */
    @ExcelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 系统用户ID
     */
    @ExcelProperty(value = "系统用户ID")
    private Long userId;

    /**
     * 姓名
     */
    @ExcelProperty(value = "姓名")
    private String name;

    /**
     * 手机号
     */
    @ExcelProperty(value = "手机号")
    private String phone;

    /**
     * 职务
     */
    @ExcelProperty(value = "职务")
    private String post;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
