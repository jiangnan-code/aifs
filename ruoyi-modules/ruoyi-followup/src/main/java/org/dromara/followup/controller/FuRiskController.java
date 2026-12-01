package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRiskAssessment;
import org.dromara.followup.domain.FuRiskModel;
import org.dromara.followup.domain.bo.FuRiskModelBo;
import org.dromara.followup.domain.dto.RiskVariable;
import org.dromara.followup.domain.vo.FuRiskAssessmentVo;
import org.dromara.followup.domain.vo.FuRiskModelVo;
import org.dromara.followup.engine.RiskEngine;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRiskAssessmentMapper;
import org.dromara.followup.mapper.FuRiskModelMapper;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 风险预测模型配置、试算与评估结果
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/risk")
public class FuRiskController extends BaseController {

    private final FuRiskModelMapper modelMapper;
    private final FuRiskAssessmentMapper assessmentMapper;
    private final FuPatientMapper patientMapper;
    private final RiskEngine riskEngine;

    @SaCheckPermission("followup:risk:list")
    @GetMapping("/model/list")
    public R<List<FuRiskModelVo>> models() {
        return R.ok(modelMapper.selectVoList(Wrappers.<FuRiskModel>lambdaQuery().orderByDesc(FuRiskModel::getId)));
    }

    @SaCheckPermission("followup:risk:list")
    @GetMapping("/model/{id}")
    public R<FuRiskModelVo> model(@PathVariable Long id) {
        return R.ok(modelMapper.selectVoById(id));
    }

    @SaCheckPermission("followup:risk:edit")
    @Log(title = "风险模型", businessType = BusinessType.UPDATE)
    @PostMapping("/model")
    public R<Void> save(@RequestBody FuRiskModelBo bo) {
        FuRiskModel m = MapstructUtils.convert(bo, FuRiskModel.class);
        validate(m);
        m.setStatus(StringUtils.defaultIfBlank(m.getStatus(), "0"));
        m.setAutoReferHigh(StringUtils.defaultIfBlank(m.getAutoReferHigh(), "N"));
        return toAjax(m.getId() == null ? modelMapper.insert(m) > 0 : modelMapper.updateById(m) > 0);
    }

    @SaCheckPermission("followup:risk:edit")
    @Log(title = "风险模型", businessType = BusinessType.DELETE)
    @DeleteMapping("/model/{id}")
    public R<Void> remove(@PathVariable Long id) {
        return toAjax(modelMapper.deleteById(id) > 0);
    }

    private void validate(FuRiskModel m) {
        if (StringUtils.isBlank(m.getModelName())) {
            throw new ServiceException("请填写模型名称");
        }
        List<RiskVariable> vars;
        try {
            vars = JsonUtils.parseArray(m.getVariables(), RiskVariable.class);
        } catch (Exception e) {
            throw new ServiceException("变量 JSON 格式错误");
        }
        if (vars == null || vars.isEmpty()) {
            throw new ServiceException("至少需要一个变量");
        }
        for (RiskVariable v : vars) {
            if (StringUtils.isBlank(v.getLabel()) || v.getCoef() == null) {
                throw new ServiceException("变量名称与系数不能为空");
            }
            if ("ANSWER".equals(v.getSource()) && StringUtils.isBlank(v.getVarCode())) {
                throw new ServiceException("变量 " + v.getLabel() + " 缺少科研变量名");
            }
            if ("FORM_SCORE".equals(v.getSource()) && v.getFormId() == null) {
                throw new ServiceException("变量 " + v.getLabel() + " 缺少表单");
            }
        }
        if (m.getCutMedium() != null && m.getCutHigh() != null && m.getCutMedium().compareTo(m.getCutHigh()) >= 0) {
            throw new ServiceException("中风险截断值必须小于高风险截断值");
        }
    }

    /**
     * 试算：输入各变量原始值，返回概率与分层（用于上线前核对与建模结果一致）。
     */
    @SaCheckPermission("followup:risk:list")
    @PostMapping("/model/{id}/try")
    public R<RiskEngine.Result> tryCompute(@PathVariable Long id, @RequestBody Map<String, BigDecimal> values) {
        FuRiskModel m = modelMapper.selectById(id);
        if (m == null) {
            throw new ServiceException("模型不存在");
        }
        return R.ok(riskEngine.compute(m, values));
    }

    /**
     * 对指定患者立即评估（不执行自动处置，可选执行）。
     */
    @SaCheckPermission("followup:risk:assess")
    @Log(title = "风险评估", businessType = BusinessType.OTHER)
    @PostMapping("/assess/{patientId}/{modelId}")
    public R<FuRiskAssessment> assess(@PathVariable Long patientId, @PathVariable Long modelId,
                                      @RequestParam(defaultValue = "false") boolean act) {
        FuPatient p = patientMapper.selectById(patientId);
        FuRiskModel m = modelMapper.selectById(modelId);
        if (p == null || m == null) {
            throw new ServiceException("患者或模型不存在");
        }
        return R.ok(riskEngine.assess(m, p, null, act));
    }

    @SaCheckPermission("followup:risk:list")
    @GetMapping("/assessment/list")
    public R<PageResult<FuRiskAssessmentVo>> assessments(@RequestParam(required = false) Long patientId,
                                                         @RequestParam(required = false) String riskLevel,
                                                         @RequestParam(required = false) String patientName, PageQuery pq) {
        Page<FuRiskAssessmentVo> page = assessmentMapper.selectVoPage(pq.build(), Wrappers.<FuRiskAssessment>lambdaQuery()
            .eq(patientId != null, FuRiskAssessment::getPatientId, patientId)
            .eq(StringUtils.isNotBlank(riskLevel), FuRiskAssessment::getRiskLevel, riskLevel)
            .like(StringUtils.isNotBlank(patientName), FuRiskAssessment::getPatientName, patientName)
            .orderByDesc(FuRiskAssessment::getId));
        return R.ok(PageResult.build(page.getRecords(), page.getTotal()));
    }

    /**
     * 风险分层分布（最近一次评估）
     */
    @SaCheckPermission("followup:risk:list")
    @GetMapping("/assessment/stats")
    public R<Map<String, Object>> stats() {
        List<FuRiskAssessment> all = assessmentMapper.selectList(Wrappers.<FuRiskAssessment>lambdaQuery()
            .select(FuRiskAssessment::getId, FuRiskAssessment::getPatientId, FuRiskAssessment::getRiskLevel)
            .orderByDesc(FuRiskAssessment::getId));
        Map<Long, String> latest = new LinkedHashMap<>();
        all.forEach(a -> latest.putIfAbsent(a.getPatientId(), a.getRiskLevel()));
        Map<String, Long> dist = new LinkedHashMap<>();
        for (String l : List.of("LOW", "MEDIUM", "HIGH")) {
            dist.put(l, latest.values().stream().filter(l::equals).count());
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("patients", latest.size());
        m.put("assessments", all.size());
        m.put("distribution", dist);
        return R.ok(m);
    }
}
