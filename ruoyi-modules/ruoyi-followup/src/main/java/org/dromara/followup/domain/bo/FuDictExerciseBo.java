package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuDictExercise;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 运动字典业务对象 fu_dict_exercise
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuDictExercise.class, reverseConvertGenerate = false)
public class FuDictExerciseBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 运动项目
     */
    @NotBlank(message = "运动项目不能为空", groups = {AddGroup.class, EditGroup.class})
    private String exerciseName;

    /**
     * 强度
     */
    private String intensity;

    /**
     * 时长
     */
    private String duration;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 状态(0正常 1停用)
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
