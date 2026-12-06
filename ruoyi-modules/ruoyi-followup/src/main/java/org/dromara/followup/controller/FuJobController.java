package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.job.FollowupJobService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 随访定时任务手动触发（仅超级管理员，用于补跑或未部署 SnailJob 时）
 *
 * @author followup
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/job")
public class FuJobController extends BaseController {

    private final FollowupJobService jobService;

    /**
     * 滚动生成周期随访任务
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @Log(title = "随访任务滚动生成", businessType = BusinessType.OTHER)
    @PostMapping("/rolling")
    public R<Integer> rolling() {
        return R.ok(jobService.rollingGenerate());
    }

    /**
     * 生成每日健康提醒
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @Log(title = "随访每日提醒生成", businessType = BusinessType.OTHER)
    @PostMapping("/dailyRemind")
    public R<Integer> dailyRemind() {
        return R.ok(jobService.dailyReminds());
    }

    /**
     * 发送到期提醒
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @PostMapping("/dispatch")
    public R<Integer> dispatch() {
        return R.ok(jobService.dispatch());
    }
}
