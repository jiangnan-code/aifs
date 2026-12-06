package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务日历项：标题为"患者姓名-随访任务"，日历时间点按显示状态取计划或实际执行时间
 *
 * @author followup
 */
@Data
public class CalendarItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;
    /** 患者ID */
    private Long patientId;
    /** 标题：患者姓名-随访任务 */
    private String title;
    /** 日历时间点 */
    private LocalDateTime time;
    /** 计划执行时间 */
    private LocalDateTime planTime;
    /** 实际执行时间 */
    private LocalDateTime actualTime;
    /** 显示状态：done已完成 todo未完成 overdue已延期 */
    private String displayStatus;
    /** 填写方式（1医生 2患者） */
    private String fillMode;
}
