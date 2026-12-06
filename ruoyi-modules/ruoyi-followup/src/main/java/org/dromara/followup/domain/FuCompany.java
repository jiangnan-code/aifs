package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;


/**
 * 合作企业对象 fu_company
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_company")
public class FuCompany extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 企业名称
     */
    private String name;

    /**
     * 简介
     */
    private String intro;

    /**
     * 官方网站
     */
    private String website;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系电子邮件
     */
    private String contactEmail;

    /**
     * 联系电话号码
     */
    private String contactPhone;

    /**
     * 状态(0正常 1停用)
     */
    private String status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
