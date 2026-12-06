package org.dromara.followup.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.followup.domain.FuFormRecord;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 表单填写记录视图对象 fu_form_record
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = FuFormRecord.class)
public class FuFormRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 表单ID
     */
    @ExcelProperty(value = "表单ID")
    private Long formId;

    /**
     * 表单版本
     */
    @ExcelProperty(value = "表单版本")
    private Integer formVersion;

    /**
     * 患者ID
     */
    @ExcelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 随访任务ID
     */
    @ExcelProperty(value = "随访任务ID")
    private Long taskId;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 填写人类型(1医生 2患者)
     */
    @ExcelProperty(value = "填写人类型")
    private String fillBy;

    /**
     * 填写人用户ID
     */
    @ExcelProperty(value = "填写人用户ID")
    private Long fillerId;

    /**
     * 状态(0暂存 1已提交)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private LocalDateTime submitTime;

    /**
     * 是否有效(0否 1是)
     */
    @ExcelProperty(value = "是否有效")
    private String valid;

    /**
     * 来源(0随访 1导入)
     */
    @ExcelProperty(value = "来源")
    private String source;

    /**
     * 表单数据(JSON)
     */
    private String data;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
