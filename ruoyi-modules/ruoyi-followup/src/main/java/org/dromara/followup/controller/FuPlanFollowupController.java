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
import org.dromara.followup.domain.bo.FuPlanFollowupBo;
import org.dromara.followup.domain.vo.FuPlanFollowupVo;
import org.dromara.followup.service.IFuPlanFollowupService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 随访方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/planFollowup")
public class FuPlanFollowupController extends BaseController {

    private final IFuPlanFollowupService planFollowupService;

    /**
     * 查询随访方案列表
     */
    @SaCheckPermission("followup:planFollowup:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanFollowupVo>> list(FuPlanFollowupBo bo, PageQuery pageQuery) {
        return R.ok(planFollowupService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出随访方案列表
     */
    @SaCheckPermission("followup:planFollowup:export")
    @Log(title = "随访方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPlanFollowupBo bo, HttpServletResponse response) {
        List<FuPlanFollowupVo> list = planFollowupService.queryList(bo);
        ExcelBuilder.of(list, FuPlanFollowupVo.class).sheetName("随访方案").toResponse(response);
    }

    /**
     * 获取随访方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:planFollowup:query")
    @GetMapping("/{id}")
    public R<FuPlanFollowupVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(planFollowupService.queryById(id));
    }

    /**
     * 新增随访方案
     */
    @SaCheckPermission("followup:planFollowup:add")
    @Log(title = "随访方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanFollowupBo bo) {
        return toAjax(planFollowupService.insertByBo(bo));
    }

    /**
     * 修改随访方案
     */
    @SaCheckPermission("followup:planFollowup:edit")
    @Log(title = "随访方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanFollowupBo bo) {
        return toAjax(planFollowupService.updateByBo(bo));
    }

    /**
     * 删除随访方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:planFollowup:remove")
    @Log(title = "随访方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(planFollowupService.deleteWithValidByIds(List.of(ids), true));
    }
}
