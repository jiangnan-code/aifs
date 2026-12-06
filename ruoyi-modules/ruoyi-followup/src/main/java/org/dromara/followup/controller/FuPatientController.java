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
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.service.IFuPatientService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 患者
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patient")
public class FuPatientController extends BaseController {

    private final IFuPatientService patientService;

    /**
     * 查询患者列表
     */
    @SaCheckPermission("followup:patient:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientVo>> list(FuPatientBo bo, PageQuery pageQuery) {
        return R.ok(patientService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出患者列表
     */
    @SaCheckPermission("followup:patient:export")
    @Log(title = "患者", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPatientBo bo, HttpServletResponse response) {
        List<FuPatientVo> list = patientService.queryList(bo);
        ExcelBuilder.of(list, FuPatientVo.class).sheetName("患者").toResponse(response);
    }

    /**
     * 获取患者详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}")
    public R<FuPatientVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(patientService.queryById(id));
    }

    /**
     * 新增患者
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "患者", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientBo bo) {
        return toAjax(patientService.insertByBo(bo));
    }

    /**
     * 修改患者
     */
    @SaCheckPermission("followup:patient:edit")
    @Log(title = "患者", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientBo bo) {
        return toAjax(patientService.updateByBo(bo));
    }

    /**
     * 删除患者
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:patient:remove")
    @Log(title = "患者", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(patientService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 患者列表多标签数量（全部/本月新增/待分配）
     */
    @SaCheckPermission("followup:patient:list")
    @GetMapping("/tabCount")
    public R<Map<String, Long>> tabCount() {
        return R.ok(patientService.tabCount());
    }
}
