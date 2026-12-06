package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 表单变量值对象 fu_form_record_value
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_form_record_value")
public class FuFormRecordValue extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 记录ID
     */
    private Long recordId;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 变量编码
     */
    private String varCode;

    /**
     * 数值
     */
    private BigDecimal valueNum;

    /**
     * 文本值
     */
    private String valueText;

    /**
     * 日期值
     */
    private LocalDateTime valueDate;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
