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
import org.dromara.followup.domain.bo.FuProjectGroupBo;
import org.dromara.followup.domain.vo.FuProjectGroupVo;
import org.dromara.followup.service.IFuProjectGroupService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目组别
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/projectGroup")
public class FuProjectGroupController extends BaseController {

    private final IFuProjectGroupService projectGroupService;

    /**
     * 查询项目组别列表
     */
    @SaCheckPermission("followup:projectGroup:list")
    @GetMapping("/list")
    public R<PageResult<FuProjectGroupVo>> list(FuProjectGroupBo bo, PageQuery pageQuery) {
        return R.ok(projectGroupService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出项目组别列表
     */
    @SaCheckPermission("followup:projectGroup:export")
    @Log(title = "项目组别", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuProjectGroupBo bo, HttpServletResponse response) {
        List<FuProjectGroupVo> list = projectGroupService.queryList(bo);
        ExcelBuilder.of(list, FuProjectGroupVo.class).sheetName("项目组别").toResponse(response);
    }

    /**
     * 获取项目组别详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:projectGroup:query")
    @GetMapping("/{id}")
    public R<FuProjectGroupVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(projectGroupService.queryById(id));
    }

    /**
     * 新增项目组别
     */
    @SaCheckPermission("followup:projectGroup:add")
    @Log(title = "项目组别", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuProjectGroupBo bo) {
        return toAjax(projectGroupService.insertByBo(bo));
    }

    /**
     * 修改项目组别
     */
    @SaCheckPermission("followup:projectGroup:edit")
    @Log(title = "项目组别", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuProjectGroupBo bo) {
        return toAjax(projectGroupService.updateByBo(bo));
    }

    /**
     * 删除项目组别
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:projectGroup:remove")
    @Log(title = "项目组别", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(projectGroupService.deleteWithValidByIds(List.of(ids), true));
    }
}
