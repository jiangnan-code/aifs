package org.dromara.followup.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.dto.TurnResult;
import org.dromara.followup.engine.DialogueEngine;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuTaskMapper;
import org.dromara.followup.service.IFuPatientService;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 开放接口（X-Api-Key 鉴权）：
 * <ul>
 *     <li>HIS / 集成平台推送出院患者；</li>
 *     <li>语音呼叫平台回调：接通 → start，每句 ASR 文本 → turn，呼叫结果 → status。</li>
 * </ul>
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/open")
public class FuOpenController {

    private final FollowupProperties properties;
    private final IFuPatientService patientService;
    private final DialogueEngine dialogueEngine;
    private final FuTaskMapper taskMapper;
    private final org.dromara.followup.service.FuFhirService fhirService;

    @Data
    public static class TurnReq {
        private Long recordId;
        private String text;
    }

    @Data
    public static class StatusReq {
        private Long taskId;
        /** NO_ANSWER / BUSY / FAILED / REJECTED / EMPTY_NUMBER */
        private String result;
        private String audioUrl;
        private Integer durationSec;
    }

    @PostMapping("/patient/discharge")
    public R<Map<String, Integer>> discharge(HttpServletRequest request, @RequestBody List<FuPatientBo> list) {
        auth(request);
        return R.ok(patientService.sync(list));
    }

    @PostMapping("/call/start/{taskId}")
    public R<TurnResult> start(HttpServletRequest request, @PathVariable Long taskId) {
        auth(request);
        return R.ok(dialogueEngine.start(taskId, FuConstants.CH_AI_CALL));
    }

    @PostMapping("/call/turn")
    public R<TurnResult> turn(HttpServletRequest request, @RequestBody TurnReq req) {
        auth(request);
        return R.ok(dialogueEngine.reply(req.getRecordId(), req.getText()));
    }

    /**
     * 未接通类呼叫结果回调：累计次数并安排重拨。
     */
    @PostMapping("/call/status")
    public R<Void> status(HttpServletRequest request, @RequestBody StatusReq req) {
        auth(request);
        FuTask task = taskMapper.selectById(req.getTaskId());
        if (task == null || !FuConstants.TASK_OPEN.contains(task.getStatus())) {
            return R.ok();
        }
        task.setAttempts((task.getAttempts() == null ? 0 : task.getAttempts()) + 1);
        task.setStatus(FuConstants.TASK_NO_ANSWER);
        task.setRemark("呼叫结果：" + req.getResult());
        // 空号 / 停机：不再重拨，直接走短信兜底
        int minutes = "EMPTY_NUMBER".equals(req.getResult()) ? 0 : properties.getScheduler().getRetryMinutes();
        if ("EMPTY_NUMBER".equals(req.getResult())) {
            task.setAttempts(properties.getScheduler().getMaxAttempts());
        }
        task.setNextRetryTime(LocalDateTime.now().plusMinutes(minutes));
        taskMapper.updateById(task);
        return R.ok();
    }

    /**
     * 专病库 / CDR 拉取 FHIR Bundle（机器对机器，X-Api-Key）
     */
    @GetMapping(value = "/fhir/Bundle", produces = {"application/fhir+json", "application/json"})
    public Map<String, Object> fhirBundle(HttpServletRequest request, @RequestParam Long planId) {
        auth(request);
        return fhirService.bundle(planId, false);
    }

    private void auth(HttpServletRequest request) {
        String key = properties.getOpen().getApiKey();
        if (StringUtils.isBlank(key)) {
            throw new ServiceException("开放接口未启用", 403);
        }
        String given = StringUtils.defaultString(request.getHeader("X-Api-Key"));
        if (!MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), given.getBytes(StandardCharsets.UTF_8))) {
            throw new ServiceException("无效的 API Key", 401);
        }
    }
}
