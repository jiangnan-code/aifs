package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 饮食字典对象 fu_dict_diet
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_dict_diet")
public class FuDictDiet extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 饮食说明
     */
    private String dietDesc;

    /**
     * 餐次
     */
    private String mealType;

    /**
     * 热量
     */
    private String calories;

    /**
     * 状态(0正常 1停用)
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
