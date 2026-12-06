package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuPlanEducation;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 宣教方案业务对象 fu_plan_education
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuPlanEducation.class, reverseConvertGenerate = false)
public class FuPlanEducationBo implements Serializable {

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
     * 项目组别ID
     */
    @NotNull(message = "项目组别ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long groupId;

    /**
     * 文章ID
     */
    @NotNull(message = "文章ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long articleId;

    /**
     * 宣教标题
     */
    private String title;

    /**
     * 标签
     */
    private String tags;

    /**
     * 推送时间(方案开始后天数)
     */
    private Integer pushOffsetDays;

    /**
     * 生效状态(0生效 1失效)
     */
    private String status;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
