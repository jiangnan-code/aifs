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
import org.dromara.followup.domain.bo.FuCompanyUserBo;
import org.dromara.followup.domain.vo.FuCompanyUserVo;
import org.dromara.followup.service.IFuCompanyUserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业单位人员
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/companyUser")
public class FuCompanyUserController extends BaseController {

    private final IFuCompanyUserService companyUserService;

    /**
     * 查询企业单位人员列表
     */
    @SaCheckPermission("followup:companyUser:list")
    @GetMapping("/list")
    public R<PageResult<FuCompanyUserVo>> list(FuCompanyUserBo bo, PageQuery pageQuery) {
        return R.ok(companyUserService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出企业单位人员列表
     */
    @SaCheckPermission("followup:companyUser:export")
    @Log(title = "企业单位人员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuCompanyUserBo bo, HttpServletResponse response) {
        List<FuCompanyUserVo> list = companyUserService.queryList(bo);
        ExcelBuilder.of(list, FuCompanyUserVo.class).sheetName("企业单位人员").toResponse(response);
    }

    /**
     * 获取企业单位人员详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:companyUser:query")
    @GetMapping("/{id}")
    public R<FuCompanyUserVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(companyUserService.queryById(id));
    }

    /**
     * 新增企业单位人员
     */
    @SaCheckPermission("followup:companyUser:add")
    @Log(title = "企业单位人员", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuCompanyUserBo bo) {
        return toAjax(companyUserService.insertByBo(bo));
    }

    /**
     * 修改企业单位人员
     */
    @SaCheckPermission("followup:companyUser:edit")
    @Log(title = "企业单位人员", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuCompanyUserBo bo) {
        return toAjax(companyUserService.updateByBo(bo));
    }

    /**
     * 删除企业单位人员
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:companyUser:remove")
    @Log(title = "企业单位人员", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(companyUserService.deleteWithValidByIds(List.of(ids), true));
    }
}
