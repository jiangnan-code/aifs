package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuWxAccount;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 微信账号视图对象 fu_wx_account
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuWxAccount.class)
public class FuWxAccountVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 小程序appid
     */
    @ExcelProperty(value = "小程序appid")
    private String appid;

    /**
     * openid
     */
    @ExcelProperty(value = "openid")
    private String openid;

    /**
     * unionid
     */
    @ExcelProperty(value = "unionid")
    private String unionid;

    /**
     * 系统用户ID
     */
    @ExcelProperty(value = "系统用户ID")
    private Long userId;

    /**
     * 账号类型(doctor/patient)
     */
    @ExcelProperty(value = "账号类型")
    private String accountType;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
