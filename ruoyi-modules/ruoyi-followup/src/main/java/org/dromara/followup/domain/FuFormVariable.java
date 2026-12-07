package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 表单变量对象 fu_form_variable
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_form_variable")
public class FuFormVariable extends BaseEntity {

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
     * 变量编码
     */
    private String varCode;

    /**
     * 变量名称
     */
    private String varName;

    /**
     * 变量类型(text/number/radio/checkbox/date/datetime/textarea/file)
     */
    private String varType;

    /**
     * 单位
     */
    private String unit;

    /**
     * 选项(JSON数组)
     */
    private String options;

    /**
     * 是否必填(0否 1是)
     */
    private String required;

    /**
     * 最小值
     */
    private BigDecimal minValue;

    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 校验正则
     */
    private String regex;

    /**
     * 显示条件（SpEL，以 #变量编码 引用本表单其他变量，如 #sym == '口渴'），不满足时隐藏且不校验、不保存
     */
    private String showIf;

    /**
     * 计算公式（SpEL，如 #weight / ((#height / 100) ^ 2)），配置后为只读计算字段
     */
    private String formula;

    /**
     * 分组
     */
    private String groupName;

    /**
     * 排序
     */
    private Integer orderNum;

    /**
     * 说明
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
