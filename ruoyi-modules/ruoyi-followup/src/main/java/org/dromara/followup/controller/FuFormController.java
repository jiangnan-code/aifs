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
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.service.IFuFormService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRF表单
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/form")
public class FuFormController extends BaseController {

    private final IFuFormService formService;

    /**
     * 查询CRF表单列表
     */
    @SaCheckPermission("followup:form:list")
    @GetMapping("/list")
    public R<PageResult<FuFormVo>> list(FuFormBo bo, PageQuery pageQuery) {
        return R.ok(formService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出CRF表单列表
     */
    @SaCheckPermission("followup:form:export")
    @Log(title = "CRF表单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuFormBo bo, HttpServletResponse response) {
        List<FuFormVo> list = formService.queryList(bo);
        ExcelBuilder.of(list, FuFormVo.class).sheetName("CRF表单").toResponse(response);
    }

    /**
     * 获取CRF表单详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:form:query")
    @GetMapping("/{id}")
    public R<FuFormVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(formService.queryById(id));
    }

    /**
     * 新增CRF表单
     */
    @SaCheckPermission("followup:form:add")
    @Log(title = "CRF表单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuFormBo bo) {
        return toAjax(formService.insertByBo(bo));
    }

    /**
     * 修改CRF表单
     */
    @SaCheckPermission("followup:form:edit")
    @Log(title = "CRF表单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuFormBo bo) {
        return toAjax(formService.updateByBo(bo));
    }

    /**
     * 删除CRF表单
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:form:remove")
    @Log(title = "CRF表单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(formService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 发布表单（单个或批量），发布后自动建库
     *
     * @param ids 表单ID串
     */
    @SaCheckPermission("followup:form:edit")
    @Log(title = "CRF表单发布", businessType = BusinessType.UPDATE)
    @PutMapping("/publish/{ids}")
    public R<Integer> publish(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return R.ok(formService.publish(List.of(ids)));
    }

    /**
     * 已发布表单生成新版本
     *
     * @param id 表单ID
     */
    @SaCheckPermission("followup:form:edit")
    @Log(title = "CRF表单新版本", businessType = BusinessType.UPDATE)
    @PutMapping("/newVersion/{id}")
    public R<Void> newVersion(@PathVariable("id") Long id) {
        formService.newVersion(id);
        return R.ok();
    }

    /**
     * 从平台表单库批量添加 CRF 到项目
     */
    @SaCheckPermission("followup:form:add")
    @Log(title = "项目表单库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/copyToProject")
    public R<Integer> copyToProject(@Validated @RequestBody BatchSelectBo bo) {
        return R.ok(formService.copyToProject(bo));
    }

    /**
     * 项目表单库批量添加候选
     */
    @SaCheckPermission("followup:form:add")
    @GetMapping("/libraryCandidates")
    public R<List<CandidateVo>> libraryCandidates(@RequestParam Long projectId, @RequestParam(required = false) String keyword) {
        return R.ok(formService.libraryCandidates(projectId, keyword));
    }
}
