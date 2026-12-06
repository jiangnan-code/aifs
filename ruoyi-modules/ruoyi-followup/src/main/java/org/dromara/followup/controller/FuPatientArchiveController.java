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
import org.dromara.followup.domain.bo.FuPatientArchiveBo;
import org.dromara.followup.domain.vo.FuPatientArchiveVo;
import org.dromara.followup.service.IFuPatientArchiveService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康档案
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patientArchive")
public class FuPatientArchiveController extends BaseController {

    private final IFuPatientArchiveService patientArchiveService;

    /**
     * 查询健康档案列表
     */
    @SaCheckPermission("followup:patientArchive:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientArchiveVo>> list(FuPatientArchiveBo bo, PageQuery pageQuery) {
        return R.ok(patientArchiveService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出健康档案列表
     */
    @SaCheckPermission("followup:patientArchive:export")
    @Log(title = "健康档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPatientArchiveBo bo, HttpServletResponse response) {
        List<FuPatientArchiveVo> list = patientArchiveService.queryList(bo);
        ExcelBuilder.of(list, FuPatientArchiveVo.class).sheetName("健康档案").toResponse(response);
    }

    /**
     * 获取健康档案详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:patientArchive:query")
    @GetMapping("/{id}")
    public R<FuPatientArchiveVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(patientArchiveService.queryById(id));
    }

    /**
     * 新增健康档案
     */
    @SaCheckPermission("followup:patientArchive:add")
    @Log(title = "健康档案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientArchiveBo bo) {
        return toAjax(patientArchiveService.insertByBo(bo));
    }

    /**
     * 修改健康档案
     */
    @SaCheckPermission("followup:patientArchive:edit")
    @Log(title = "健康档案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientArchiveBo bo) {
        return toAjax(patientArchiveService.updateByBo(bo));
    }

    /**
     * 删除健康档案
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:patientArchive:remove")
    @Log(title = "健康档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(patientArchiveService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 查询患者健康档案
     */
    @SaCheckPermission("followup:patientArchive:query")
    @GetMapping("/patient/{patientId}")
    public R<FuPatientArchiveVo> byPatient(@PathVariable("patientId") Long patientId) {
        return R.ok(patientArchiveService.queryByPatient(patientId));
    }

    /**
     * 保存患者健康档案（新增或修改）
     */
    @SaCheckPermission("followup:patientArchive:edit")
    @Log(title = "健康档案", businessType = BusinessType.UPDATE)
    @PutMapping("/patient")
    public R<Void> saveByPatient(@Validated(AddGroup.class) @RequestBody FuPatientArchiveBo bo) {
        patientArchiveService.saveByPatient(bo);
        return R.ok();
    }
}
