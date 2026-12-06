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
import org.dromara.followup.domain.bo.FuProjectMemberBo;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.domain.vo.FuProjectMemberVo;
import org.dromara.followup.service.IFuProjectMemberService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目人员
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/projectMember")
public class FuProjectMemberController extends BaseController {

    private final IFuProjectMemberService projectMemberService;

    /**
     * 查询项目人员列表
     */
    @SaCheckPermission("followup:projectMember:list")
    @GetMapping("/list")
    public R<PageResult<FuProjectMemberVo>> list(FuProjectMemberBo bo, PageQuery pageQuery) {
        return R.ok(projectMemberService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出项目人员列表
     */
    @SaCheckPermission("followup:projectMember:export")
    @Log(title = "项目人员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuProjectMemberBo bo, HttpServletResponse response) {
        List<FuProjectMemberVo> list = projectMemberService.queryList(bo);
        ExcelBuilder.of(list, FuProjectMemberVo.class).sheetName("项目人员").toResponse(response);
    }

    /**
     * 获取项目人员详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:projectMember:query")
    @GetMapping("/{id}")
    public R<FuProjectMemberVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(projectMemberService.queryById(id));
    }

    /**
     * 新增项目人员
     */
    @SaCheckPermission("followup:projectMember:add")
    @Log(title = "项目人员", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuProjectMemberBo bo) {
        return toAjax(projectMemberService.insertByBo(bo));
    }

    /**
     * 修改项目人员
     */
    @SaCheckPermission("followup:projectMember:edit")
    @Log(title = "项目人员", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuProjectMemberBo bo) {
        return toAjax(projectMemberService.updateByBo(bo));
    }

    /**
     * 删除项目人员
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:projectMember:remove")
    @Log(title = "项目人员", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(projectMemberService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 批量添加项目人员/医生（已选择过的自动跳过）
     */
    @SaCheckPermission("followup:projectMember:add")
    @Log(title = "项目人员", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/batch")
    public R<Integer> batchAdd(@Validated @RequestBody BatchSelectBo bo) {
        return R.ok(projectMemberService.batchAdd(bo));
    }

    /**
     * 查询批量添加候选人员
     *
     * @param projectId 项目ID
     * @param type      1企业人员 2医生
     * @param keyword   姓名关键字
     */
    @SaCheckPermission("followup:projectMember:add")
    @GetMapping("/candidates")
    public R<List<CandidateVo>> candidates(@RequestParam Long projectId, @RequestParam String type,
                                           @RequestParam(required = false) String keyword) {
        return R.ok(projectMemberService.candidates(projectId, type, keyword));
    }
}
