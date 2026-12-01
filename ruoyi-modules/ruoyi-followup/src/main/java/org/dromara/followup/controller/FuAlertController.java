package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuAlertBo;
import org.dromara.followup.domain.vo.FuAlertVo;
import org.dromara.followup.service.IFuAlertService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 异常工单
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/alert")
public class FuAlertController extends BaseController {

    private final IFuAlertService alertService;

    @Data
    public static class HandleReq {
        private String handleResult;
    }

    @SaCheckPermission("followup:alert:list")
    @GetMapping("/list")
    public R<PageResult<FuAlertVo>> list(FuAlertBo bo, PageQuery pageQuery) {
        return R.ok(alertService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("followup:alert:list")
    @GetMapping("/{id}")
    public R<FuAlertVo> getInfo(@PathVariable Long id) {
        return R.ok(alertService.queryById(id));
    }

    @SaCheckPermission("followup:alert:handle")
    @Log(title = "异常工单认领", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/claim")
    public R<Void> claim(@PathVariable Long id) {
        return toAjax(alertService.claim(id, currentName()));
    }

    @SaCheckPermission("followup:alert:handle")
    @Log(title = "异常工单处置", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/handle")
    public R<Void> handle(@PathVariable Long id, @RequestBody HandleReq req) {
        return toAjax(alertService.handle(id, currentName(), req.getHandleResult()));
    }

    private String currentName() {
        return LoginHelper.getLoginUser() == null ? null : LoginHelper.getLoginUser().getNickname();
    }
}
