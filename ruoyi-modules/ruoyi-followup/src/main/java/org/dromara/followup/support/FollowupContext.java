package org.dromara.followup.support;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.followup.domain.FuDoctor;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPatientDoctor;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.mapper.FuDoctorMapper;
import org.dromara.followup.mapper.FuPatientDoctorMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.springframework.stereotype.Component;

/**
 * 随访登录上下文：识别当前登录人是医生还是患者，并提供数据范围校验。
 * <p>
 * 运营人员（非医生、非患者）不受医生范围限制；医生只能访问自己绑定的患者；
 * 患者只能访问本人数据，患者端接口一律从登录态取患者，不信任前端入参。
 *
 * @author followup
 */
@Component
@RequiredArgsConstructor
public class FollowupContext {

    private final FuDoctorMapper doctorMapper;
    private final FuPatientMapper patientMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;

    /**
     * 当前登录用户对应的医生，不是医生返回 null
     */
    public FuDoctor currentDoctor() {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return null;
        }
        return doctorMapper.selectOne(QueryBuilder.lambda(FuDoctor.class).eq(FuDoctor::getUserId, userId).build(), false);
    }

    /**
     * 当前登录医生，不是医生抛出异常
     */
    public FuDoctor requireDoctor() {
        FuDoctor doctor = currentDoctor();
        if (doctor == null) {
            throw new ServiceException("当前账号尚未完善医生信息");
        }
        if (FollowupConstants.DISABLE.equals(doctor.getStatus())) {
            throw new ServiceException("医生账号已停用");
        }
        return doctor;
    }

    /**
     * 当前登录用户对应的患者，未注册返回 null
     */
    public FuPatient currentPatient() {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return null;
        }
        return patientMapper.selectOne(QueryBuilder.lambda(FuPatient.class).eq(FuPatient::getUserId, userId).build(), false);
    }

    /**
     * 当前登录患者，未注册抛出异常
     */
    public FuPatient requirePatient() {
        FuPatient patient = currentPatient();
        if (patient == null) {
            throw new ServiceException("请先完善患者信息");
        }
        return patient;
    }

    /**
     * 医生数据范围：当前用户是医生（且非超管）时返回其用户ID，否则返回 null（不限制）
     */
    public Long doctorScope() {
        if (LoginHelper.isSuperAdmin()) {
            return null;
        }
        FuDoctor doctor = currentDoctor();
        return doctor == null ? null : doctor.getUserId();
    }

    /**
     * 医生数据范围内的患者ID子查询（非医生返回 null 表示不限制），用于 inSql 过滤患者相关列表
     */
    public String patientScopeSql() {
        Long doctorUserId = doctorScope();
        return doctorUserId == null ? null : patientScopeSql(doctorUserId);
    }

    /**
     * 绑定患者ID子查询；doctorUserId 为空时返回全部已绑定患者。ID 为 Long 类型，拼接无注入风险
     *
     * @param doctorUserId 医生用户ID
     */
    public static String patientScopeSql(Long doctorUserId) {
        String sql = "select patient_id from fu_patient_doctor where del_flag = '0' and bind_status = '0'";
        return doctorUserId == null ? sql : sql + " and doctor_id = " + doctorUserId.longValue();
    }

    /**
     * 校验当前用户能否访问指定患者
     *
     * @param patientId 患者ID
     */
    public void checkPatientAccess(Long patientId) {
        Long doctorUserId = doctorScope();
        if (doctorUserId == null) {
            return;
        }
        boolean bound = patientDoctorMapper.exists(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, patientId)
            .eq(FuPatientDoctor::getDoctorId, doctorUserId)
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .build());
        if (!bound) {
            throw new ServiceException("无权访问该患者数据");
        }
    }
}
