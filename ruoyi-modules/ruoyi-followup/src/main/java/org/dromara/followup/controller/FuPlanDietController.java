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
import org.dromara.followup.domain.bo.FuPlanDietBo;
import org.dromara.followup.domain.vo.FuPlanDietVo;
import org.dromara.followup.service.IFuPlanDietService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 饮食方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/planDiet")
public class FuPlanDietController extends BaseController {

    private final IFuPlanDietService planDietService;

    /**
     * 查询饮食方案列表
     */
    @SaCheckPermission("followup:planDiet:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanDietVo>> list(FuPlanDietBo bo, PageQuery pageQuery) {
        return R.ok(planDietService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出饮食方案列表
     */
    @SaCheckPermission("followup:planDiet:export")
    @Log(title = "饮食方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPlanDietBo bo, HttpServletResponse response) {
        List<FuPlanDietVo> list = planDietService.queryList(bo);
        ExcelBuilder.of(list, FuPlanDietVo.class).sheetName("饮食方案").toResponse(response);
    }

    /**
     * 获取饮食方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:planDiet:query")
    @GetMapping("/{id}")
    public R<FuPlanDietVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(planDietService.queryById(id));
    }

    /**
     * 新增饮食方案
     */
    @SaCheckPermission("followup:planDiet:add")
    @Log(title = "饮食方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanDietBo bo) {
        return toAjax(planDietService.insertByBo(bo));
    }

    /**
     * 修改饮食方案
     */
    @SaCheckPermission("followup:planDiet:edit")
    @Log(title = "饮食方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanDietBo bo) {
        return toAjax(planDietService.updateByBo(bo));
    }

    /**
     * 删除饮食方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:planDiet:remove")
    @Log(title = "饮食方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(planDietService.deleteWithValidByIds(List.of(ids), true));
    }
}
