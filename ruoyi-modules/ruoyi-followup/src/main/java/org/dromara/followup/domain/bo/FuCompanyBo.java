package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuCompany;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 合作企业业务对象 fu_company
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuCompany.class, reverseConvertGenerate = false)
public class FuCompanyBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 企业名称
     */
    @NotBlank(message = "企业名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String name;

    /**
     * 简介
     */
    private String intro;

    /**
     * 官方网站
     */
    private String website;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系电子邮件
     */
    private String contactEmail;

    /**
     * 联系电话号码
     */
    private String contactPhone;

    /**
     * 状态(0正常 1停用)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
