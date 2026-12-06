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
import org.dromara.followup.domain.bo.FuVisitRecordBo;
import org.dromara.followup.domain.vo.FuVisitRecordVo;
import org.dromara.followup.service.IFuVisitRecordService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 就诊记录
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/visitRecord")
public class FuVisitRecordController extends BaseController {

    private final IFuVisitRecordService visitRecordService;

    /**
     * 查询就诊记录列表
     */
    @SaCheckPermission("followup:visitRecord:list")
    @GetMapping("/list")
    public R<PageResult<FuVisitRecordVo>> list(FuVisitRecordBo bo, PageQuery pageQuery) {
        return R.ok(visitRecordService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出就诊记录列表
     */
    @SaCheckPermission("followup:visitRecord:export")
    @Log(title = "就诊记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuVisitRecordBo bo, HttpServletResponse response) {
        List<FuVisitRecordVo> list = visitRecordService.queryList(bo);
        ExcelBuilder.of(list, FuVisitRecordVo.class).sheetName("就诊记录").toResponse(response);
    }

    /**
     * 获取就诊记录详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:visitRecord:query")
    @GetMapping("/{id}")
    public R<FuVisitRecordVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(visitRecordService.queryById(id));
    }

    /**
     * 新增就诊记录
     */
    @SaCheckPermission("followup:visitRecord:add")
    @Log(title = "就诊记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuVisitRecordBo bo) {
        return toAjax(visitRecordService.insertByBo(bo));
    }

    /**
     * 修改就诊记录
     */
    @SaCheckPermission("followup:visitRecord:edit")
    @Log(title = "就诊记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuVisitRecordBo bo) {
        return toAjax(visitRecordService.updateByBo(bo));
    }

    /**
     * 删除就诊记录
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:visitRecord:remove")
    @Log(title = "就诊记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(visitRecordService.deleteWithValidByIds(List.of(ids), true));
    }
}
