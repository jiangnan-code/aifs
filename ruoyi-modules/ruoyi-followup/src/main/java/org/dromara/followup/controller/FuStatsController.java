package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.service.IFuStatsService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据看板
 *
 * @author followup
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/stats")
public class FuStatsController extends BaseController {

    private final IFuStatsService statsService;
    private final FollowupContext context;

    /**
     * 医生工作台数据展示（医生看本人，运营看全平台）
     */
    @SaCheckPermission("followup:stats:dashboard")
    @GetMapping("/dashboard")
    public R<Map<String, Long>> dashboard() {
        return R.ok(statsService.doctorDashboard(context.doctorScope()));
    }

    /**
     * 平台概览
     */
    @SaCheckPermission("followup:stats:overview")
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(statsService.platformOverview());
    }
}
