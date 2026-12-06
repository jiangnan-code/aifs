package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuRemind;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 提醒视图对象 fu_remind
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuRemind.class)
public class FuRemindVo implements Serializable {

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
     * 接收用户ID
     */
    @ExcelProperty(value = "接收用户ID")
    private Long userId;

    /**
     * 提醒类型(followup/visit/drug/exercise/diet/education/alert)
     */
    @ExcelProperty(value = "提醒类型")
    private String remindType;

    /**
     * 业务ID
     */
    @ExcelProperty(value = "业务ID")
    private Long bizId;

    /**
     * 提醒时间
     */
    @ExcelProperty(value = "提醒时间")
    private LocalDateTime remindTime;

    /**
     * 标题
     */
    @ExcelProperty(value = "标题")
    private String title;

    /**
     * 内容
     */
    @ExcelProperty(value = "内容")
    private String content;

    /**
     * 发送状态(0待发送 1已发送 2失败)
     */
    @ExcelProperty(value = "发送状态")
    private String sendStatus;

    /**
     * 发送时间
     */
    @ExcelProperty(value = "发送时间")
    private LocalDateTime sendTime;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
