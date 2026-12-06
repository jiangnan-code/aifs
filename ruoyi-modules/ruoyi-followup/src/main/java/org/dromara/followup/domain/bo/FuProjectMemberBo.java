package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuProjectMember;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 项目人员业务对象 fu_project_member
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuProjectMember.class, reverseConvertGenerate = false)
public class FuProjectMemberBo implements Serializable {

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
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    /**
     * 姓名
     */
    private String memberName;

    /**
     * 人员类型(1企业人员 2医生)
     */
    @NotBlank(message = "人员类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String memberType;

    /**
     * 项目角色
     */
    private String projectRole;

    /**
     * 参与状态(0参与 1退出)
     */
    private String joinStatus;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
