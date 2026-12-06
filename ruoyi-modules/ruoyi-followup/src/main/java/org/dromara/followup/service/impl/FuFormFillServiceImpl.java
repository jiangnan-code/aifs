package org.dromara.followup.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.dto.FormFillBo;
import org.dromara.followup.domain.dto.TaskFormDetailVo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;
import org.dromara.followup.domain.vo.FuFormVariableVo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.engine.FormValidator;
import org.dromara.followup.event.FormSubmittedEvent;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuFollowupTaskService;
import org.dromara.followup.service.IFuFormFillService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * 随访任务表单填写服务
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFormFillServiceImpl implements IFuFormFillService {

    private final FuFollowupTaskMapper taskMapper;
    private final FuTaskFormMapper taskFormMapper;
    private final FuFormMapper formMapper;
    private final FuFormVariableMapper variableMapper;
    private final FuFormRecordMapper recordMapper;
    private final FuFormRecordValueMapper recordValueMapper;
    private final IFuFollowupTaskService taskService;
    private final FormValidator formValidator;
    private final FollowupContext context;
    private final ApplicationEventPublisher publisher;

    /**
     * 加载任务并校验访问权限：患者只能访问本人任务，医生只能访问负责患者的任务
     */
    private FuFollowupTask loadTask(Long taskId, boolean asPatient) {
        FuFollowupTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("随访任务不存在");
        }
        if (asPatient) {
            FuPatient patient = context.requirePatient();
            if (!Objects.equals(patient.getId(), task.getPatientId())) {
                throw new ServiceException("无权访问该随访任务");
            }
        } else {
            context.checkPatientAccess(task.getPatientId());
        }
        return task;
    }

    @Override
    public TaskFormDetailVo taskDetail(Long taskId, boolean asPatient) {
        FuFollowupTask task = loadTask(taskId, asPatient);
        FuFollowupTaskVo taskVo = taskMapper.selectVoById(taskId);
        taskService.fill(List.of(taskVo));
        List<FuTaskForm> tfs = taskFormMapper.selectList(QueryBuilder.lambda(FuTaskForm.class)
            .eq(FuTaskForm::getTaskId, task.getId()).orderByAsc(FuTaskForm::getId).build());
        List<TaskFormDetailVo.FormItem> items = new ArrayList<>();
        for (FuTaskForm tf : tfs) {
            TaskFormDetailVo.FormItem item = new TaskFormDetailVo.FormItem();
            FuFormVo form = formMapper.selectVoById(tf.getFormId());
            item.setForm(form);
            item.setVariables(variableMapper.selectVoList(QueryBuilder.lambda(FuFormVariable.class)
                .eq(FuFormVariable::getFormId, tf.getFormId())
                .orderByAsc(FuFormVariable::getOrderNum, FuFormVariable::getId).build()));
            item.setStatus(tf.getStatus());
            if (tf.getRecordId() != null) {
                FuFormRecord record = recordMapper.selectById(tf.getRecordId());
                if (record != null) {
                    item.setRecordId(record.getId());
                    item.setData(StringUtils.isBlank(record.getData()) ? Map.of() : JsonUtils.parseMap(record.getData()));
                    item.setFillBy(record.getFillBy());
                    item.setSubmitTime(record.getSubmitTime());
                }
            }
            items.add(item);
        }
        TaskFormDetailVo vo = new TaskFormDetailVo();
        vo.setTask(taskVo);
        vo.setForms(items);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(FormFillBo bo, boolean asPatient) {
        FuFollowupTask task = loadTask(bo.getTaskId(), asPatient);
        if (FollowupConstants.TASK_CANCELED.equals(task.getStatus())) {
            throw new ServiceException("随访任务已取消");
        }
        if (asPatient && !FollowupConstants.FILL_PATIENT.equals(task.getFillMode())) {
            throw new ServiceException("该随访任务需由医生填写");
        }
        FuTaskForm tf = taskFormMapper.selectOne(QueryBuilder.lambda(FuTaskForm.class)
            .eq(FuTaskForm::getTaskId, task.getId())
            .eq(FuTaskForm::getFormId, bo.getFormId())
            .build(), false);
        if (tf == null) {
            throw new ServiceException("该表单不属于此随访任务");
        }
        if (FollowupConstants.TASK_FORM_SUBMITTED.equals(tf.getStatus())) {
            throw new ServiceException("表单已提交，不能修改");
        }
        FuForm form = formMapper.selectById(bo.getFormId());
        if (form == null || !FollowupConstants.FORM_PUBLISHED.equals(form.getStatus())) {
            throw new ServiceException("表单未发布，暂不能填写");
        }
        List<FuFormVariable> variables = variableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
            .eq(FuFormVariable::getFormId, form.getId()).build());
        boolean submit = Boolean.TRUE.equals(bo.getSubmit());
        // 只保留表单中定义的变量，防止写入任意字段
        Set<String> codes = StreamUtils.toSet(variables, FuFormVariable::getVarCode);
        Map<String, Object> data = new LinkedHashMap<>();
        bo.getData().forEach((k, v) -> {
            if (codes.contains(k)) {
                data.put(k, v);
            }
        });
        formValidator.validate(variables, data, submit);

        FuFormRecord record = tf.getRecordId() == null ? null : recordMapper.selectById(tf.getRecordId());
        boolean isNew = record == null;
        if (isNew) {
            record = new FuFormRecord();
            record.setFormId(form.getId());
            record.setPatientId(task.getPatientId());
            record.setTaskId(task.getId());
            record.setProjectId(task.getProjectId());
            record.setSource(FollowupConstants.NO);
        }
        record.setFormVersion(form.getVersion());
        record.setFillBy(asPatient ? FollowupConstants.FILL_PATIENT : FollowupConstants.FILL_DOCTOR);
        record.setFillerId(LoginHelper.getUserId());
        record.setData(JsonUtils.toJsonString(data));
        record.setStatus(submit ? FollowupConstants.RECORD_SUBMITTED : FollowupConstants.RECORD_DRAFT);
        record.setValid(submit ? FollowupConstants.YES : FollowupConstants.NO);
        record.setSubmitTime(submit ? LocalDateTime.now() : null);
        if (isNew) {
            recordMapper.insert(record);
        } else {
            recordMapper.updateById(record);
        }
        FuTaskForm tfUpdate = new FuTaskForm();
        tfUpdate.setId(tf.getId());
        tfUpdate.setRecordId(record.getId());
        tfUpdate.setStatus(submit ? FollowupConstants.TASK_FORM_SUBMITTED : FollowupConstants.TASK_FORM_DRAFT);
        taskFormMapper.updateById(tfUpdate);
        if (submit) {
            writeValues(record, variables, data);
            publisher.publishEvent(new FormSubmittedEvent(record.getId(), record.getPatientId(), record.getFormId(), record.getProjectId()));
            tryComplete(task);
        }
        return record.getId();
    }

    /**
     * 按变量拆分存储表单值，用于科研检索、统计、预警与条件规则
     */
    private void writeValues(FuFormRecord record, List<FuFormVariable> variables, Map<String, Object> data) {
        recordValueMapper.delete(QueryBuilder.lambda(FuFormRecordValue.class).eq(FuFormRecordValue::getRecordId, record.getId()).build());
        List<FuFormRecordValue> values = new ArrayList<>();
        for (FuFormVariable v : variables) {
            Object value = data.get(v.getVarCode());
            if (value == null) {
                continue;
            }
            FuFormRecordValue rv = new FuFormRecordValue();
            rv.setRecordId(record.getId());
            rv.setFormId(record.getFormId());
            rv.setPatientId(record.getPatientId());
            rv.setVarCode(v.getVarCode());
            if ("number".equals(v.getVarType())) {
                BigDecimal num = FormValidator.toNumber(value);
                rv.setValueNum(num);
            } else if ("date".equals(v.getVarType()) || "datetime".equals(v.getVarType())) {
                rv.setValueDate(parseDate(String.valueOf(value)));
                rv.setValueText(String.valueOf(value));
            } else {
                rv.setValueText(value instanceof Collection<?> ? JsonUtils.toJsonString(value) : StringUtils.substring(String.valueOf(value), 0, 2000));
            }
            values.add(rv);
        }
        if (!values.isEmpty()) {
            recordValueMapper.insertBatch(values);
        }
    }

    private static LocalDateTime parseDate(String s) {
        try {
            return s.length() <= 10 ? java.time.LocalDate.parse(s).atStartOfDay() : LocalDateTime.parse(s.replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 任务下全部表单提交后，任务置为已执行
     */
    private boolean tryComplete(FuFollowupTask task) {
        boolean unfinished = taskFormMapper.exists(QueryBuilder.lambda(FuTaskForm.class)
            .eq(FuTaskForm::getTaskId, task.getId())
            .ne(FuTaskForm::getStatus, FollowupConstants.TASK_FORM_SUBMITTED)
            .build());
        if (unfinished || FollowupConstants.TASK_DONE.equals(task.getStatus())) {
            return false;
        }
        FuFollowupTask update = new FuFollowupTask();
        update.setId(task.getId());
        update.setStatus(FollowupConstants.TASK_DONE);
        update.setActualTime(LocalDateTime.now());
        taskMapper.updateById(update);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long taskId, boolean asPatient) {
        FuFollowupTask task = loadTask(taskId, asPatient);
        if (!FollowupConstants.TASK_PENDING.equals(task.getStatus())) {
            throw new ServiceException("只有待执行的任务可以提交");
        }
        if (!tryComplete(task)) {
            throw new ServiceException("请先提交任务下的全部表单");
        }
    }

    @Override
    public Map<String, Long> patientStats(Long patientId) {
        context.checkPatientAccess(patientId);
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("followupCount", taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
            .eq(FuFollowupTask::getPatientId, patientId).eq(FuFollowupTask::getStatus, FollowupConstants.TASK_DONE).build()));
        stats.put("patientFillCount", recordMapper.selectCount(QueryBuilder.lambda(FuFormRecord.class)
            .eq(FuFormRecord::getPatientId, patientId).eq(FuFormRecord::getFillBy, FollowupConstants.FILL_PATIENT)
            .eq(FuFormRecord::getStatus, FollowupConstants.RECORD_SUBMITTED).build()));
        stats.put("validFormCount", recordMapper.selectCount(QueryBuilder.lambda(FuFormRecord.class)
            .eq(FuFormRecord::getPatientId, patientId).eq(FuFormRecord::getValid, FollowupConstants.YES).build()));
        return stats;
    }
}
