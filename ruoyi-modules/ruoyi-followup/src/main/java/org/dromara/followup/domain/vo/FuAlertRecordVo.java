package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuAlertRecord;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 预警记录视图对象 fu_alert_record
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuAlertRecord.class)
public class FuAlertRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 患者ID
     */
    @ExcelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 医生ID
     */
    @ExcelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 规则ID
     */
    @ExcelProperty(value = "规则ID")
    private Long ruleId;

    /**
     * 表单记录ID
     */
    @ExcelProperty(value = "表单记录ID")
    private Long recordId;

    /**
     * 规则名称
     */
    @ExcelProperty(value = "规则名称")
    private String ruleName;

    /**
     * 变量编码
     */
    @ExcelProperty(value = "变量编码")
    private String varCode;

    /**
     * 触发值
     */
    @ExcelProperty(value = "触发值")
    private String value;

    /**
     * 级别(1提示 2警告 3危急)
     */
    @ExcelProperty(value = "级别")
    private String level;

    /**
     * 处理状态(0待处理 1已处理 2忽略)
     */
    @ExcelProperty(value = "处理状态")
    private String handleStatus;

    /**
     * 处理人
     */
    @ExcelProperty(value = "处理人")
    private Long handlerId;

    /**
     * 处理时间
     */
    @ExcelProperty(value = "处理时间")
    private LocalDateTime handleTime;

    /**
     * 处理意见
     */
    @ExcelProperty(value = "处理意见")
    private String handleNote;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
