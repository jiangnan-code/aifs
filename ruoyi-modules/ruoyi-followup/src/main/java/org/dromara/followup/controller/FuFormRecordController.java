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
import org.dromara.followup.domain.bo.FuFormRecordBo;
import org.dromara.followup.domain.vo.FuFormRecordVo;
import org.dromara.followup.service.IFuFormRecordService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 表单填写记录
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/formRecord")
public class FuFormRecordController extends BaseController {

    private final IFuFormRecordService formRecordService;

    /**
     * 查询表单填写记录列表
     */
    @SaCheckPermission("followup:formRecord:list")
    @GetMapping("/list")
    public R<PageResult<FuFormRecordVo>> list(FuFormRecordBo bo, PageQuery pageQuery) {
        return R.ok(formRecordService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出表单填写记录列表
     */
    @SaCheckPermission("followup:formRecord:export")
    @Log(title = "表单填写记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuFormRecordBo bo, HttpServletResponse response) {
        List<FuFormRecordVo> list = formRecordService.queryList(bo);
        ExcelBuilder.of(list, FuFormRecordVo.class).sheetName("表单填写记录").toResponse(response);
    }

    /**
     * 获取表单填写记录详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:formRecord:query")
    @GetMapping("/{id}")
    public R<FuFormRecordVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(formRecordService.queryById(id));
    }

    /**
     * 新增表单填写记录
     */
    @SaCheckPermission("followup:formRecord:add")
    @Log(title = "表单填写记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuFormRecordBo bo) {
        return toAjax(formRecordService.insertByBo(bo));
    }

    /**
     * 修改表单填写记录
     */
    @SaCheckPermission("followup:formRecord:edit")
    @Log(title = "表单填写记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuFormRecordBo bo) {
        return toAjax(formRecordService.updateByBo(bo));
    }

    /**
     * 删除表单填写记录
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:formRecord:remove")
    @Log(title = "表单填写记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(formRecordService.deleteWithValidByIds(List.of(ids), true));
    }
}
