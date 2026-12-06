package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuProjectGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 项目组别业务对象 fu_project_group
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuProjectGroup.class, reverseConvertGenerate = false)
public class FuProjectGroupBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long projectId;

    /**
     * 组别名称
     */
    @NotBlank(message = "组别名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String groupName;

    /**
     * 适用病程/严重度
     */
    private String diseaseStage;

    /**
     * 自动分组规则(SpEL)
     */
    private String autoAssignRule;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 备注
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
