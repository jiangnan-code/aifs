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
import org.dromara.followup.domain.bo.FuAlertRuleBo;
import org.dromara.followup.domain.vo.FuAlertRuleVo;
import org.dromara.followup.service.IFuAlertRuleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警规则
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/alertRule")
public class FuAlertRuleController extends BaseController {

    private final IFuAlertRuleService alertRuleService;

    /**
     * 查询预警规则列表
     */
    @SaCheckPermission("followup:alertRule:list")
    @GetMapping("/list")
    public R<PageResult<FuAlertRuleVo>> list(FuAlertRuleBo bo, PageQuery pageQuery) {
        return R.ok(alertRuleService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出预警规则列表
     */
    @SaCheckPermission("followup:alertRule:export")
    @Log(title = "预警规则", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuAlertRuleBo bo, HttpServletResponse response) {
        List<FuAlertRuleVo> list = alertRuleService.queryList(bo);
        ExcelBuilder.of(list, FuAlertRuleVo.class).sheetName("预警规则").toResponse(response);
    }

    /**
     * 获取预警规则详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:alertRule:query")
    @GetMapping("/{id}")
    public R<FuAlertRuleVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(alertRuleService.queryById(id));
    }

    /**
     * 新增预警规则
     */
    @SaCheckPermission("followup:alertRule:add")
    @Log(title = "预警规则", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuAlertRuleBo bo) {
        return toAjax(alertRuleService.insertByBo(bo));
    }

    /**
     * 修改预警规则
     */
    @SaCheckPermission("followup:alertRule:edit")
    @Log(title = "预警规则", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuAlertRuleBo bo) {
        return toAjax(alertRuleService.updateByBo(bo));
    }

    /**
     * 删除预警规则
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:alertRule:remove")
    @Log(title = "预警规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(alertRuleService.deleteWithValidByIds(List.of(ids), true));
    }
}
