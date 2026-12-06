package org.dromara.followup.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 批量选择请求：项目/组别下批量添加人员、医生、表单、字典项等
 *
 * @author followup
 */
@Data
public class BatchSelectBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 项目ID
     */
    @NotNull(message = "项目不能为空")
    private Long projectId;

    /**
     * 项目组别ID（方案类批量添加时必填）
     */
    private Long groupId;

    /**
     * 类型（批量添加项目人员时：1企业人员 2医生）
     */
    private String type;

    /**
     * 选中的ID集合
     */
    @NotEmpty(message = "请至少选择一项")
    private List<Long> ids;
}
