package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPlan;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.dto.PlanNode;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuPlanMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.dromara.followup.service.IFuPatientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 随访患者服务实现
 */
@RequiredArgsConstructor
@Service
public class FuPatientServiceImpl implements IFuPatientService {

    private final FuPatientMapper patientMapper;
    private final FuPlanMapper planMapper;
    private final FuTaskMapper taskMapper;

    @Override
    public FuPatientVo queryById(Long id) {
        return withAge(patientMapper.selectVoById(id));
    }

    @Override
    public PageResult<FuPatientVo> queryPageList(FuPatientBo bo, PageQuery pageQuery) {
        Page<FuPatientVo> result = patientMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        result.getRecords().forEach(this::withAge);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuPatientVo> queryList(FuPatientBo bo) {
        List<FuPatientVo> list = patientMapper.selectVoList(buildQueryWrapper(bo));
        list.forEach(this::withAge);
        return list;
    }

    private FuPatientVo withAge(FuPatientVo vo) {
        if (vo != null && vo.getBirthDate() != null) {
            LocalDate ref = vo.getDischargeDate() == null ? LocalDate.now() : vo.getDischargeDate();
            vo.setAge(Period.between(vo.getBirthDate(), ref).getYears());
        }
        return vo;
    }

    private LambdaQueryWrapper<FuPatient> buildQueryWrapper(FuPatientBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<FuPatient> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getPatientName()), FuPatient::getPatientName, bo.getPatientName());
        lqw.eq(StringUtils.isNotBlank(bo.getPatientNo()), FuPatient::getPatientNo, bo.getPatientNo());
        lqw.like(StringUtils.isNotBlank(bo.getPhone()), FuPatient::getPhone, bo.getPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getDeptName()), FuPatient::getDeptName, bo.getDeptName());
        lqw.eq(StringUtils.isNotBlank(bo.getOrgName()), FuPatient::getOrgName, bo.getOrgName());
        lqw.likeRight(StringUtils.isNotBlank(bo.getDiagCode()), FuPatient::getDiagCode, bo.getDiagCode());
        lqw.like(StringUtils.isNotBlank(bo.getDiagName()), FuPatient::getDiagName, bo.getDiagName());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), FuPatient::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getRiskLevel()), FuPatient::getRiskLevel, bo.getRiskLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getResearchConsent()), FuPatient::getResearchConsent, bo.getResearchConsent());
        lqw.like(StringUtils.isNotBlank(bo.getCohortTags()), FuPatient::getCohortTags, bo.getCohortTags());
        lqw.eq(StringUtils.isNotBlank(bo.getStudyGroup()), FuPatient::getStudyGroup, bo.getStudyGroup());
        lqw.between(params.get("beginDischargeDate") != null && params.get("endDischargeDate") != null,
            FuPatient::getDischargeDate, params.get("beginDischargeDate"), params.get("endDischargeDate"));
        lqw.orderByDesc(FuPatient::getDischargeDate).orderByDesc(FuPatient::getId);
        return lqw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(FuPatientBo bo, boolean autoEnroll) {
        FuPatient add = MapstructUtils.convert(bo, FuPatient.class);
        validEntityBeforeSave(add);
        fillDefaults(add, "MANUAL");
        boolean flag = patientMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            if (autoEnroll) {
                autoEnroll(add);
            }
        }
        return flag;
    }

    private void fillDefaults(FuPatient p, String source) {
        p.setSource(StringUtils.defaultIfBlank(p.getSource(), source));
        p.setStatus(StringUtils.defaultIfBlank(p.getStatus(), "0"));
        p.setOptOut(StringUtils.defaultIfBlank(p.getOptOut(), "0"));
        p.setResearchConsent(StringUtils.defaultIfBlank(p.getResearchConsent(), "0"));
        p.setRiskLevel(StringUtils.defaultIfBlank(p.getRiskLevel(), FuConstants.RISK_NONE));
        p.setGender(StringUtils.defaultIfBlank(p.getGender(), "2"));
        if (StringUtils.isBlank(p.getAppToken())) {
            p.setAppToken(UUID.randomUUID().toString().replace("-", ""));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(FuPatientBo bo) {
        FuPatient update = MapstructUtils.convert(bo, FuPatient.class);
        validEntityBeforeSave(update);
        boolean ok = patientMapper.updateById(update) > 0;
        // 拒访 / 结案 / 失访 / 死亡：取消未执行任务
        if (ok && ("1".equals(update.getOptOut()) || StringUtils.equalsAny(update.getStatus(), "1", "2", "3"))) {
            taskMapper.update(null, Wrappers.<FuTask>lambdaUpdate()
                .set(FuTask::getStatus, FuConstants.TASK_CANCELLED)
                .set(FuTask::getRemark, "患者状态变更")
                .eq(FuTask::getPatientId, update.getId())
                .in(FuTask::getStatus, FuConstants.TASK_OPEN));
        }
        return ok;
    }

    private void validEntityBeforeSave(FuPatient entity) {
        if (StringUtils.isNotBlank(entity.getPhone()) && !entity.getPhone().matches("^[0-9\\-+]{7,20}$")) {
            throw new ServiceException("联系电话格式不正确");
        }
        if (entity.getAdmissionDate() != null && entity.getDischargeDate() != null
            && entity.getDischargeDate().isBefore(entity.getAdmissionDate())) {
            throw new ServiceException("出院日期不能早于入院日期");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids) {
        taskMapper.delete(Wrappers.<FuTask>lambdaQuery().in(FuTask::getPatientId, ids)
            .in(FuTask::getStatus, FuConstants.TASK_OPEN));
        return patientMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int enroll(Long patientId, Long planId) {
        FuPatient p = patientMapper.selectById(patientId);
        FuPlan plan = planMapper.selectById(planId);
        if (p == null || plan == null) {
            throw new ServiceException("患者或计划不存在");
        }
        if (p.getDischargeDate() == null && p.getSurgeryTime() == null) {
            throw new ServiceException("患者缺少出院日期 / 手术时间，无法生成随访时间轴");
        }
        return generateTasks(p, plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> sync(List<FuPatientBo> list) {
        int created = 0;
        int updated = 0;
        int tasks = 0;
        for (FuPatientBo bo : list) {
            if (StringUtils.isBlank(bo.getPatientName()) || bo.getDischargeDate() == null && bo.getSurgeryTime() == null) {
                continue;
            }
            FuPatient incoming = MapstructUtils.convert(bo, FuPatient.class);
            FuPatient exist = StringUtils.isBlank(bo.getPatientNo()) ? null : patientMapper.selectOne(
                Wrappers.<FuPatient>lambdaQuery().eq(FuPatient::getPatientNo, bo.getPatientNo())
                    .eq(FuPatient::getDischargeDate, bo.getDischargeDate()), false);
            if (exist != null) {
                incoming.setId(exist.getId());
                // HIS 同步不覆盖随访侧维护的状态
                incoming.setStatus(null);
                incoming.setOptOut(null);
                incoming.setResearchConsent(null);
                incoming.setRiskLevel(null);
                patientMapper.updateById(incoming);
                updated++;
            } else {
                fillDefaults(incoming, "HIS");
                patientMapper.insert(incoming);
                created++;
                tasks += autoEnroll(incoming);
            }
        }
        Map<String, Integer> r = new LinkedHashMap<>();
        r.put("created", created);
        r.put("updated", updated);
        r.put("tasks", tasks);
        return r;
    }

    /**
     * 按诊断编码前缀 + 科室匹配启用且自动入组的计划。
     */
    private int autoEnroll(FuPatient p) {
        if (p.getDischargeDate() == null && p.getSurgeryTime() == null || "1".equals(p.getOptOut())) {
            return 0;
        }
        List<FuPlan> plans = planMapper.selectList(Wrappers.<FuPlan>lambdaQuery()
            .eq(FuPlan::getStatus, "0").eq(FuPlan::getAutoEnroll, "Y"));
        int count = 0;
        for (FuPlan plan : plans) {
            if (matches(plan.getDiagCodes(), p.getDiagCode(), true) && matches(plan.getDeptNames(), p.getDeptName(), false)) {
                count += generateTasks(p, plan);
            }
        }
        return count;
    }

    private boolean matches(String rule, String value, boolean prefix) {
        if (StringUtils.isBlank(rule)) {
            return true;
        }
        if (StringUtils.isBlank(value)) {
            return false;
        }
        String v = value.trim().toUpperCase();
        return Arrays.stream(rule.split("[,，\\s]+")).filter(StringUtils::isNotBlank)
            .map(s -> s.trim().toUpperCase())
            .anyMatch(s -> prefix ? v.startsWith(s) : v.equals(s));
    }

    private int generateTasks(FuPatient p, FuPlan plan) {
        int count = 0;
        for (PlanNode node : FormSupport.nodes(plan.getNodes())) {
            boolean exists = taskMapper.exists(Wrappers.<FuTask>lambdaQuery()
                .eq(FuTask::getPatientId, p.getId()).eq(FuTask::getPlanId, plan.getId())
                .eq(FuTask::getTimepoint, node.getTimepoint()));
            if (exists) {
                continue;
            }
            LocalDateTime planTime;
            LocalDateTime deadline;
            if ("SURGERY".equals(node.getAnchor())) {
                // 围术期研究：以手术时间为锚点按小时计（如术后 6h / 12h / 24h / 48h）
                if (p.getSurgeryTime() == null || node.getOffsetHours() == null) {
                    continue;
                }
                planTime = p.getSurgeryTime().plusHours(node.getOffsetHours());
                deadline = planTime.plusHours(node.getWindowHours() == null ? 6 : node.getWindowHours());
            } else {
                if (p.getDischargeDate() == null || node.getOffsetDays() == null) {
                    continue;
                }
                LocalDate day = p.getDischargeDate().plusDays(node.getOffsetDays());
                int window = node.getWindowDays() == null ? 7 : node.getWindowDays();
                deadline = LocalDateTime.of(day.plusDays(window), LocalTime.of(20, 0));
                // 上午 9 点开始外呼，接通率最高
                planTime = LocalDateTime.of(day, LocalTime.of(9, 0));
            }
            if (deadline.isBefore(LocalDateTime.now())) {
                // 历史患者补录：已过时间窗的节点不再生成
                continue;
            }
            FuTask t = new FuTask();
            t.setPatientId(p.getId());
            t.setPatientName(p.getPatientName());
            t.setDeptName(p.getDeptName());
            t.setOrgName(p.getOrgName());
            t.setDiagName(p.getDiagName());
            t.setPlanId(plan.getId());
            t.setFormId(node.getFormId());
            t.setNodeName(node.getName());
            t.setTimepoint(node.getTimepoint());
            t.setChannel(StringUtils.defaultIfBlank(node.getChannel(), FuConstants.CH_AI_CALL));
            if (FuConstants.CH_REMIND.equals(t.getChannel())) {
                // 提醒节点：提醒内容存入备注，由调度器发送
                t.setRemark(node.getMessage());
            }
            t.setPlanTime(planTime.isBefore(LocalDateTime.now()) ? LocalDateTime.now() : planTime);
            t.setDeadline(deadline);
            t.setStatus(FuConstants.TASK_PENDING);
            t.setAttempts(0);
            t.setRiskLevel(FuConstants.RISK_NONE);
            t.setAccessToken(UUID.randomUUID().toString().replace("-", ""));
            taskMapper.insert(t);
            count++;
        }
        return count;
    }
}
