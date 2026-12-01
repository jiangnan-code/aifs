package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.FuConsult;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuConsultBo;
import org.dromara.followup.domain.bo.FuReferralBo;
import org.dromara.followup.domain.vo.FuConsultVo;
import org.dromara.followup.domain.vo.FuReferralVo;
import org.dromara.followup.mapper.FuConsultMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.service.FuReferralService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 双向转诊与专家下沉会诊
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup")
public class FuReferralController extends BaseController {

    private final FuReferralService referralService;
    private final FuConsultMapper consultMapper;
    private final FuPatientMapper patientMapper;

    @Data
    public static class ActionReq {
        private LocalDateTime visitTime;
        private String note;
        private String result;
        private String advice;
        private Long followPlanId;
        private String reason;
    }

    private String me() {
        return LoginHelper.getLoginUser() == null ? null : LoginHelper.getLoginUser().getNickname();
    }

    @SaCheckPermission("followup:referral:list")
    @GetMapping("/referral/list")
    public R<PageResult<FuReferralVo>> list(FuReferralBo bo, PageQuery pq) {
        return R.ok(referralService.page(bo, pq));
    }

    @SaCheckPermission("followup:referral:list")
    @GetMapping("/referral/{id}")
    public R<FuReferralVo> get(@PathVariable Long id) {
        return R.ok(referralService.get(id));
    }

    @SaCheckPermission("followup:referral:list")
    @GetMapping("/referral/stats")
    public R<Map<String, Object>> stats(@RequestParam(defaultValue = "365") int days) {
        return R.ok(referralService.stats(Math.max(1, Math.min(days, 3650))));
    }

    @SaCheckPermission("followup:referral:apply")
    @Log(title = "发起转诊", businessType = BusinessType.INSERT)
    @PostMapping("/referral")
    public R<Long> create(@RequestBody FuReferralBo bo) {
        return R.ok(referralService.create(bo, me()));
    }

    @SaCheckPermission("followup:referral:handle")
    @Log(title = "转诊接收", businessType = BusinessType.UPDATE)
    @PutMapping("/referral/{id}/accept")
    public R<Void> accept(@PathVariable Long id, @RequestBody ActionReq req) {
        referralService.accept(id, req.getVisitTime(), req.getNote(), me());
        return R.ok();
    }

    @SaCheckPermission("followup:referral:handle")
    @Log(title = "转诊就诊登记", businessType = BusinessType.UPDATE)
    @PutMapping("/referral/{id}/visit")
    public R<Void> visit(@PathVariable Long id, @RequestBody ActionReq req) {
        referralService.visit(id, req.getResult(), req.getAdvice(), req.getFollowPlanId(), me());
        return R.ok();
    }

    @SaCheckPermission("followup:referral:handle")
    @Log(title = "转诊闭环", businessType = BusinessType.UPDATE)
    @PutMapping("/referral/{id}/close")
    public R<Void> close(@PathVariable Long id, @RequestBody ActionReq req) {
        referralService.close(id, req.getNote(), me());
        return R.ok();
    }

    @SaCheckPermission("followup:referral:handle")
    @Log(title = "转诊拒绝", businessType = BusinessType.UPDATE)
    @PutMapping("/referral/{id}/reject")
    public R<Void> reject(@PathVariable Long id, @RequestBody ActionReq req) {
        referralService.reject(id, req.getReason(), false, me());
        return R.ok();
    }

    @SaCheckPermission("followup:referral:apply")
    @Log(title = "转诊撤销", businessType = BusinessType.UPDATE)
    @PutMapping("/referral/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id, @RequestBody ActionReq req) {
        referralService.reject(id, req.getReason(), true, me());
        return R.ok();
    }

    // ------------------------------------------------------------ 会诊

    @SaCheckPermission("followup:referral:list")
    @GetMapping("/consult/list")
    public R<PageResult<FuConsultVo>> consults(@RequestParam(required = false) Long patientId,
                                               @RequestParam(required = false) String expertName, PageQuery pq) {
        Page<FuConsultVo> page = consultMapper.selectVoPage(pq.build(), Wrappers.<FuConsult>lambdaQuery()
            .eq(patientId != null, FuConsult::getPatientId, patientId)
            .like(StringUtils.isNotBlank(expertName), FuConsult::getExpertName, expertName)
            .orderByDesc(FuConsult::getConsultTime));
        return R.ok(PageResult.build(page.getRecords(), page.getTotal()));
    }

    @SaCheckPermission("followup:referral:handle")
    @Log(title = "会诊记录", businessType = BusinessType.INSERT)
    @PostMapping("/consult")
    public R<Void> addConsult(@RequestBody FuConsultBo bo) {
        if (StringUtils.isBlank(bo.getExpertName()) || StringUtils.isBlank(bo.getConsultType())) {
            throw new ServiceException("请填写会诊专家与类型");
        }
        FuConsult c = MapstructUtils.convert(bo, FuConsult.class);
        if (c.getPatientId() != null) {
            FuPatient p = patientMapper.selectById(c.getPatientId());
            c.setPatientName(p == null ? null : p.getPatientName());
            c.setOrgName(StringUtils.defaultIfBlank(c.getOrgName(), p == null ? null : p.getOrgName()));
        }
        if (c.getConsultTime() == null) {
            c.setConsultTime(LocalDateTime.now());
        }
        return toAjax(consultMapper.insert(c) > 0);
    }

    @SaCheckPermission("followup:referral:handle")
    @DeleteMapping("/consult/{id}")
    public R<Void> removeConsult(@PathVariable Long id) {
        return toAjax(consultMapper.deleteById(id) > 0);
    }
}
