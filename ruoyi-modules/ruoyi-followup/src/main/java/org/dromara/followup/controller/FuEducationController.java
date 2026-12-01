package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuEducationBo;
import org.dromara.followup.domain.vo.FuEducationRecordVo;
import org.dromara.followup.domain.vo.FuEducationVo;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.service.IFuEducationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 健康宣教
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/education")
public class FuEducationController extends BaseController {

    private final IFuEducationService educationService;
    private final FuPatientMapper patientMapper;

    @Data
    public static class PushReq {
        private List<Long> patientIds;
        private List<Long> educationIds;
    }

    @SaCheckPermission("followup:education:list")
    @GetMapping("/list")
    public R<PageResult<FuEducationVo>> list(FuEducationBo bo, PageQuery pageQuery) {
        return R.ok(educationService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("followup:education:list")
    @GetMapping("/options")
    public R<List<FuEducationVo>> options() {
        FuEducationBo bo = new FuEducationBo();
        bo.setStatus("0");
        return R.ok(educationService.queryList(bo));
    }

    @SaCheckPermission("followup:education:list")
    @GetMapping("/{id}")
    public R<FuEducationVo> getInfo(@PathVariable Long id) {
        return R.ok(educationService.queryById(id));
    }

    @SaCheckPermission("followup:education:edit")
    @Log(title = "健康宣教", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuEducationBo bo) {
        return toAjax(educationService.insertByBo(bo));
    }

    @SaCheckPermission("followup:education:edit")
    @Log(title = "健康宣教", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuEducationBo bo) {
        return toAjax(educationService.updateByBo(bo));
    }

    @SaCheckPermission("followup:education:edit")
    @Log(title = "健康宣教", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty @PathVariable Long[] ids) {
        return toAjax(educationService.deleteByIds(List.of(ids)));
    }

    /**
     * 手工推送宣教给指定患者
     */
    @SaCheckPermission("followup:education:push")
    @Log(title = "宣教推送", businessType = BusinessType.OTHER)
    @PostMapping("/push")
    public R<Integer> push(@RequestBody PushReq req) {
        if (req.getPatientIds() == null || req.getEducationIds() == null) {
            throw new ServiceException("请选择患者与宣教内容");
        }
        int n = 0;
        for (Long pid : req.getPatientIds()) {
            FuPatient p = patientMapper.selectById(pid);
            n += educationService.push(p, null, req.getEducationIds(), "MANUAL", "手工推送");
        }
        return R.ok("已推送 " + n + " 条", n);
    }

    @SaCheckPermission("followup:education:list")
    @GetMapping("/records")
    public R<PageResult<FuEducationRecordVo>> records(@RequestParam(required = false) Long patientId,
                                                      @RequestParam(required = false) Long educationId, PageQuery pageQuery) {
        return R.ok(educationService.recordPage(patientId, educationId, pageQuery));
    }

    @SaCheckPermission("followup:education:list")
    @GetMapping("/stats")
    public R<List<Map<String, Object>>> stats() {
        return R.ok(educationService.readStats());
    }
}
