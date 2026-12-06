package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuProject;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 随访项目业务对象 fu_project
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuProject.class, reverseConvertGenerate = false)
public class FuProjectBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 项目代码
     */
    @NotBlank(message = "项目代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String projectCode;

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String projectName;

    /**
     * 所属单位(合作企业)
     */
    @NotNull(message = "所属单位不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long companyId;

    /**
     * 项目类型
     */
    @NotBlank(message = "项目类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String projectType;

    /**
     * 病种编码
     */
    private String diseaseCode;

    /**
     * 是否公开(0否 1是)
     */
    private String isPublic;

    /**
     * 允许单患者随访表调整(0否 1是)
     */
    private String allowFormAdjust;

    /**
     * 状态(0初始化 1已发布 2已关闭)
     */
    private String status;

    /**
     * 项目介绍
     */
    private String intro;

    /**
     * 备注
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
