package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.domain.dto.GroupTreeNode;
import org.dromara.followup.domain.dto.HealthSchemeVo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.service.IFuSchemeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目组别与健康方案组合
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/scheme")
public class FuSchemeController extends BaseController {

    private final IFuSchemeService schemeService;

    /**
     * 访视树：项目组别 -> 随访/宣教/用药/运动/饮食方案
     */
    @SaCheckPermission("followup:projectGroup:list")
    @GetMapping("/tree")
    public R<List<GroupTreeNode>> tree(@RequestParam Long projectId) {
        return R.ok(schemeService.groupTree(projectId));
    }

    /**
     * 健康方案只读查看（本项目所有组别）
     */
    @SaCheckPermission("followup:projectGroup:list")
    @GetMapping("/health")
    public R<List<HealthSchemeVo>> health(@RequestParam Long projectId, @RequestParam(required = false) Long groupId) {
        return R.ok(schemeService.healthSchemes(projectId, groupId, false));
    }

    /**
     * 随访方案收集表单
     */
    @SaCheckPermission("followup:planFollowup:query")
    @GetMapping("/followupForms/{planId}")
    public R<List<FuFormVo>> followupForms(@PathVariable("planId") Long planId) {
        return R.ok(schemeService.followupForms(planId));
    }

    /**
     * 随访方案收集表单候选（本项目表单库）
     */
    @SaCheckPermission("followup:planFollowup:edit")
    @GetMapping("/followupForms/{planId}/candidates")
    public R<List<CandidateVo>> followupFormCandidates(@PathVariable("planId") Long planId) {
        return R.ok(schemeService.followupFormCandidates(planId));
    }

    /**
     * 设置随访方案收集表单（从本项目的表单库中批量选择）
     */
    @SaCheckPermission("followup:planFollowup:edit")
    @Log(title = "随访方案收集表单", businessType = BusinessType.UPDATE)
    @PutMapping("/followupForms/{planId}")
    public R<Void> saveFollowupForms(@PathVariable("planId") Long planId, @RequestBody List<Long> formIds) {
        schemeService.saveFollowupForms(planId, formIds);
        return R.ok();
    }

    /**
     * 从平台的用药/运动/饮食字典批量增加方案项
     *
     * @param dictType drug/exercise/diet
     */
    @SaCheckPermission("followup:projectGroup:edit")
    @Log(title = "健康方案字典批量添加", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/batchFromDict/{dictType}")
    public R<Integer> batchFromDict(@PathVariable("dictType") String dictType, @Validated @RequestBody BatchSelectBo bo) {
        return R.ok(schemeService.batchFromDict(dictType, bo));
    }
}
