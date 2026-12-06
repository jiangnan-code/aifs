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
import org.dromara.followup.domain.bo.FuDictExerciseBo;
import org.dromara.followup.domain.vo.FuDictExerciseVo;
import org.dromara.followup.service.IFuDictExerciseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运动字典
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/dictExercise")
public class FuDictExerciseController extends BaseController {

    private final IFuDictExerciseService dictExerciseService;

    /**
     * 查询运动字典列表
     */
    @SaCheckPermission("followup:dictExercise:list")
    @GetMapping("/list")
    public R<PageResult<FuDictExerciseVo>> list(FuDictExerciseBo bo, PageQuery pageQuery) {
        return R.ok(dictExerciseService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出运动字典列表
     */
    @SaCheckPermission("followup:dictExercise:export")
    @Log(title = "运动字典", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuDictExerciseBo bo, HttpServletResponse response) {
        List<FuDictExerciseVo> list = dictExerciseService.queryList(bo);
        ExcelBuilder.of(list, FuDictExerciseVo.class).sheetName("运动字典").toResponse(response);
    }

    /**
     * 获取运动字典详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:dictExercise:query")
    @GetMapping("/{id}")
    public R<FuDictExerciseVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(dictExerciseService.queryById(id));
    }

    /**
     * 新增运动字典
     */
    @SaCheckPermission("followup:dictExercise:add")
    @Log(title = "运动字典", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuDictExerciseBo bo) {
        return toAjax(dictExerciseService.insertByBo(bo));
    }

    /**
     * 修改运动字典
     */
    @SaCheckPermission("followup:dictExercise:edit")
    @Log(title = "运动字典", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuDictExerciseBo bo) {
        return toAjax(dictExerciseService.updateByBo(bo));
    }

    /**
     * 删除运动字典
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:dictExercise:remove")
    @Log(title = "运动字典", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(dictExerciseService.deleteWithValidByIds(List.of(ids), true));
    }
}
