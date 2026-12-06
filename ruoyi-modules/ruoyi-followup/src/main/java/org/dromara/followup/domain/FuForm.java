package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * CRF表单对象 fu_form
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_form")
public class FuForm extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 表单名称
     */
    private String formName;

    /**
     * 表单编码
     */
    private String formCode;

    /**
     * 标签
     */
    private String tags;

    /**
     * 发布状态(0草稿 1已发布)
     */
    private String status;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 所属项目(空为平台表单库)
     */
    private Long projectId;

    /**
     * 来源表单ID
     */
    private Long sourceFormId;

    /**
     * 界面设置(JSON)
     */
    private String uiConfig;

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
