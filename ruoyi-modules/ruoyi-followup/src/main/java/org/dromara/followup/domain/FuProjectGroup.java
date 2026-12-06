package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 项目组别对象 fu_project_group
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_project_group")
public class FuProjectGroup extends BaseEntity {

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
     * 组别名称
     */
    private String groupName;

    /**
     * 适用病程/严重度
     */
    private String diseaseStage;

    /**
     * 自动分组规则(SpEL)
     */
    private String autoAssignRule;

    /**
     * 显示顺序
     */
    private Integer orderNum;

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
