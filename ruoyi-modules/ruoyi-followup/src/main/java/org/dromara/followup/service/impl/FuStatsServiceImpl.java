package org.dromara.followup.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuStatsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据看板统计
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuStatsServiceImpl implements IFuStatsService {

    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuPatientMapper patientMapper;
    private final FuFollowupTaskMapper taskMapper;
    private final FuFormRecordMapper recordMapper;
    private final FuAlertRecordMapper alertMapper;
    private final FuProjectMapper projectMapper;
    private final FuDoctorMapper doctorMapper;

    @Override
    public Map<String, Long> doctorDashboard(Long doctorUserId) {
        Map<String, Long> m = new LinkedHashMap<>();
        String scope = "select patient_id from fu_patient_doctor where del_flag = '0' and bind_status = '0'"
            + (doctorUserId == null ? "" : " and doctor_id = " + doctorUserId);
        m.put("patientCount", patientMapper.selectCount(QueryBuilder.lambda(FuPatient.class).inSql(FuPatient::getId, scope).build()));
        m.put("monthNewCount", patientDoctorMapper.selectCount(QueryBuilder.lambda(FuPatientDoctor.class)
            .eqIfPresent(FuPatientDoctor::getDoctorId, doctorUserId)
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .ge(FuPatientDoctor::getBindTime, LocalDate.now().withDayOfMonth(1).atStartOfDay())
            .build()));
        m.put("unassignedCount", patientDoctorMapper.selectCount(QueryBuilder.lambda(FuPatientDoctor.class)
            .eqIfPresent(FuPatientDoctor::getDoctorId, doctorUserId)
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .isNull(FuPatientDoctor::getGroupId)
            .build()));
        m.put("pendingTaskCount", taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
            .eqIfPresent(FuFollowupTask::getDoctorId, doctorUserId)
            .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_PENDING)
            .eq(FuFollowupTask::getFillMode, FollowupConstants.FILL_DOCTOR)
            .lt(FuFollowupTask::getPlanTime, LocalDate.now().plusDays(8).atStartOfDay())
            .build()));
        m.put("overdueTaskCount", taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
            .eqIfPresent(FuFollowupTask::getDoctorId, doctorUserId)
            .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_PENDING)
            .lt(FuFollowupTask::getPlanTime, LocalDate.now().atStartOfDay())
            .build()));
        m.put("patientFillCount", recordMapper.selectCount(QueryBuilder.lambda(FuFormRecord.class)
            .eq(FuFormRecord::getFillBy, FollowupConstants.FILL_PATIENT)
            .eq(FuFormRecord::getStatus, FollowupConstants.RECORD_SUBMITTED)
            .inSql(FuFormRecord::getPatientId, scope)
            .build()));
        m.put("pendingAlertCount", alertMapper.selectCount(QueryBuilder.lambda(FuAlertRecord.class)
            .eqIfPresent(FuAlertRecord::getDoctorId, doctorUserId)
            .eq(FuAlertRecord::getHandleStatus, FollowupConstants.ALERT_WAIT)
            .build()));
        return m;
    }

    @Override
    public Map<String, Object> platformOverview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("projectCount", projectMapper.selectCount(null));
        m.put("publishedProjectCount", projectMapper.selectCount(QueryBuilder.lambda(FuProject.class)
            .eq(FuProject::getStatus, FollowupConstants.PROJECT_PUBLISHED).build()));
        m.put("doctorCount", doctorMapper.selectCount(null));
        m.put("patientCount", patientMapper.selectCount(null));
        LocalDateTime now = LocalDateTime.now();
        long due = taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
            .ne(FuFollowupTask::getStatus, FollowupConstants.TASK_CANCELED)
            .le(FuFollowupTask::getPlanTime, now).build());
        long done = taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
            .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_DONE)
            .le(FuFollowupTask::getPlanTime, now).build());
        m.put("dueTaskCount", due);
        m.put("doneTaskCount", done);
        m.put("completionRate", due == 0 ? BigDecimal.ZERO
            : BigDecimal.valueOf(done * 100).divide(BigDecimal.valueOf(due), 2, RoundingMode.HALF_UP));
        m.put("pendingAlertCount", alertMapper.selectCount(QueryBuilder.lambda(FuAlertRecord.class)
            .eq(FuAlertRecord::getHandleStatus, FollowupConstants.ALERT_WAIT).build()));
        return m;
    }
}
