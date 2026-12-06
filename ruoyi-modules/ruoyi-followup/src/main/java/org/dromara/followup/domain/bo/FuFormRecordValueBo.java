package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuFormRecordValue;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 表单变量值业务对象 fu_form_record_value
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuFormRecordValue.class, reverseConvertGenerate = false)
public class FuFormRecordValueBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 记录ID
     */
    private Long recordId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 变量编码
     */
    private String varCode;

    /**
     * 数值
     */
    private BigDecimal valueNum;

    /**
     * 文本值
     */
    private String valueText;

    /**
     * 日期值
     */
    private LocalDateTime valueDate;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
