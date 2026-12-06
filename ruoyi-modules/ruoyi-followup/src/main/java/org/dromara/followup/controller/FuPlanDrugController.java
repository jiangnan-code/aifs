package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuPlanDrugBo;
import org.dromara.followup.domain.vo.FuPlanDrugVo;
import org.dromara.followup.service.IFuPlanDrugService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用药方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/planDrug")
public class FuPlanDrugController extends BaseController {

    private final IFuPlanDrugService planDrugService;

    /**
     * 查询用药方案列表
     */
    @SaCheckPermission("followup:planDrug:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanDrugVo>> list(FuPlanDrugBo bo, PageQuery pageQuery) {
        return R.ok(planDrugService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出用药方案列表
     */
    @SaCheckPermission("followup:planDrug:export")
    @Log(title = "用药方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPlanDrugBo bo, HttpServletResponse response) {
        List<FuPlanDrugVo> list = planDrugService.queryList(bo);
        ExcelBuilder.of(list, FuPlanDrugVo.class).sheetName("用药方案").toResponse(response);
    }

    /**
     * 获取用药方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:planDrug:query")
    @GetMapping("/{id}")
    public R<FuPlanDrugVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(planDrugService.queryById(id));
    }

    /**
     * 新增用药方案
     */
    @SaCheckPermission("followup:planDrug:add")
    @Log(title = "用药方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanDrugBo bo) {
        return toAjax(planDrugService.insertByBo(bo));
    }

    /**
     * 修改用药方案
     */
    @SaCheckPermission("followup:planDrug:edit")
    @Log(title = "用药方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanDrugBo bo) {
        return toAjax(planDrugService.updateByBo(bo));
    }

    /**
     * 删除用药方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:planDrug:remove")
    @Log(title = "用药方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(planDrugService.deleteWithValidByIds(List.of(ids), true));
    }
}
