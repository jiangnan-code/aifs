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
import org.dromara.followup.domain.bo.FuPatientPlanBo;
import org.dromara.followup.domain.vo.FuPatientPlanVo;
import org.dromara.followup.service.IFuPatientPlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者健康方案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patientPlan")
public class FuPatientPlanController extends BaseController {

    private final IFuPatientPlanService patientPlanService;

    /**
     * 查询患者健康方案列表
     */
    @SaCheckPermission("followup:patientPlan:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientPlanVo>> list(FuPatientPlanBo bo, PageQuery pageQuery) {
        return R.ok(patientPlanService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出患者健康方案列表
     */
    @SaCheckPermission("followup:patientPlan:export")
    @Log(title = "患者健康方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPatientPlanBo bo, HttpServletResponse response) {
        List<FuPatientPlanVo> list = patientPlanService.queryList(bo);
        ExcelBuilder.of(list, FuPatientPlanVo.class).sheetName("患者健康方案").toResponse(response);
    }

    /**
     * 获取患者健康方案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:patientPlan:query")
    @GetMapping("/{id}")
    public R<FuPatientPlanVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(patientPlanService.queryById(id));
    }

    /**
     * 新增患者健康方案
     */
    @SaCheckPermission("followup:patientPlan:add")
    @Log(title = "患者健康方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientPlanBo bo) {
        return toAjax(patientPlanService.insertByBo(bo));
    }

    /**
     * 修改患者健康方案
     */
    @SaCheckPermission("followup:patientPlan:edit")
    @Log(title = "患者健康方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientPlanBo bo) {
        return toAjax(patientPlanService.updateByBo(bo));
    }

    /**
     * 删除患者健康方案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:patientPlan:remove")
    @Log(title = "患者健康方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(patientPlanService.deleteWithValidByIds(List.of(ids), true));
    }
}
