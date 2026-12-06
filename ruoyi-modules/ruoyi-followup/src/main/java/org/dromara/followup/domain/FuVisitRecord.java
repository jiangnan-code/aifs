package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;

/**
 * 就诊记录对象 fu_visit_record
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_visit_record")
public class FuVisitRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 就诊日期
     */
    private LocalDate visitDate;

    /**
     * 医院
     */
    private String hospital;

    /**
     * 科室
     */
    private String dept;

    /**
     * 医生
     */
    private String doctorName;

    /**
     * 诊断
     */
    private String diagnosis;

    /**
     * 下次复诊日期
     */
    private LocalDate nextVisitDate;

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
