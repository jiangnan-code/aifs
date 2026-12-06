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
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;
import org.dromara.followup.service.IFuFollowupTaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.dromara.followup.domain.dto.CalendarItemVo;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 随访任务
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/followupTask")
public class FuFollowupTaskController extends BaseController {

    private final IFuFollowupTaskService followupTaskService;

    /**
     * 查询随访任务列表
     */
    @SaCheckPermission("followup:followupTask:list")
    @GetMapping("/list")
    public R<PageResult<FuFollowupTaskVo>> list(FuFollowupTaskBo bo, PageQuery pageQuery) {
        return R.ok(followupTaskService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出随访任务列表
     */
    @SaCheckPermission("followup:followupTask:export")
    @Log(title = "随访任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuFollowupTaskBo bo, HttpServletResponse response) {
        List<FuFollowupTaskVo> list = followupTaskService.queryList(bo);
        ExcelBuilder.of(list, FuFollowupTaskVo.class).sheetName("随访任务").toResponse(response);
    }

    /**
     * 获取随访任务详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:followupTask:query")
    @GetMapping("/{id}")
    public R<FuFollowupTaskVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(followupTaskService.queryById(id));
    }

    /**
     * 新增随访任务
     */
    @SaCheckPermission("followup:followupTask:add")
    @Log(title = "随访任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuFollowupTaskBo bo) {
        return toAjax(followupTaskService.insertByBo(bo));
    }

    /**
     * 修改随访任务
     */
    @SaCheckPermission("followup:followupTask:edit")
    @Log(title = "随访任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuFollowupTaskBo bo) {
        return toAjax(followupTaskService.updateByBo(bo));
    }

    /**
     * 删除随访任务
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:followupTask:remove")
    @Log(title = "随访任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(followupTaskService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 任务日历：按日历显示随访任务（患者姓名-随访任务），状态为已完成、未完成、已延期
     */
    @SaCheckPermission("followup:followupTask:list")
    @GetMapping("/calendar")
    public R<List<CalendarItemVo>> calendar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                            @RequestParam(required = false) String type,
                                            @RequestParam(required = false) String displayStatus,
                                            @RequestParam(required = false) Long patientId) {
        return R.ok(followupTaskService.calendar(start, end, type, displayStatus, patientId));
    }

    /**
     * 多标签数量（待执行/未来一周待执行/已执行）
     */
    @SaCheckPermission("followup:followupTask:list")
    @GetMapping("/tabCount")
    public R<Map<String, Long>> tabCount(@RequestParam(required = false) Long patientId) {
        return R.ok(followupTaskService.tabCount(patientId));
    }
}
