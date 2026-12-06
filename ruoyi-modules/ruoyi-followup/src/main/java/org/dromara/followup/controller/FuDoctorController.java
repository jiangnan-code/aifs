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
import org.dromara.followup.domain.bo.FuDoctorBo;
import org.dromara.followup.domain.vo.FuDoctorVo;
import org.dromara.followup.service.IFuDoctorService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/doctor")
public class FuDoctorController extends BaseController {

    private final IFuDoctorService doctorService;

    /**
     * 查询医生列表
     */
    @SaCheckPermission("followup:doctor:list")
    @GetMapping("/list")
    public R<PageResult<FuDoctorVo>> list(FuDoctorBo bo, PageQuery pageQuery) {
        return R.ok(doctorService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出医生列表
     */
    @SaCheckPermission("followup:doctor:export")
    @Log(title = "医生", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuDoctorBo bo, HttpServletResponse response) {
        List<FuDoctorVo> list = doctorService.queryList(bo);
        ExcelBuilder.of(list, FuDoctorVo.class).sheetName("医生").toResponse(response);
    }

    /**
     * 获取医生详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:doctor:query")
    @GetMapping("/{id}")
    public R<FuDoctorVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(doctorService.queryById(id));
    }

    /**
     * 新增医生
     */
    @SaCheckPermission("followup:doctor:add")
    @Log(title = "医生", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuDoctorBo bo) {
        return toAjax(doctorService.insertByBo(bo));
    }

    /**
     * 修改医生
     */
    @SaCheckPermission("followup:doctor:edit")
    @Log(title = "医生", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuDoctorBo bo) {
        return toAjax(doctorService.updateByBo(bo));
    }

    /**
     * 删除医生
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:doctor:remove")
    @Log(title = "医生", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(doctorService.deleteWithValidByIds(List.of(ids), true));
    }
}
