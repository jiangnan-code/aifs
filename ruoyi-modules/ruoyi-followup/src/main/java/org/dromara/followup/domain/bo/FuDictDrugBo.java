package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuDictDrug;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;


/**
 * 用药字典业务对象 fu_dict_drug
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuDictDrug.class, reverseConvertGenerate = false)
public class FuDictDrugBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 药物名称
     */
    @NotBlank(message = "药物名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String drugName;

    /**
     * 规格
     */
    private String spec;

    /**
     * 剂量
     */
    private String dosage;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 用法
     */
    private String usageMethod;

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
