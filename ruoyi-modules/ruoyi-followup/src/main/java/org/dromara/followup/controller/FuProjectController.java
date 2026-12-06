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
import org.dromara.followup.domain.bo.FuProjectBo;
import org.dromara.followup.domain.vo.FuProjectVo;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 随访项目
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/project")
public class FuProjectController extends BaseController {

    private final IFuProjectService projectService;

    /**
     * 查询随访项目列表
     */
    @SaCheckPermission("followup:project:list")
    @GetMapping("/list")
    public R<PageResult<FuProjectVo>> list(FuProjectBo bo, PageQuery pageQuery) {
        return R.ok(projectService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出随访项目列表
     */
    @SaCheckPermission("followup:project:export")
    @Log(title = "随访项目", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuProjectBo bo, HttpServletResponse response) {
        List<FuProjectVo> list = projectService.queryList(bo);
        ExcelBuilder.of(list, FuProjectVo.class).sheetName("随访项目").toResponse(response);
    }

    /**
     * 获取随访项目详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:project:query")
    @GetMapping("/{id}")
    public R<FuProjectVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(projectService.queryById(id));
    }

    /**
     * 新增随访项目
     */
    @SaCheckPermission("followup:project:add")
    @Log(title = "随访项目", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuProjectBo bo) {
        return toAjax(projectService.insertByBo(bo));
    }

    /**
     * 修改随访项目
     */
    @SaCheckPermission("followup:project:edit")
    @Log(title = "随访项目", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuProjectBo bo) {
        return toAjax(projectService.updateByBo(bo));
    }

    /**
     * 删除随访项目
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:project:remove")
    @Log(title = "随访项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(projectService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 项目状态流转（发布/关闭/重新发布）
     *
     * @param id     项目ID
     * @param status 目标状态
     */
    @SaCheckPermission("followup:project:edit")
    @Log(title = "随访项目", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus/{id}/{status}")
    public R<Void> changeStatus(@PathVariable("id") Long id, @PathVariable("status") String status) {
        return toAjax(projectService.changeStatus(id, status));
    }

    /**
     * 按状态统计项目数量
     */
    @SaCheckPermission("followup:project:list")
    @GetMapping("/statusCount")
    public R<Map<String, Long>> statusCount() {
        return R.ok(projectService.statusCount());
    }
}
