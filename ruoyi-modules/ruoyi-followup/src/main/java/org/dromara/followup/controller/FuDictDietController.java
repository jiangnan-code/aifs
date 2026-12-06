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
import org.dromara.followup.domain.bo.FuDictDietBo;
import org.dromara.followup.domain.vo.FuDictDietVo;
import org.dromara.followup.service.IFuDictDietService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 饮食字典
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/dictDiet")
public class FuDictDietController extends BaseController {

    private final IFuDictDietService dictDietService;

    /**
     * 查询饮食字典列表
     */
    @SaCheckPermission("followup:dictDiet:list")
    @GetMapping("/list")
    public R<PageResult<FuDictDietVo>> list(FuDictDietBo bo, PageQuery pageQuery) {
        return R.ok(dictDietService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出饮食字典列表
     */
    @SaCheckPermission("followup:dictDiet:export")
    @Log(title = "饮食字典", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuDictDietBo bo, HttpServletResponse response) {
        List<FuDictDietVo> list = dictDietService.queryList(bo);
        ExcelBuilder.of(list, FuDictDietVo.class).sheetName("饮食字典").toResponse(response);
    }

    /**
     * 获取饮食字典详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:dictDiet:query")
    @GetMapping("/{id}")
    public R<FuDictDietVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(dictDietService.queryById(id));
    }

    /**
     * 新增饮食字典
     */
    @SaCheckPermission("followup:dictDiet:add")
    @Log(title = "饮食字典", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuDictDietBo bo) {
        return toAjax(dictDietService.insertByBo(bo));
    }

    /**
     * 修改饮食字典
     */
    @SaCheckPermission("followup:dictDiet:edit")
    @Log(title = "饮食字典", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuDictDietBo bo) {
        return toAjax(dictDietService.updateByBo(bo));
    }

    /**
     * 删除饮食字典
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:dictDiet:remove")
    @Log(title = "饮食字典", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(dictDietService.deleteWithValidByIds(List.of(ids), true));
    }
}
