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
import org.dromara.followup.domain.bo.FuArticleBo;
import org.dromara.followup.domain.vo.FuArticleVo;
import org.dromara.followup.service.IFuArticleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/article")
public class FuArticleController extends BaseController {

    private final IFuArticleService articleService;

    /**
     * 查询文章列表
     */
    @SaCheckPermission("followup:article:list")
    @GetMapping("/list")
    public R<PageResult<FuArticleVo>> list(FuArticleBo bo, PageQuery pageQuery) {
        return R.ok(articleService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出文章列表
     */
    @SaCheckPermission("followup:article:export")
    @Log(title = "文章", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FuArticleBo bo, HttpServletResponse response) {
        List<FuArticleVo> list = articleService.queryList(bo);
        ExcelBuilder.of(list, FuArticleVo.class).sheetName("文章").toResponse(response);
    }

    /**
     * 获取文章详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("followup:article:query")
    @GetMapping("/{id}")
    public R<FuArticleVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        return R.ok(articleService.queryById(id));
    }

    /**
     * 新增文章
     */
    @SaCheckPermission("followup:article:add")
    @Log(title = "文章", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuArticleBo bo) {
        return toAjax(articleService.insertByBo(bo));
    }

    /**
     * 修改文章
     */
    @SaCheckPermission("followup:article:edit")
    @Log(title = "文章", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuArticleBo bo) {
        return toAjax(articleService.updateByBo(bo));
    }

    /**
     * 删除文章
     *
     * @param ids 主键串
     */
    @SaCheckPermission("followup:article:remove")
    @Log(title = "文章", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {
        return toAjax(articleService.deleteWithValidByIds(List.of(ids), true));
    }

    /**
     * 提交审核
     */
    @SaCheckPermission("followup:article:edit")
    @Log(title = "文章提交审核", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{id}")
    public R<Void> submit(@PathVariable("id") Long id) {
        articleService.submit(id);
        return R.ok();
    }

    /**
     * 审核文章，审核通过后成为正式文章并推送给患者
     */
    @SaCheckPermission("followup:article:audit")
    @Log(title = "文章审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/{id}")
    public R<Void> audit(@PathVariable("id") Long id, @RequestParam boolean pass, @RequestParam(required = false) String remark) {
        articleService.audit(id, pass, remark);
        return R.ok();
    }

    /**
     * 按状态统计数量
     */
    @SaCheckPermission("followup:article:list")
    @GetMapping("/statusCount")
    public R<Map<String, Long>> statusCount() {
        return R.ok(articleService.statusCount());
    }
}
