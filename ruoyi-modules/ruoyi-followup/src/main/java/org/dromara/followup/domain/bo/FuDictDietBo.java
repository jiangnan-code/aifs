package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuDictDiet;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 饮食字典业务对象 fu_dict_diet
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuDictDiet.class, reverseConvertGenerate = false)
public class FuDictDietBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 饮食说明
     */
    @NotBlank(message = "饮食说明不能为空", groups = {AddGroup.class, EditGroup.class})
    private String dietDesc;

    /**
     * 餐次
     */
    private String mealType;

    /**
     * 热量
     */
    private String calories;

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
