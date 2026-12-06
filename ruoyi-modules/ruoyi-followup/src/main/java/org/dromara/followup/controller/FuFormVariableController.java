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
import org.dromara.followup.domain.bo.FuFormVariableBo;
import org.dromara.followup.domain.vo.FuFormVariableImportVo;
import org.dromara.followup.domain.vo.FuFormVariableVo;
import org.dromara.common.excel.core.ExcelResult;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.dromara.followup.service.IFuFormVariableService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 表单变量
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/formVariable")
public class FuFormVariableController extends BaseController {

    private final IFuFormVariableService formVariableService;

    /**
     * 查询表单变量列表
     */
    @SaCheckPermission("followup:formVariable:list")
    @GetMapping("/list")
    public R<PageResult<FuFormVariableVo>> list(FuFormVariableBo bo, PageQuery pageQuery) {
        return R.ok(formVariableService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出表单变量列表
     */
    @SaCheckPermission("followup:formVariable:export")
    @Log(title = "表单变量", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuFormVariableBo bo, HttpServletResponse response) {
        List<FuFormVariableVo> list = formVariableService.queryList(bo);
        ExcelBuilder.of(list, FuFormVariableVo.class).sheetName("表单变量").toResponse(response);
    }

    /**
     * 获取表单变量详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:formVariable:query")
    @GetMapping("/{id}")
    public R<FuFormVariableVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(formVariableService.queryById(id));
    }

    /**
     * 新增表单变量
     */
    @SaCheckPermission("followup:formVariable:add")
    @Log(title = "表单变量", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuFormVariableBo bo) {
        return toAjax(formVariableService.insertByBo(bo));
    }

    /**
     * 修改表单变量
     */
    @SaCheckPermission("followup:formVariable:edit")
    @Log(title = "表单变量", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuFormVariableBo bo) {
        return toAjax(formVariableService.updateByBo(bo));
    }

    /**
     * 删除表单变量
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:formVariable:remove")
    @Log(title = "表单变量", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(formVariableService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 导入表单变量明细（Excel）
     *
     * @param formId 表单ID
     * @param file   导入文件
     */
    @SaCheckPermission("followup:formVariable:import")
    @Log(title = "表单变量", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Integer> importData(@RequestParam("formId") Long formId, @RequestPart("file") MultipartFile file) throws Exception {
        ExcelResult<FuFormVariableImportVo> result = ExcelBuilder.read(file.getInputStream(), FuFormVariableImportVo.class)
            .validate(true)
            .doRead();
        return R.ok(result.getAnalysis(), formVariableService.importVariables(formId, result.getList()));
    }

    /**
     * 下载变量明细导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelBuilder.of(new java.util.ArrayList<>(), FuFormVariableImportVo.class).sheetName("表单变量").toResponse(response);
    }

    /**
     * 查询表单全部变量
     *
     * @param formId 表单ID
     */
    @SaCheckPermission("followup:formVariable:list")
    @GetMapping("/all/{formId}")
    public R<List<FuFormVariableVo>> all(@PathVariable("formId") Long formId) {
        return R.ok(formVariableService.listByForm(formId));
    }
}
