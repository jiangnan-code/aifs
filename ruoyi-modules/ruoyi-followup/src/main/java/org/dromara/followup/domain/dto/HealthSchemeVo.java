package org.dromara.followup.domain.dto;

import lombok.Data;
import org.dromara.followup.domain.vo.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 某项目组别下的完整健康方案（只读汇总）
 *
 * @author followup
 */
@Data
public class HealthSchemeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 项目组别 */
    private FuProjectGroupVo group;
    /** 随访方案 */
    private List<FollowupPlanItem> followups;
    /** 宣教方案 */
    private List<FuPlanEducationVo> educations;
    /** 用药方案 */
    private List<FuPlanDrugVo> drugs;
    /** 运动方案 */
    private List<FuPlanExerciseVo> exercises;
    /** 饮食方案 */
    private List<FuPlanDietVo> diets;

    /**
     * 随访方案及其收集表单
     */
    @Data
    public static class FollowupPlanItem implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private FuPlanFollowupVo plan;
        private List<FuFormVo> forms;
    }
}
