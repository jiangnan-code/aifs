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
import org.dromara.followup.domain.bo.FuAlertRecordBo;
import org.dromara.followup.domain.vo.FuAlertRecordVo;
import org.dromara.followup.service.IFuAlertRecordService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警记录
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/alertRecord")
public class FuAlertRecordController extends BaseController {

    private final IFuAlertRecordService alertRecordService;

    /**
     * 查询预警记录列表
     */
    @SaCheckPermission("followup:alertRecord:list")
    @GetMapping("/list")
    public R<PageResult<FuAlertRecordVo>> list(FuAlertRecordBo bo, PageQuery pageQuery) {
        return R.ok(alertRecordService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出预警记录列表
     */
    @SaCheckPermission("followup:alertRecord:export")
    @Log(title = "预警记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuAlertRecordBo bo, HttpServletResponse response) {
        List<FuAlertRecordVo> list = alertRecordService.queryList(bo);
        ExcelBuilder.of(list, FuAlertRecordVo.class).sheetName("预警记录").toResponse(response);
    }

    /**
     * 获取预警记录详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:alertRecord:query")
    @GetMapping("/{id}")
    public R<FuAlertRecordVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(alertRecordService.queryById(id));
    }

    /**
     * 新增预警记录
     */
    @SaCheckPermission("followup:alertRecord:add")
    @Log(title = "预警记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuAlertRecordBo bo) {
        return toAjax(alertRecordService.insertByBo(bo));
    }

    /**
     * 修改预警记录
     */
    @SaCheckPermission("followup:alertRecord:edit")
    @Log(title = "预警记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuAlertRecordBo bo) {
        return toAjax(alertRecordService.updateByBo(bo));
    }

    /**
     * 删除预警记录
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:alertRecord:remove")
    @Log(title = "预警记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(alertRecordService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 处理预警
     */
    @SaCheckPermission("followup:alertRecord:edit")
    @Log(title = "预警处理", businessType = BusinessType.UPDATE)
    @PutMapping("/handle/{id}")
    public R<Void> handle(@PathVariable("id") Long id, @RequestParam String handleStatus, @RequestParam(required = false) String note) {
        alertRecordService.handle(id, handleStatus, note);
        return R.ok();
    }
}
