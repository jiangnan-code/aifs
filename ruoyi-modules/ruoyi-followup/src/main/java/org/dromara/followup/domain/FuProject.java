package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 随访项目对象 fu_project
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_project")
public class FuProject extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 项目代码
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 所属单位(合作企业)
     */
    private Long companyId;

    /**
     * 项目类型
     */
    private String projectType;

    /**
     * 病种编码
     */
    private String diseaseCode;

    /**
     * 是否公开(0否 1是)
     */
    private String isPublic;

    /**
     * 允许单患者随访表调整(0否 1是)
     */
    private String allowFormAdjust;

    /**
     * 状态(0初始化 1已发布 2已关闭)
     */
    private String status;

    /**
     * 项目介绍
     */
    private String intro;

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
