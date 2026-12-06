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
import org.dromara.followup.domain.bo.FuPatientDoctorBo;
import org.dromara.followup.domain.vo.FuPatientDoctorVo;
import org.dromara.followup.service.IFuPatientDoctorService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者医生绑定
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patientDoctor")
public class FuPatientDoctorController extends BaseController {

    private final IFuPatientDoctorService patientDoctorService;

    /**
     * 查询患者医生绑定列表
     */
    @SaCheckPermission("followup:patientDoctor:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientDoctorVo>> list(FuPatientDoctorBo bo, PageQuery pageQuery) {
        return R.ok(patientDoctorService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出患者医生绑定列表
     */
    @SaCheckPermission("followup:patientDoctor:export")
    @Log(title = "患者医生绑定", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuPatientDoctorBo bo, HttpServletResponse response) {
        List<FuPatientDoctorVo> list = patientDoctorService.queryList(bo);
        ExcelBuilder.of(list, FuPatientDoctorVo.class).sheetName("患者医生绑定").toResponse(response);
    }

    /**
     * 获取患者医生绑定详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:patientDoctor:query")
    @GetMapping("/{id}")
    public R<FuPatientDoctorVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(patientDoctorService.queryById(id));
    }

    /**
     * 新增患者医生绑定
     */
    @SaCheckPermission("followup:patientDoctor:add")
    @Log(title = "患者医生绑定", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientDoctorBo bo) {
        return toAjax(patientDoctorService.insertByBo(bo));
    }

    /**
     * 修改患者医生绑定
     */
    @SaCheckPermission("followup:patientDoctor:edit")
    @Log(title = "患者医生绑定", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientDoctorBo bo) {
        return toAjax(patientDoctorService.updateByBo(bo));
    }

    /**
     * 删除患者医生绑定
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:patientDoctor:remove")
    @Log(title = "患者医生绑定", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(patientDoctorService.deleteWithValidByIds(List.of(ids), true));
    }
}
