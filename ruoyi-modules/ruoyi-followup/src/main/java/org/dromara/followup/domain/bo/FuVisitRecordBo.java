package org.dromara.followup.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.followup.domain.FuVisitRecord;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;

/**
 * 就诊记录业务对象 fu_visit_record
 *
 * @author followup
 */
@Data
@AutoMapper(target = FuVisitRecord.class, reverseConvertGenerate = false)
public class FuVisitRecordBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 患者ID
     */
    @NotNull(message = "患者ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long patientId;

    /**
     * 就诊日期
     */
    @NotNull(message = "就诊日期不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}
