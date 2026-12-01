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
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.service.IFuPatientService;
import org.dromara.followup.service.IFuTaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 随访患者
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patient")
public class FuPatientController extends BaseController {

    private final IFuPatientService patientService;
    private final IFuTaskService taskService;

    @SaCheckPermission("followup:patient:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientVo>> list(FuPatientBo bo, PageQuery pageQuery) {
        return R.ok(patientService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}")
    public R<FuPatientVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(patientService.queryById(id));
    }

    /**
     * 患者随访时间轴（全部随访记录）
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}/records")
    public R<List<FuRecordVo>> records(@PathVariable Long id) {
        return R.ok(taskService.patientRecords(id));
    }

    /**
     * 新增患者
     *
     * @param autoEnroll 是否按诊断 / 科室自动入组随访计划
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "随访患者", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientBo bo,
                       @RequestParam(defaultValue = "true") boolean autoEnroll) {
        return toAjax(patientService.insertByBo(bo, autoEnroll));
    }

    @SaCheckPermission("followup:patient:edit")
    @Log(title = "随访患者", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientBo bo) {
        return toAjax(patientService.updateByBo(bo));
    }

    @SaCheckPermission("followup:patient:remove")
    @Log(title = "随访患者", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(patientService.deleteWithValidByIds(List.of(ids)));
    }

    /**
     * 入组随访计划
     */
    @SaCheckPermission("followup:patient:edit")
    @Log(title = "随访入组", businessType = BusinessType.INSERT)
    @PostMapping("/{id}/enroll/{planId}")
    public R<Integer> enroll(@PathVariable Long id, @PathVariable Long planId) {
        int n = patientService.enroll(id, planId);
        return R.ok("已生成 " + n + " 个随访任务", n);
    }

    /**
     * 批量同步出院患者（与开放接口同逻辑，供院内信息科手工导入 JSON）
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "出院患者同步", businessType = BusinessType.IMPORT)
    @PostMapping("/sync")
    public R<Map<String, Integer>> sync(@RequestBody List<FuPatientBo> list) {
        return R.ok(patientService.sync(list));
    }
}
