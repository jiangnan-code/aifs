package org.dromara.followup.domain.dto;

import lombok.Data;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;
import org.dromara.followup.domain.vo.FuFormVariableVo;
import org.dromara.followup.domain.vo.FuFormVo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 随访任务填写详情：任务 + 各表单的变量定义与已填数据
 *
 * @author followup
 */
@Data
public class TaskFormDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 任务 */
    private FuFollowupTaskVo task;
    /** 表单列表 */
    private List<FormItem> forms;

    /**
     * 单张表单
     */
    @Data
    public static class FormItem implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        /** 表单 */
        private FuFormVo form;
        /** 变量定义 */
        private List<FuFormVariableVo> variables;
        /** 填写记录ID */
        private Long recordId;
        /** 任务表单状态（0未填 1暂存 2已提交） */
        private String status;
        /** 已填写数据 */
        private Map<String, Object> data;
        /** 填写人类型（1医生 2患者） */
        private String fillBy;
        /** 提交时间 */
        private LocalDateTime submitTime;
    }
}
