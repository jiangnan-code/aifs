package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuTaskBo;
import org.dromara.followup.domain.dto.TurnResult;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.domain.vo.FuTaskVo;
import org.dromara.followup.engine.DialogueEngine;
import org.dromara.followup.engine.FollowupDispatcher;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.engine.MessageSender;
import org.dromara.followup.service.IFuTaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 随访任务
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/task")
public class FuTaskController extends BaseController {

    private final IFuTaskService taskService;
    private final DialogueEngine dialogueEngine;
    private final FollowupDispatcher dispatcher;
    private final MessageSender messageSender;

    @SaCheckPermission("followup:task:list")
    @GetMapping("/list")
    public R<PageResult<FuTaskVo>> list(FuTaskBo bo, PageQuery pageQuery) {
        return R.ok(taskService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("followup:task:query")
    @GetMapping("/{id}")
    public R<FuTaskVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(taskService.queryById(id));
    }

    /**
     * 任务的随访记录
     */
    @SaCheckPermission("followup:task:query")
    @GetMapping("/{id}/records")
    public R<List<FuRecordVo>> records(@PathVariable Long id) {
        return R.ok(taskService.records(id));
    }

    /**
     * 患者自填链接（护士可复制后通过企业微信等发送）
     */
    @SaCheckPermission("followup:task:query")
    @GetMapping("/{id}/link")
    public R<String> link(@PathVariable Long id) {
        FuTaskVo t = taskService.queryById(id);
        return R.ok("ok", t == null ? null : messageSender.formLink(toTask(t)));
    }

    @SaCheckPermission("followup:task:add")
    @Log(title = "随访任务", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuTaskBo bo) {
        return toAjax(taskService.insertByBo(bo));
    }

    /**
     * 改期 / 改通道
     */
    @SaCheckPermission("followup:task:edit")
    @Log(title = "随访任务改期", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@RequestBody FuTaskBo bo) {
        return toAjax(taskService.updateByBo(bo));
    }

    @SaCheckPermission("followup:task:edit")
    @Log(title = "随访任务取消", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel/{ids}")
    public R<Void> cancel(@NotEmpty @PathVariable Long[] ids, @RequestParam(required = false) String reason) {
        return toAjax(taskService.cancel(List.of(ids), reason));
    }

    /**
     * 发送患者自填问卷短信
     */
    @SaCheckPermission("followup:task:edit")
    @Log(title = "随访短信", businessType = BusinessType.OTHER)
    @PostMapping("/{id}/sms")
    public R<Void> sms(@PathVariable Long id) {
        taskService.sendFormSms(id);
        return R.ok();
    }

    /**
     * 人工回访录入（电话补访后护士填写结构化结果）
     */
    @SaCheckPermission("followup:task:edit")
    @Log(title = "人工回访录入", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping("/{id}/manual")
    public R<TurnResult> manual(@PathVariable Long id, @RequestBody Map<String, Object> values) {
        String operator = LoginHelper.getLoginUser() == null ? null : LoginHelper.getLoginUser().getNickname();
        return R.ok(dialogueEngine.submit(id, values, FuConstants.CH_MANUAL, operator));
    }

    /**
     * 立即派发到期任务（不等待调度周期）
     */
    @SaCheckPermission("followup:task:edit")
    @Log(title = "随访立即派发", businessType = BusinessType.OTHER)
    @PostMapping("/dispatch")
    public R<Integer> dispatch() {
        int n = dispatcher.dispatchDue();
        return R.ok("已派发 " + n + " 个任务", n);
    }

    private org.dromara.followup.domain.FuTask toTask(FuTaskVo vo) {
        org.dromara.followup.domain.FuTask t = new org.dromara.followup.domain.FuTask();
        t.setId(vo.getId());
        t.setAccessToken(vo.getAccessToken());
        return t;
    }
}
