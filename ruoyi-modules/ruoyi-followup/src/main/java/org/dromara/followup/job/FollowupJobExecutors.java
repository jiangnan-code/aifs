package org.dromara.followup.job;

import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.common.log.SnailJobLog;
import com.aizuda.snailjob.model.dto.ExecuteResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 随访 SnailJob 执行器。需在 SnailJob 控制台新建对应任务：
 * <ul>
 *     <li>followupRollingJob：每日 01:00，滚动生成周期随访任务</li>
 *     <li>followupDailyRemindJob：每日 05:00，生成当日用药/运动/饮食提醒与明日复诊提醒</li>
 *     <li>followupRemindDispatchJob：每 5 分钟，发送到期提醒</li>
 * </ul>
 *
 * @author followup
 */
@Component
@RequiredArgsConstructor
public class FollowupJobExecutors {

    private final FollowupJobService jobService;

    /**
     * 滚动生成周期随访任务
     */
    @JobExecutor(name = "followupRollingJob")
    public ExecuteResult rolling(JobArgs args) {
        int n = jobService.rollingGenerate();
        SnailJobLog.REMOTE.info("滚动生成随访任务 {} 条", n);
        return ExecuteResult.success(n);
    }

    /**
     * 生成每日健康提醒
     */
    @JobExecutor(name = "followupDailyRemindJob")
    public ExecuteResult dailyRemind(JobArgs args) {
        int n = jobService.dailyReminds();
        SnailJobLog.REMOTE.info("生成每日提醒 {} 条", n);
        return ExecuteResult.success(n);
    }

    /**
     * 发送到期提醒
     */
    @JobExecutor(name = "followupRemindDispatchJob")
    public ExecuteResult dispatch(JobArgs args) {
        int n = jobService.dispatch();
        SnailJobLog.REMOTE.info("发送提醒 {} 条", n);
        return ExecuteResult.success(n);
    }
}
