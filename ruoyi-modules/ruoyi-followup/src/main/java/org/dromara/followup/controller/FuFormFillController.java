package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.dto.FormFillBo;
import org.dromara.followup.domain.dto.TaskFormDetailVo;
import org.dromara.followup.service.IFuFormFillService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 随访任务执行（医生 PC 端填写表单）
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/taskFill")
public class FuFormFillController extends BaseController {

    private final IFuFormFillService formFillService;

    /**
     * 任务填写详情（表单定义 + 已填数据）
     */
    @SaCheckPermission("followup:followupTask:query")
    @GetMapping("/{taskId}")
    public R<TaskFormDetailVo> detail(@PathVariable("taskId") Long taskId) {
        return R.ok(formFillService.taskDetail(taskId, false));
    }

    /**
     * 保存（submit=false）或提交（submit=true）单张表单
     */
    @SaCheckPermission("followup:followupTask:edit")
    @Log(title = "随访表单填写", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/save")
    public R<Long> save(@Validated @RequestBody FormFillBo bo) {
        return R.ok(formFillService.save(bo, false));
    }

    /**
     * 提交整个随访任务：待执行 -> 已执行
     */
    @SaCheckPermission("followup:followupTask:edit")
    @Log(title = "随访任务提交", businessType = BusinessType.UPDATE)
    @PutMapping("/complete/{taskId}")
    public R<Void> complete(@PathVariable("taskId") Long taskId) {
        formFillService.completeTask(taskId, false);
        return R.ok();
    }

    /**
     * 患者随访统计：随访次数、患者填写次数、有效表单数
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/stats/{patientId}")
    public R<Map<String, Long>> stats(@PathVariable("patientId") Long patientId) {
        return R.ok(formFillService.patientStats(patientId));
    }
}
