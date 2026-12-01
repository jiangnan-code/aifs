package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuPlanBo;
import org.dromara.followup.domain.vo.FuPlanVo;
import org.dromara.followup.service.IFuPlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 随访计划
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/plan")
public class FuPlanController extends BaseController {

    private final IFuPlanService planService;

    @SaCheckPermission("followup:plan:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanVo>> list(FuPlanBo bo, PageQuery pageQuery) {
        return R.ok(planService.queryPageList(bo, pageQuery));
    }

    /**
     * 下拉选项（全部启用项）
     */
    @SaCheckPermission("followup:plan:list")
    @GetMapping("/options")
    public R<List<FuPlanVo>> options(FuPlanBo bo) {
        bo.setStatus("0");
        return R.ok(planService.queryList(bo));
    }

    @SaCheckPermission("followup:plan:query")
    @GetMapping("/{id}")
    public R<FuPlanVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(planService.queryById(id));
    }

    @SaCheckPermission("followup:plan:add")
    @Log(title = "随访计划", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanBo bo) {
        return toAjax(planService.insertByBo(bo));
    }

    @SaCheckPermission("followup:plan:edit")
    @Log(title = "随访计划", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanBo bo) {
        return toAjax(planService.updateByBo(bo));
    }

    @SaCheckPermission("followup:plan:remove")
    @Log(title = "随访计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(planService.deleteWithValidByIds(List.of(ids)));
    }
}
