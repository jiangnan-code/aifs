package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuEducation;

import java.io.Serial;
import java.io.Serializable;

/**
 * 健康宣教业务对象
 */
@Data
@AutoMapper(target = FuEducation.class, reverseConvertGenerate = false)
public class FuEducationBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotBlank(message = "标题不能为空", groups = {AddGroup.class, EditGroup.class})
    private String title;

    private String category;

    private String diagCodes;

    private String summary;

    @NotBlank(message = "正文不能为空", groups = {AddGroup.class, EditGroup.class})
    private String content;

    private String status;
}
