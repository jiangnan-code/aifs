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
import org.dromara.followup.domain.bo.FuPlanEducationBo;
import org.dromara.followup.domain.vo.FuPlanEducationVo;
import org.dromara.followup.service.IFuPlanEducationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宣教方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/planEducation")
public class FuPlanEducationController extends BaseController {

    private final IFuPlanEducationService planEducationService;

    /**
     * 查询宣教方案列表
     */
    @SaCheckPermission("followup:planEducation:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanEducationVo>> list(FuPlanEducationBo bo, PageQuery pageQuery) {
        return R.ok(planEducationService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出宣教方案列表
     */
    @SaCheckPermission("followup:planEducation:export")
    @Log(title = "宣教方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPlanEducationBo bo, HttpServletResponse response) {
        List<FuPlanEducationVo> list = planEducationService.queryList(bo);
        ExcelBuilder.of(list, FuPlanEducationVo.class).sheetName("宣教方案").toResponse(response);
    }

    /**
     * 获取宣教方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:planEducation:query")
    @GetMapping("/{id}")
    public R<FuPlanEducationVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(planEducationService.queryById(id));
    }

    /**
     * 新增宣教方案
     */
    @SaCheckPermission("followup:planEducation:add")
    @Log(title = "宣教方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanEducationBo bo) {
        return toAjax(planEducationService.insertByBo(bo));
    }

    /**
     * 修改宣教方案
     */
    @SaCheckPermission("followup:planEducation:edit")
    @Log(title = "宣教方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanEducationBo bo) {
        return toAjax(planEducationService.updateByBo(bo));
    }

    /**
     * 删除宣教方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:planEducation:remove")
    @Log(title = "宣教方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(planEducationService.deleteWithValidByIds(List.of(ids), true));
    }
}
