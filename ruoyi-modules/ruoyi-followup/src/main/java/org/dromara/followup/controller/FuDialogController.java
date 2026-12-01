package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.dto.TurnResult;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.engine.DialogueEngine;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.engine.LlmClient;
import org.dromara.followup.service.IFuTaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AI 对话调试台：话术上线前模拟患者对话，验证跳题、抽取、预警是否符合预期。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/dialog")
public class FuDialogController extends BaseController {

    private final DialogueEngine dialogueEngine;
    private final IFuTaskService taskService;
    private final LlmClient llmClient;

    @Data
    public static class SimulateReq {
        private Long formId;
        private String patientName;
        private String deptName;
    }

    @Data
    public static class ReplyReq {
        private Long recordId;
        private String text;
    }

    @SaCheckPermission("followup:dialog:use")
    @GetMapping("/status")
    public R<Map<String, Object>> status() {
        return R.ok(Map.of("llm", llmClient.available()));
    }

    @SaCheckPermission("followup:dialog:use")
    @PostMapping("/simulate")
    public R<TurnResult> simulate(@RequestBody SimulateReq req) {
        return R.ok(dialogueEngine.simulate(req.getFormId(), req.getPatientName(), req.getDeptName()));
    }

    /**
     * 以真实任务发起一次网页端对话（如护士代患者在线完成随访），结果计入任务
     */
    @SaCheckPermission("followup:task:edit")
    @PostMapping("/start/{taskId}")
    public R<TurnResult> start(@PathVariable Long taskId) {
        return R.ok(dialogueEngine.start(taskId, FuConstants.CH_AI_CALL));
    }

    @SaCheckPermission("followup:dialog:use")
    @PostMapping("/reply")
    public R<TurnResult> reply(@RequestBody ReplyReq req) {
        return R.ok(dialogueEngine.reply(req.getRecordId(), req.getText()));
    }

    @SaCheckPermission("followup:task:query")
    @GetMapping("/record/{id}")
    public R<FuRecordVo> record(@PathVariable Long id) {
        return R.ok(taskService.recordById(id));
    }
}
