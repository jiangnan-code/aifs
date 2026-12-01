package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.bo.FuTaskBo;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.domain.vo.FuTaskVo;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.engine.MessageSender;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.dromara.followup.service.IFuTaskService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * 随访任务服务实现
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FuTaskServiceImpl implements IFuTaskService {

    private final FuTaskMapper taskMapper;
    private final FuPatientMapper patientMapper;
    private final FuRecordMapper recordMapper;
    private final MessageSender messageSender;

    @Override
    public FuTaskVo queryById(Long id) {
        return taskMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuTaskVo> queryPageList(FuTaskBo bo, PageQuery pageQuery) {
        Page<FuTaskVo> result = taskMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuTaskVo> queryList(FuTaskBo bo) {
        return taskMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuTask> buildQueryWrapper(FuTaskBo bo) {
        var params = bo.getParams();
        LambdaQueryWrapper<FuTask> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getPatientId() != null, FuTask::getPatientId, bo.getPatientId());
        lqw.eq(bo.getPlanId() != null, FuTask::getPlanId, bo.getPlanId());
        lqw.like(StringUtils.isNotBlank(bo.getPatientName()), FuTask::getPatientName, bo.getPatientName());
        lqw.eq(StringUtils.isNotBlank(bo.getDeptName()), FuTask::getDeptName, bo.getDeptName());
        lqw.eq(StringUtils.isNotBlank(bo.getOrgName()), FuTask::getOrgName, bo.getOrgName());
        lqw.eq(StringUtils.isNotBlank(bo.getChannel()), FuTask::getChannel, bo.getChannel());
        lqw.eq(StringUtils.isNotBlank(bo.getTimepoint()), FuTask::getTimepoint, bo.getTimepoint());
        lqw.eq(StringUtils.isNotBlank(bo.getRiskLevel()), FuTask::getRiskLevel, bo.getRiskLevel());
        if (StringUtils.isNotBlank(bo.getStatus())) {
            lqw.in(FuTask::getStatus, List.of(bo.getStatus().split(",")));
        }
        lqw.between(params.get("beginPlanTime") != null && params.get("endPlanTime") != null,
            FuTask::getPlanTime, params.get("beginPlanTime"), params.get("endPlanTime"));
        lqw.orderByAsc(FuTask::getPlanTime).orderByDesc(FuTask::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(FuTaskBo bo) {
        FuTask add = MapstructUtils.convert(bo, FuTask.class);
        FuPatient p = patientMapper.selectById(add.getPatientId());
        if (p == null) {
            throw new ServiceException("患者不存在");
        }
        add.setPatientName(p.getPatientName());
        add.setDeptName(p.getDeptName());
        add.setOrgName(p.getOrgName());
        add.setDiagName(p.getDiagName());
        add.setNodeName(StringUtils.defaultIfBlank(add.getNodeName(), "临时随访"));
        add.setTimepoint(StringUtils.defaultIfBlank(add.getTimepoint(), "ADHOC"));
        add.setChannel(StringUtils.defaultIfBlank(add.getChannel(), FuConstants.CH_AI_CALL));
        add.setStatus(FuConstants.TASK_PENDING);
        add.setAttempts(0);
        add.setRiskLevel(FuConstants.RISK_NONE);
        if (add.getDeadline() == null) {
            add.setDeadline(add.getPlanTime().plusDays(7));
        }
        add.setAccessToken(UUID.randomUUID().toString().replace("-", ""));
        boolean ok = taskMapper.insert(add) > 0;
        bo.setId(add.getId());
        return ok;
    }

    @Override
    public Boolean updateByBo(FuTaskBo bo) {
        FuTask old = taskMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("任务不存在");
        }
        if (!FuConstants.TASK_OPEN.contains(old.getStatus()) && !FuConstants.TASK_LOST.equals(old.getStatus())) {
            throw new ServiceException("已结束的任务不能修改");
        }
        FuTask update = new FuTask();
        update.setId(bo.getId());
        update.setPlanTime(bo.getPlanTime());
        update.setDeadline(bo.getDeadline());
        update.setChannel(bo.getChannel());
        update.setRemark(bo.getRemark());
        update.setStatus(FuConstants.TASK_PENDING);
        update.setNextRetryTime(null);
        return taskMapper.updateById(update) > 0;
    }

    @Override
    public Boolean cancel(Collection<Long> ids, String reason) {
        return taskMapper.update(null, Wrappers.<FuTask>lambdaUpdate()
            .set(FuTask::getStatus, FuConstants.TASK_CANCELLED)
            .set(FuTask::getRemark, StringUtils.defaultIfBlank(reason, "人工取消"))
            .in(FuTask::getId, ids)
            .in(FuTask::getStatus, FuConstants.TASK_OPEN)) > 0;
    }

    @Override
    public void sendFormSms(Long taskId) {
        FuTask task = taskMapper.selectById(taskId);
        if (task == null || !FuConstants.TASK_OPEN.contains(task.getStatus())) {
            throw new ServiceException("任务不存在或已结束");
        }
        FuPatient p = patientMapper.selectById(task.getPatientId());
        messageSender.sendFormLink(p, task);
        task.setStatus(FuConstants.TASK_SMS_SENT);
        task.setChannel(FuConstants.CH_SMS_FORM);
        task.setNextRetryTime(LocalDateTime.now().plusDays(2));
        taskMapper.updateById(task);
    }

    @Override
    public List<FuRecordVo> records(Long taskId) {
        return recordMapper.selectVoList(Wrappers.<FuRecord>lambdaQuery()
            .eq(FuRecord::getTaskId, taskId).orderByDesc(FuRecord::getStartTime));
    }

    @Override
    public List<FuRecordVo> patientRecords(Long patientId) {
        return recordMapper.selectVoList(Wrappers.<FuRecord>lambdaQuery()
            .eq(FuRecord::getPatientId, patientId).orderByDesc(FuRecord::getStartTime));
    }

    @Override
    public FuRecordVo recordById(Long recordId) {
        return recordMapper.selectVoById(recordId);
    }
}
