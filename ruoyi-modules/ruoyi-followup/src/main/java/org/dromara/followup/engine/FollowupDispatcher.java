package org.dromara.followup.engine;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 随访任务调度器（每分钟）。
 * <ol>
 *     <li>到期任务：有语音线路则下发外呼，否则直接降级为短信自填；</li>
 *     <li>未接通任务：按间隔重拨，超过次数后降级短信；</li>
 *     <li>超过时间窗仍未完成：标记失访并生成失联工单（科研失访率统计依据）。</li>
 * </ol>
 * 仅在外呼时段内执行外呼，避免夜间扰民投诉；集群部署通过 Redis 锁保证单实例执行。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FollowupDispatcher {

    private static final String LOCK = "followup:dispatch:lock";

    private final FollowupProperties properties;
    private final FuTaskMapper taskMapper;
    private final FuPatientMapper patientMapper;
    private final CallGateway callGateway;
    private final MessageSender messageSender;
    private final AlertRecorder alertRecorder;

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void tick() {
        if (!properties.getScheduler().isEnabled()) {
            return;
        }
        try {
            if (!RedisUtils.setObjectIfAbsent(LOCK, "1", Duration.ofSeconds(55))) {
                return;
            }
        } catch (Exception e) {
            log.debug("随访调度锁获取失败: {}", e.getMessage());
            return;
        }
        try {
            markLost();
            if (inCallWindow()) {
                dispatchDue();
            }
        } catch (Exception e) {
            log.error("随访调度异常", e);
        }
    }

    private boolean inCallWindow() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(LocalTime.parse(properties.getScheduler().getCallStart()))
            && !now.isAfter(LocalTime.parse(properties.getScheduler().getCallEnd()));
    }

    /**
     * 立即派发（供手动触发）
     */
    public int dispatchDue() {
        LocalDateTime now = LocalDateTime.now();
        FollowupProperties.Scheduler cfg = properties.getScheduler();
        List<FuTask> due = taskMapper.selectPage(new Page<>(1, cfg.getBatchSize(), false), Wrappers.<FuTask>lambdaQuery()
            .and(w -> w.eq(FuTask::getStatus, FuConstants.TASK_PENDING).le(FuTask::getPlanTime, now)
                .or().eq(FuTask::getStatus, FuConstants.TASK_NO_ANSWER).le(FuTask::getNextRetryTime, now))
            .orderByAsc(FuTask::getPlanTime)).getRecords();
        int n = 0;
        for (FuTask task : due) {
            FuPatient p = patientMapper.selectById(task.getPatientId());
            if (p == null || "1".equals(p.getOptOut()) || !"0".equals(p.getStatus())) {
                task.setStatus(FuConstants.TASK_CANCELLED);
                task.setRemark("患者状态不再需要随访");
                taskMapper.updateById(task);
                continue;
            }
            int attempts = task.getAttempts() == null ? 0 : task.getAttempts();
            boolean preferCall = FuConstants.CH_AI_CALL.equals(task.getChannel());
            if (preferCall && attempts < cfg.getMaxAttempts() && callGateway.enabled()) {
                if (callGateway.dial(task, p)) {
                    task.setStatus(FuConstants.TASK_CALLING);
                    // 平台若未回调，按重拨策略兜底
                    task.setNextRetryTime(now.plusMinutes(cfg.getRetryMinutes()));
                    taskMapper.updateById(task);
                    n++;
                    continue;
                }
            }
            if (FuConstants.CH_REMIND.equals(task.getChannel())) {
                try {
                    messageSender.sendText(p, render(task.getRemark(), p));
                    task.setStatus(FuConstants.TASK_COMPLETED);
                    task.setCompleteTime(now);
                } catch (Exception e) {
                    task.setStatus(FuConstants.TASK_NO_ANSWER);
                    task.setNextRetryTime(now.plusMinutes(cfg.getRetryMinutes()));
                }
                taskMapper.updateById(task);
                n++;
                continue;
            }
            if (FuConstants.CH_MANUAL.equals(task.getChannel())) {
                continue;
            }
            try {
                messageSender.sendFormLink(p, task);
                task.setStatus(FuConstants.TASK_SMS_SENT);
                task.setRemark(preferCall ? "外呼未接通/无线路，已降级短信自填" : null);
                task.setNextRetryTime(now.plusDays(2));
                taskMapper.updateById(task);
                n++;
            } catch (Exception e) {
                log.warn("任务 {} 短信降级失败: {}", task.getId(), e.getMessage());
                task.setStatus(FuConstants.TASK_NO_ANSWER);
                task.setNextRetryTime(now.plusMinutes(cfg.getRetryMinutes()));
                task.setRemark("短信发送失败：" + e.getMessage());
                taskMapper.updateById(task);
            }
        }
        return n;
    }

    private String render(String tpl, FuPatient p) {
        String t = tpl == null ? "" : tpl;
        return "【" + properties.getHospitalName() + "】" + t.replace("{name}", p.getPatientName())
            .replace("{dept}", p.getDeptName() == null ? "" : p.getDeptName())
            .replace("{hospital}", properties.getHospitalName());
    }

    /**
     * 超时间窗未完成 → 失访。
     */
    private void markLost() {
        List<FuTask> expired = taskMapper.selectPage(new Page<>(1, 200, false), Wrappers.<FuTask>lambdaQuery()
            .in(FuTask::getStatus, FuConstants.TASK_OPEN)
            .lt(FuTask::getDeadline, LocalDateTime.now())).getRecords();
        for (FuTask t : expired) {
            t.setStatus(FuConstants.TASK_LOST);
            t.setRemark("超出随访时间窗未完成");
            taskMapper.updateById(t);
            alertRecorder.raise(t, null, FuConstants.RISK_LOW, "NO_CONTACT", null,
                t.getNodeName() + " 随访失访（尝试 " + (t.getAttempts() == null ? 0 : t.getAttempts()) + " 次）",
                null, "人工电话补访，或核对联系方式");
        }
    }
}
