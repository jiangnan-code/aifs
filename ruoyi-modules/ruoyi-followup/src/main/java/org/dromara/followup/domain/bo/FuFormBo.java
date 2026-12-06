package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuForm;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * CRF表单业务对象 fu_form
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuForm.class, reverseConvertGenerate = false)
public class FuFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 表单名称
     */
    @NotBlank(message = "表单名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String formName;

    /**
     * 表单编码
     */
    private String formCode;

    /**
     * 标签
     */
    private String tags;

    /**
     * 发布状态(0草稿 1已发布)
     */
    private String status;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 所属项目(空为平台表单库)
     */
    private Long projectId;

    /**
     * 来源表单ID
     */
    private Long sourceFormId;

    /**
     * 界面设置(JSON)
     */
    private String uiConfig;

    /**
     * 备注
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
