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
import org.dromara.followup.domain.bo.FuDictDrugBo;
import org.dromara.followup.domain.vo.FuDictDrugVo;
import org.dromara.followup.service.IFuDictDrugService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用药字典
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/dictDrug")
public class FuDictDrugController extends BaseController {

    private final IFuDictDrugService dictDrugService;

    /**
     * 查询用药字典列表
     */
    @SaCheckPermission("followup:dictDrug:list")
    @GetMapping("/list")
    public R<PageResult<FuDictDrugVo>> list(FuDictDrugBo bo, PageQuery pageQuery) {
        return R.ok(dictDrugService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出用药字典列表
     */
    @SaCheckPermission("followup:dictDrug:export")
    @Log(title = "用药字典", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuDictDrugBo bo, HttpServletResponse response) {
        List<FuDictDrugVo> list = dictDrugService.queryList(bo);
        ExcelBuilder.of(list, FuDictDrugVo.class).sheetName("用药字典").toResponse(response);
    }

    /**
     * 获取用药字典详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:dictDrug:query")
    @GetMapping("/{id}")
    public R<FuDictDrugVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(dictDrugService.queryById(id));
    }

    /**
     * 新增用药字典
     */
    @SaCheckPermission("followup:dictDrug:add")
    @Log(title = "用药字典", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuDictDrugBo bo) {
        return toAjax(dictDrugService.insertByBo(bo));
    }

    /**
     * 修改用药字典
     */
    @SaCheckPermission("followup:dictDrug:edit")
    @Log(title = "用药字典", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuDictDrugBo bo) {
        return toAjax(dictDrugService.updateByBo(bo));
    }

    /**
     * 删除用药字典
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:dictDrug:remove")
    @Log(title = "用药字典", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(dictDrugService.deleteWithValidByIds(List.of(ids), true));
    }
}
