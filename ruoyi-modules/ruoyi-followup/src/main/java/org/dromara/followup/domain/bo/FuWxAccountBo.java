package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuWxAccount;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 微信账号业务对象 fu_wx_account
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuWxAccount.class, reverseConvertGenerate = false)
public class FuWxAccountBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 小程序appid
     */
    private String appid;

    /**
     * openid
     */
    private String openid;

    /**
     * unionid
     */
    private String unionid;

    /**
     * 系统用户ID
     */
    private Long userId;

    /**
     * 账号类型(doctor/patient)
     */
    private String accountType;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
