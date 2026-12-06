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
import org.dromara.followup.domain.bo.FuRemindBo;
import org.dromara.followup.domain.vo.FuRemindVo;
import org.dromara.followup.service.IFuRemindService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提醒
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/remind")
public class FuRemindController extends BaseController {

    private final IFuRemindService remindService;

    /**
     * 查询提醒列表
     */
    @SaCheckPermission("followup:remind:list")
    @GetMapping("/list")
    public R<PageResult<FuRemindVo>> list(FuRemindBo bo, PageQuery pageQuery) {
        return R.ok(remindService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出提醒列表
     */
    @SaCheckPermission("followup:remind:export")
    @Log(title = "提醒", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuRemindBo bo, HttpServletResponse response) {
        List<FuRemindVo> list = remindService.queryList(bo);
        ExcelBuilder.of(list, FuRemindVo.class).sheetName("提醒").toResponse(response);
    }

    /**
     * 获取提醒详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:remind:query")
    @GetMapping("/{id}")
    public R<FuRemindVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(remindService.queryById(id));
    }

    /**
     * 新增提醒
     */
    @SaCheckPermission("followup:remind:add")
    @Log(title = "提醒", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuRemindBo bo) {
        return toAjax(remindService.insertByBo(bo));
    }

    /**
     * 修改提醒
     */
    @SaCheckPermission("followup:remind:edit")
    @Log(title = "提醒", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuRemindBo bo) {
        return toAjax(remindService.updateByBo(bo));
    }

    /**
     * 删除提醒
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:remind:remove")
    @Log(title = "提醒", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(remindService.deleteWithValidByIds(List.of(ids), true));
    }
}
