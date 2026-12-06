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
import org.dromara.followup.domain.bo.FuCompanyBo;
import org.dromara.followup.domain.vo.FuCompanyVo;
import org.dromara.followup.service.IFuCompanyService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 合作企业
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/company")
public class FuCompanyController extends BaseController {

    private final IFuCompanyService companyService;

    /**
     * 查询合作企业列表
     */
    @SaCheckPermission("followup:company:list")
    @GetMapping("/list")
    public R<PageResult<FuCompanyVo>> list(FuCompanyBo bo, PageQuery pageQuery) {
        return R.ok(companyService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出合作企业列表
     */
    @SaCheckPermission("followup:company:export")
    @Log(title = "合作企业", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuCompanyBo bo, HttpServletResponse response) {
        List<FuCompanyVo> list = companyService.queryList(bo);
        ExcelBuilder.of(list, FuCompanyVo.class).sheetName("合作企业").toResponse(response);
    }

    /**
     * 获取合作企业详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:company:query")
    @GetMapping("/{id}")
    public R<FuCompanyVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(companyService.queryById(id));
    }

    /**
     * 新增合作企业
     */
    @SaCheckPermission("followup:company:add")
    @Log(title = "合作企业", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuCompanyBo bo) {
        return toAjax(companyService.insertByBo(bo));
    }

    /**
     * 修改合作企业
     */
    @SaCheckPermission("followup:company:edit")
    @Log(title = "合作企业", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuCompanyBo bo) {
        return toAjax(companyService.updateByBo(bo));
    }

    /**
     * 删除合作企业
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:company:remove")
    @Log(title = "合作企业", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(companyService.deleteWithValidByIds(List.of(ids), true));
    }
}
