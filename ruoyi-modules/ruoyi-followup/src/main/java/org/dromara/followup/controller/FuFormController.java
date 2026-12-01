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
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.service.IFuFormService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 随访表单
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/form")
public class FuFormController extends BaseController {

    private final IFuFormService formService;

    @SaCheckPermission("followup:form:list")
    @GetMapping("/list")
    public R<PageResult<FuFormVo>> list(FuFormBo bo, PageQuery pageQuery) {
        return R.ok(formService.queryPageList(bo, pageQuery));
    }

    /**
     * 下拉选项（全部启用项）
     */
    @SaCheckPermission("followup:form:list")
    @GetMapping("/options")
    public R<List<FuFormVo>> options(FuFormBo bo) {
        bo.setStatus("0");
        return R.ok(formService.queryList(bo));
    }

    @SaCheckPermission("followup:form:query")
    @GetMapping("/{id}")
    public R<FuFormVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(formService.queryById(id));
    }

    @SaCheckPermission("followup:form:add")
    @Log(title = "随访表单", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuFormBo bo) {
        return toAjax(formService.insertByBo(bo));
    }

    @SaCheckPermission("followup:form:edit")
    @Log(title = "随访表单", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuFormBo bo) {
        return toAjax(formService.updateByBo(bo));
    }

    @SaCheckPermission("followup:form:remove")
    @Log(title = "随访表单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(formService.deleteWithValidByIds(List.of(ids)));
    }
}
