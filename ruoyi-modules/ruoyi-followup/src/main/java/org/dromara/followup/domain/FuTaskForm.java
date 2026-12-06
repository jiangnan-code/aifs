package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 任务表单对象 fu_task_form
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_task_form")
public class FuTaskForm extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 填写记录ID
     */
    private Long recordId;

    /**
     * 状态(0未填 1暂存 2已提交)
     */
    private String status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
