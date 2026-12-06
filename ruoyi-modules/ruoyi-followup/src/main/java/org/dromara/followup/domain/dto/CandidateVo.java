package org.dromara.followup.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 批量选择候选项（selected=true 表示已选择过，前端禁选）
 *
 * @author followup
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 候选ID */
    private Long id;
    /** 显示名称 */
    private String name;
    /** 附加说明（手机号、单位、标签等） */
    private String extra;
    /** 是否已选择过 */
    private Boolean selected;
}
