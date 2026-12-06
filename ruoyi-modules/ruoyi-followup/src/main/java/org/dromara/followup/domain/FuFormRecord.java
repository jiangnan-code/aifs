package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 表单填写记录对象 fu_form_record
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_form_record")
public class FuFormRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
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
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
