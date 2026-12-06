package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuFormRecord;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

/**
 * 表单填写记录业务对象 fu_form_record
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuFormRecord.class, reverseConvertGenerate = false)
public class FuFormRecordBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 表单版本
     */
    private Integer formVersion;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 随访任务ID
     */
    private Long taskId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 填写人类型(1医生 2患者)
     */
    private String fillBy;

    /**
     * 填写人用户ID
     */
    private Long fillerId;

    /**
     * 状态(0暂存 1已提交)
     */
    private String status;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 表单数据(JSON)
     */
    private String data;

    /**
     * 是否有效(0否 1是)
     */
    private String valid;

    /**
     * 来源(0随访 1导入)
     */
    private String source;

    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
