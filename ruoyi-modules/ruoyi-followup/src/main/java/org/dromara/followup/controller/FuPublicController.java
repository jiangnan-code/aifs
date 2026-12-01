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

    @RateLimiter(time = 60, count = 30, limitType = LimitType.IP)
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

    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    @PostMapping("/form/{token}")
    public R<Map<String, Object>> submit(@PathVariable String token, @RequestBody Map<String, Object> values) {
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
    @RateLimiter(time = 60, count = 30, limitType = LimitType.IP)
    @GetMapping("/edu/{token}")
    public R<Map<String, Object>> education(@PathVariable String token) {
        return R.ok(educationService.read(token));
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
