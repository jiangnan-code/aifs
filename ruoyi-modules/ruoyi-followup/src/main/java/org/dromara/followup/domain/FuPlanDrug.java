package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 用药方案对象 fu_plan_drug
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_plan_drug")
public class FuPlanDrug extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目组别ID
     */
    private Long groupId;

    /**
     * 用药字典ID
     */
    private Long dictId;

    /**
     * 药物名称
     */
    private String drugName;

    /**
     * 剂量
     */
    private String dosage;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 用法
     */
    private String usageMethod;

    /**
     * 提醒时间(HH
     */
    private String remindTime;

    /**
     * 持续天数
     */
    private Integer durationDays;

    /**
     * 生效状态(0生效 1失效)
     */
    private String status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
