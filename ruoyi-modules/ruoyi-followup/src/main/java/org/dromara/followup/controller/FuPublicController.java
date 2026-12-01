package org.dromara.followup.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.redis.annotation.RateLimiter;
import org.dromara.common.redis.enums.LimitType;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.engine.DialogueEngine;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 患者自填问卷（免登录，凭任务令牌访问；短信 / 公众号 / 小程序 H5 共用）。
 * 只返回完成问卷所需的最少信息，姓名脱敏。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/public")
public class FuPublicController {

    private final FuTaskMapper taskMapper;
    private final FuFormMapper formMapper;
    private final FuPatientMapper patientMapper;
    private final DialogueEngine dialogueEngine;
    private final FollowupProperties properties;
    private final org.dromara.followup.service.IFuEducationService educationService;
    private final org.dromara.followup.service.FuPatientAgentService agentService;

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @GetMapping("/form/{token}")
    public R<Map<String, Object>> get(@PathVariable String token) {
        FuTask task = find(token);
        if (task == null) {
            return R.fail("链接无效");
        }
        FuForm form = formMapper.selectById(task.getFormId());
        FuPatient p = patientMapper.selectById(task.getPatientId());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("hospital", properties.getHospitalName());
        m.put("formName", form == null ? null : form.getFormName());
        m.put("nodeName", task.getNodeName());
        m.put("patientName", p == null ? "" : maskName(p.getPatientName()));
        m.put("items", form == null ? null : FormSupport.items(form.getItems()));
        m.put("done", FuConstants.TASK_COMPLETED.equals(task.getStatus()));
        m.put("expired", !FuConstants.TASK_OPEN.contains(task.getStatus()) && !FuConstants.TASK_COMPLETED.equals(task.getStatus())
            || task.getDeadline() != null && task.getDeadline().isBefore(LocalDateTime.now().minusDays(7)));
        return R.ok(m);
    }

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @PostMapping("/form/{token}")
    public R<Map<String, Object>> submit(@PathVariable String token, @RequestBody Map<String, Object> values) {
        limit(token, "submit", 10);
        FuTask task = find(token);
        if (task == null) {
            return R.fail("链接无效");
        }
        if (!FuConstants.TASK_OPEN.contains(task.getStatus()) && !FuConstants.TASK_LOST.equals(task.getStatus())) {
            return R.fail(FuConstants.TASK_COMPLETED.equals(task.getStatus()) ? "问卷已提交，感谢您的配合" : "该随访已结束");
        }
        var r = dialogueEngine.submit(task.getId(), values, FuConstants.CH_SMS_FORM, null);
        Map<String, Object> m = new LinkedHashMap<>();
        boolean concern = r.getAlerts().stream().anyMatch(a -> a.startsWith("[HIGH]") || a.startsWith("[MEDIUM]"));
        m.put("message", concern
            ? "提交成功。您反馈的部分情况需要医生关注，医护人员会尽快与您联系；如症状加重请及时就医或拨打 120。"
            : "提交成功，感谢您的配合，祝您早日康复！");
        return R.ok(m);
    }

    /**
     * 宣教阅读
     */
    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @GetMapping("/edu/{token}")
    public R<Map<String, Object>> education(@PathVariable String token) {
        return R.ok(educationService.read(token));
    }

    // ------------------------------------------------------------ 患者端健康教育智能体

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @GetMapping("/app/{token}")
    public R<Map<String, Object>> appHome(@PathVariable String token) {
        return R.ok(agentService.home(token));
    }

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @PostMapping("/app/{token}/ask")
    public R<Map<String, Object>> appAsk(@PathVariable String token, @RequestBody Map<String, String> body) {
        limit(token, "ask", 20);
        return R.ok(agentService.ask(token, body.get("question")));
    }

    @PostMapping("/app/{token}/feedback/{logId}")
    public R<Void> appFeedback(@PathVariable String token, @PathVariable Long logId, @RequestParam boolean helpful) {
        agentService.feedback(token, logId, helpful);
        return R.ok();
    }

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @GetMapping("/app/{token}/article/{id}")
    public R<Map<String, Object>> appArticle(@PathVariable String token, @PathVariable Long id) {
        limit(token, "article", 60);
        return R.ok(agentService.article(token, id));
    }

    @RateLimiter(time = 60, count = 600, limitType = LimitType.IP)
    @PostMapping("/app/{token}/checkin")
    public R<Map<String, Object>> appCheckin(@PathVariable String token, @RequestBody Map<String, Object> body) {
        limit(token, "checkin", 30);
        Object score = body.get("score");
        Object done = body.get("done");
        return R.ok(agentService.checkin(token, String.valueOf(body.get("type")),
            score == null || String.valueOf(score).isBlank() ? null : new java.math.BigDecimal(String.valueOf(score)),
            done == null ? null : Boolean.valueOf(String.valueOf(done)), body.get("note") == null ? null : String.valueOf(body.get("note"))));
    }

    @GetMapping("/app/{token}/support")
    public R<java.util.List<Map<String, Object>>> appSupport(@PathVariable String token) {
        return R.ok(agentService.supportContents(token));
    }

    /**
     * 按患者令牌限流：医院 Wi-Fi 下大量患者共用一个出口 IP，不能只按 IP 限流。
     */
    private void limit(String token, String action, int perMinute) {
        long left = org.dromara.common.redis.utils.RedisUtils.rateLimiter("followup:public:" + action + ":" + token,
            org.redisson.api.RateType.OVERALL, perMinute, 60);
        if (left == -1) {
            throw new org.dromara.common.core.exception.ServiceException("操作太频繁，请稍后再试");
        }
    }

    private FuTask find(String token) {
        if (StringUtils.isBlank(token) || token.length() < 16) {
            return null;
        }
        return taskMapper.selectOne(Wrappers.<FuTask>lambdaQuery().eq(FuTask::getAccessToken, token), false);
    }

    private String maskName(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }
        return name.charAt(0) + "*".repeat(Math.max(1, name.length() - 1));
    }
}
