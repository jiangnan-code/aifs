package org.dromara.followup.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.domain.dto.GroupTreeNode;
import org.dromara.followup.domain.dto.HealthSchemeVo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.domain.vo.FuProjectGroupVo;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuSchemeService;
import org.dromara.followup.support.PlanGuard;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 项目组别健康方案组合服务
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuSchemeServiceImpl implements IFuSchemeService {

    private static final Map<String, String> PLAN_TYPES = new LinkedHashMap<>();

    static {
        PLAN_TYPES.put("followup", "随访方案");
        PLAN_TYPES.put("education", "宣教方案");
        PLAN_TYPES.put("drug", "用药方案");
        PLAN_TYPES.put("exercise", "运动方案");
        PLAN_TYPES.put("diet", "饮食方案");
    }

    private final FuProjectGroupMapper groupMapper;
    private final FuPlanFollowupMapper planFollowupMapper;
    private final FuPlanFollowupFormMapper planFollowupFormMapper;
    private final FuPlanEducationMapper planEducationMapper;
    private final FuPlanDrugMapper planDrugMapper;
    private final FuPlanExerciseMapper planExerciseMapper;
    private final FuPlanDietMapper planDietMapper;
    private final FuFormMapper formMapper;
    private final FuDictDrugMapper dictDrugMapper;
    private final FuDictExerciseMapper dictExerciseMapper;
    private final FuDictDietMapper dictDietMapper;
    private final PlanGuard planGuard;

    @Override
    public List<GroupTreeNode> groupTree(Long projectId) {
        List<FuProjectGroup> groups = groupMapper.selectList(QueryBuilder.lambda(FuProjectGroup.class)
            .eq(FuProjectGroup::getProjectId, projectId)
            .orderByAsc(FuProjectGroup::getOrderNum, FuProjectGroup::getId)
            .build());
        List<GroupTreeNode> tree = new ArrayList<>();
        for (FuProjectGroup g : groups) {
            GroupTreeNode node = new GroupTreeNode();
            node.setKey("group-" + g.getId());
            node.setLabel(g.getGroupName());
            node.setType("group");
            node.setGroupId(g.getId());
            for (Map.Entry<String, String> e : PLAN_TYPES.entrySet()) {
                GroupTreeNode child = new GroupTreeNode();
                child.setKey(e.getKey() + "-" + g.getId());
                child.setLabel(e.getValue());
                child.setType(e.getKey());
                child.setGroupId(g.getId());
                child.setCount(countPlan(e.getKey(), g.getId()));
                node.getChildren().add(child);
            }
            tree.add(node);
        }
        return tree;
    }

    private Long countPlan(String type, Long groupId) {
        return switch (type) {
            case "followup" -> planFollowupMapper.selectCount(QueryBuilder.lambda(FuPlanFollowup.class).eq(FuPlanFollowup::getGroupId, groupId).build());
            case "education" -> planEducationMapper.selectCount(QueryBuilder.lambda(FuPlanEducation.class).eq(FuPlanEducation::getGroupId, groupId).build());
            case "drug" -> planDrugMapper.selectCount(QueryBuilder.lambda(FuPlanDrug.class).eq(FuPlanDrug::getGroupId, groupId).build());
            case "exercise" -> planExerciseMapper.selectCount(QueryBuilder.lambda(FuPlanExercise.class).eq(FuPlanExercise::getGroupId, groupId).build());
            default -> planDietMapper.selectCount(QueryBuilder.lambda(FuPlanDiet.class).eq(FuPlanDiet::getGroupId, groupId).build());
        };
    }

    @Override
    public List<HealthSchemeVo> healthSchemes(Long projectId, Long groupId, boolean onlyEnabled) {
        List<FuProjectGroupVo> groups = groupMapper.selectVoList(QueryBuilder.lambda(FuProjectGroup.class)
            .eqIfPresent(FuProjectGroup::getProjectId, projectId)
            .eqIfPresent(FuProjectGroup::getId, groupId)
            .orderByAsc(FuProjectGroup::getOrderNum, FuProjectGroup::getId)
            .build());
        String status = onlyEnabled ? FollowupConstants.ENABLE : null;
        List<HealthSchemeVo> result = new ArrayList<>();
        for (FuProjectGroupVo g : groups) {
            HealthSchemeVo vo = new HealthSchemeVo();
            vo.setGroup(g);
            List<HealthSchemeVo.FollowupPlanItem> items = new ArrayList<>();
            planFollowupMapper.selectVoList(QueryBuilder.lambda(FuPlanFollowup.class)
                .eq(FuPlanFollowup::getGroupId, g.getId()).eqIfText(FuPlanFollowup::getStatus, status)
                .orderByAsc(FuPlanFollowup::getStartOffsetDays).build()).forEach(p -> {
                HealthSchemeVo.FollowupPlanItem item = new HealthSchemeVo.FollowupPlanItem();
                item.setPlan(p);
                item.setForms(followupForms(p.getId()));
                items.add(item);
            });
            vo.setFollowups(items);
            vo.setEducations(planEducationMapper.selectVoList(QueryBuilder.lambda(FuPlanEducation.class)
                .eq(FuPlanEducation::getGroupId, g.getId()).eqIfText(FuPlanEducation::getStatus, status).build()));
            vo.setDrugs(planDrugMapper.selectVoList(QueryBuilder.lambda(FuPlanDrug.class)
                .eq(FuPlanDrug::getGroupId, g.getId()).eqIfText(FuPlanDrug::getStatus, status).build()));
            vo.setExercises(planExerciseMapper.selectVoList(QueryBuilder.lambda(FuPlanExercise.class)
                .eq(FuPlanExercise::getGroupId, g.getId()).eqIfText(FuPlanExercise::getStatus, status).build()));
            vo.setDiets(planDietMapper.selectVoList(QueryBuilder.lambda(FuPlanDiet.class)
                .eq(FuPlanDiet::getGroupId, g.getId()).eqIfText(FuPlanDiet::getStatus, status).build()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<FuFormVo> followupForms(Long planId) {
        List<FuPlanFollowupForm> rels = planFollowupFormMapper.selectList(QueryBuilder.lambda(FuPlanFollowupForm.class)
            .eq(FuPlanFollowupForm::getPlanId, planId)
            .orderByAsc(FuPlanFollowupForm::getOrderNum)
            .build());
        if (rels.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, FuFormVo> forms = StreamUtils.toIdentityMap(
            formMapper.selectVoByIds(StreamUtils.toList(rels, FuPlanFollowupForm::getFormId)), FuFormVo::getId);
        List<FuFormVo> list = new ArrayList<>();
        for (FuPlanFollowupForm r : rels) {
            if (forms.containsKey(r.getFormId())) {
                list.add(forms.get(r.getFormId()));
            }
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveFollowupForms(Long planId, List<Long> formIds) {
        FuPlanFollowup plan = planFollowupMapper.selectById(planId);
        if (plan == null) {
            throw new ServiceException("随访方案不存在");
        }
        planGuard.check(plan.getProjectId(), plan.getGroupId());
        List<Long> ids = formIds == null ? List.of() : formIds.stream().distinct().toList();
        if (!ids.isEmpty()) {
            long valid = formMapper.selectCount(QueryBuilder.lambda(FuForm.class)
                .in(FuForm::getId, ids)
                .eq(FuForm::getProjectId, plan.getProjectId())
                .build());
            if (valid != ids.size()) {
                throw new ServiceException("收集表单只能从本项目的表单库中选择");
            }
        }
        planFollowupFormMapper.delete(QueryBuilder.lambda(FuPlanFollowupForm.class).eq(FuPlanFollowupForm::getPlanId, planId).build());
        List<FuPlanFollowupForm> rels = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            FuPlanFollowupForm r = new FuPlanFollowupForm();
            r.setPlanId(planId);
            r.setFormId(ids.get(i));
            r.setOrderNum(i + 1);
            rels.add(r);
        }
        if (!rels.isEmpty()) {
            planFollowupFormMapper.insertBatch(rels);
        }
    }

    @Override
    public List<CandidateVo> followupFormCandidates(Long planId) {
        FuPlanFollowup plan = planFollowupMapper.selectById(planId);
        if (plan == null) {
            throw new ServiceException("随访方案不存在");
        }
        Set<Long> selected = StreamUtils.toSet(followupForms(planId), FuFormVo::getId);
        List<FuForm> forms = formMapper.selectList(QueryBuilder.lambda(FuForm.class)
            .eq(FuForm::getProjectId, plan.getProjectId())
            .orderByDesc(FuForm::getCreateTime)
            .build());
        return StreamUtils.toList(forms, f -> new CandidateVo(f.getId(), f.getFormName(),
            FollowupConstants.FORM_PUBLISHED.equals(f.getStatus()) ? "已发布" : "草稿", selected.contains(f.getId())));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchFromDict(String dictType, BatchSelectBo bo) {
        if (bo.getGroupId() == null) {
            throw new ServiceException("项目组别不能为空");
        }
        planGuard.check(bo.getProjectId(), bo.getGroupId());
        switch (dictType) {
            case "drug" -> {
                Set<Long> exist = StreamUtils.toSet(planDrugMapper.selectList(QueryBuilder.lambda(FuPlanDrug.class)
                    .eq(FuPlanDrug::getGroupId, bo.getGroupId()).isNotNull(FuPlanDrug::getDictId).build()), FuPlanDrug::getDictId);
                List<FuPlanDrug> adds = new ArrayList<>();
                for (FuDictDrug d : dictDrugMapper.selectByIds(bo.getIds())) {
                    if (exist.contains(d.getId())) {
                        continue;
                    }
                    FuPlanDrug p = new FuPlanDrug();
                    p.setProjectId(bo.getProjectId());
                    p.setGroupId(bo.getGroupId());
                    p.setDictId(d.getId());
                    p.setDrugName(d.getDrugName());
                    p.setDosage(d.getDosage());
                    p.setFrequency(d.getFrequency());
                    p.setUsageMethod(d.getUsageMethod());
                    p.setStatus(FollowupConstants.ENABLE);
                    adds.add(p);
                }
                if (!adds.isEmpty()) {
                    planDrugMapper.insertBatch(adds);
                }
                return adds.size();
            }
            case "exercise" -> {
                Set<Long> exist = StreamUtils.toSet(planExerciseMapper.selectList(QueryBuilder.lambda(FuPlanExercise.class)
                    .eq(FuPlanExercise::getGroupId, bo.getGroupId()).isNotNull(FuPlanExercise::getDictId).build()), FuPlanExercise::getDictId);
                List<FuPlanExercise> adds = new ArrayList<>();
                for (FuDictExercise d : dictExerciseMapper.selectByIds(bo.getIds())) {
                    if (exist.contains(d.getId())) {
                        continue;
                    }
                    FuPlanExercise p = new FuPlanExercise();
                    p.setProjectId(bo.getProjectId());
                    p.setGroupId(bo.getGroupId());
                    p.setDictId(d.getId());
                    p.setExerciseName(d.getExerciseName());
                    p.setIntensity(d.getIntensity());
                    p.setDuration(d.getDuration());
                    p.setFrequency(d.getFrequency());
                    p.setStatus(FollowupConstants.ENABLE);
                    adds.add(p);
                }
                if (!adds.isEmpty()) {
                    planExerciseMapper.insertBatch(adds);
                }
                return adds.size();
            }
            case "diet" -> {
                Set<Long> exist = StreamUtils.toSet(planDietMapper.selectList(QueryBuilder.lambda(FuPlanDiet.class)
                    .eq(FuPlanDiet::getGroupId, bo.getGroupId()).isNotNull(FuPlanDiet::getDictId).build()), FuPlanDiet::getDictId);
                List<FuPlanDiet> adds = new ArrayList<>();
                for (FuDictDiet d : dictDietMapper.selectByIds(bo.getIds())) {
                    if (exist.contains(d.getId())) {
                        continue;
                    }
                    FuPlanDiet p = new FuPlanDiet();
                    p.setProjectId(bo.getProjectId());
                    p.setGroupId(bo.getGroupId());
                    p.setDictId(d.getId());
                    p.setDietDesc(d.getDietDesc());
                    p.setMealType(d.getMealType());
                    p.setStatus(FollowupConstants.ENABLE);
                    adds.add(p);
                }
                if (!adds.isEmpty()) {
                    planDietMapper.insertBatch(adds);
                }
                return adds.size();
            }
            default -> throw new ServiceException("不支持的字典类型：" + dictType);
        }
    }
}
