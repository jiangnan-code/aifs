package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuCompanyUser;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 企业单位人员业务对象 fu_company_user
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuCompanyUser.class, reverseConvertGenerate = false)
public class FuCompanyUserBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 企业ID
     */
    @NotNull(message = "企业ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long companyId;

    /**
     * 系统用户ID
     */
    private Long userId;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空", groups = {AddGroup.class, EditGroup.class})
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 职务
     */
    private String post;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
