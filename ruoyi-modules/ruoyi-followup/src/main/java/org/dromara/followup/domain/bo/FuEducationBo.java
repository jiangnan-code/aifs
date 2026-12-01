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

    /** PMT 维度（SEVERITY 严重性 / VULNERABILITY 易感性 / RESPONSE_EFFICACY 反应效能 / SELF_EFFICACY 自我效能 / RESPONSE_COST 反应成本） */
    private String pmtDimension;
    /** 适用手术类型，逗号分隔，空=通用 */
    private String surgeryTypes;
    /** 围术期阶段（PRE 术前 / POST 术后 / ALL） */
    private String phase;
    /** 推送窗口：术后第几天起（术前用负数） */
    private Integer dayFrom;
    /** 推送窗口：术后第几天止 */
    private Integer dayTo;
    /** 内容形式（ARTICLE 图文 / VIDEO 短视频 / STORY 案例故事 / QA 问答） */
    private String contentType;
    /** 视频地址 */
    private String mediaUrl;
}
