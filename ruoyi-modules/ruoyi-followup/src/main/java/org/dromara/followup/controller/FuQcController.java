package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.FuQc;
import org.dromara.followup.domain.vo.FuQcVo;
import org.dromara.followup.service.FuQcService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 随访质控抽检
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/qc")
public class FuQcController extends BaseController {

    private final FuQcService qcService;

    @SaCheckPermission("followup:qc:list")
    @GetMapping("/list")
    public R<PageResult<FuQcVo>> list(@RequestParam(required = false) String status, PageQuery pageQuery) {
        return R.ok(qcService.page(status, pageQuery));
    }

    @SaCheckPermission("followup:qc:list")
    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        return R.ok(qcService.stats());
    }

    @SaCheckPermission("followup:qc:review")
    @Log(title = "质控抽样", businessType = BusinessType.INSERT)
    @PostMapping("/sample")
    public R<Integer> sample(@RequestParam(defaultValue = "20") int size, @RequestParam(defaultValue = "30") int days) {
        int n = qcService.sample(Math.min(size, 200), days);
        return R.ok("已抽取 " + n + " 条", n);
    }

    @SaCheckPermission("followup:qc:review")
    @Log(title = "质控复核", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}")
    public R<FuQc> review(@PathVariable Long id, @RequestBody FuQcService.ReviewReq req) {
        String name = LoginHelper.getLoginUser() == null ? null : LoginHelper.getLoginUser().getNickname();
        return R.ok(qcService.review(id, req, name));
    }
}
