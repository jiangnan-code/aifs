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
import org.dromara.followup.domain.bo.FuPlanExerciseBo;
import org.dromara.followup.domain.vo.FuPlanExerciseVo;
import org.dromara.followup.service.IFuPlanExerciseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运动方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/planExercise")
public class FuPlanExerciseController extends BaseController {

    private final IFuPlanExerciseService planExerciseService;

    /**
     * 查询运动方案列表
     */
    @SaCheckPermission("followup:planExercise:list")
    @GetMapping("/list")
    public R<PageResult<FuPlanExerciseVo>> list(FuPlanExerciseBo bo, PageQuery pageQuery) {
        return R.ok(planExerciseService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出运动方案列表
     */
    @SaCheckPermission("followup:planExercise:export")
    @Log(title = "运动方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPlanExerciseBo bo, HttpServletResponse response) {
        List<FuPlanExerciseVo> list = planExerciseService.queryList(bo);
        ExcelBuilder.of(list, FuPlanExerciseVo.class).sheetName("运动方案").toResponse(response);
    }

    /**
     * 获取运动方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:planExercise:query")
    @GetMapping("/{id}")
    public R<FuPlanExerciseVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(planExerciseService.queryById(id));
    }

    /**
     * 新增运动方案
     */
    @SaCheckPermission("followup:planExercise:add")
    @Log(title = "运动方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPlanExerciseBo bo) {
        return toAjax(planExerciseService.insertByBo(bo));
    }

    /**
     * 修改运动方案
     */
    @SaCheckPermission("followup:planExercise:edit")
    @Log(title = "运动方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPlanExerciseBo bo) {
        return toAjax(planExerciseService.updateByBo(bo));
    }

    /**
     * 删除运动方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:planExercise:remove")
    @Log(title = "运动方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(planExerciseService.deleteWithValidByIds(List.of(ids), true));
    }
}
