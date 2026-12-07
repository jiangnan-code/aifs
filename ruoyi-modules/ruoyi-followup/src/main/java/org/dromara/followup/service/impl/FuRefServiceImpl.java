package org.dromara.followup.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuAlertRule;
import org.dromara.followup.domain.FuArticle;
import org.dromara.followup.domain.FuCompany;
import org.dromara.followup.domain.FuDictDiet;
import org.dromara.followup.domain.FuDictDrug;
import org.dromara.followup.domain.FuDictExercise;
import org.dromara.followup.domain.FuDoctor;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPlanFollowup;
import org.dromara.followup.domain.FuProject;
import org.dromara.followup.domain.FuProjectGroup;
import org.dromara.followup.mapper.FuAlertRuleMapper;
import org.dromara.followup.mapper.FuArticleMapper;
import org.dromara.followup.mapper.FuCompanyMapper;
import org.dromara.followup.mapper.FuDictDietMapper;
import org.dromara.followup.mapper.FuDictDrugMapper;
import org.dromara.followup.mapper.FuDictExerciseMapper;
import org.dromara.followup.mapper.FuDoctorMapper;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuPlanFollowupMapper;
import org.dromara.followup.mapper.FuProjectGroupMapper;
import org.dromara.followup.mapper.FuProjectMapper;
import org.dromara.followup.service.IFuRefService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 引用名称批量解析：只返回 ID 与名称，患者按医生数据范围过滤
 *
 * @author followup
 */
@Service
@RequiredArgsConstructor
public class FuRefServiceImpl implements IFuRefService {

    /** 单次最多解析数量 */
    private static final int MAX_IDS = 500;

    private final FuProjectMapper projectMapper;
    private final FuProjectGroupMapper groupMapper;
    private final FuCompanyMapper companyMapper;
    private final FuFormMapper formMapper;
    private final FuPatientMapper patientMapper;
    private final FuArticleMapper articleMapper;
    private final FuAlertRuleMapper alertRuleMapper;
    private final FuDoctorMapper doctorMapper;
    private final FuPlanFollowupMapper planFollowupMapper;
    private final FuDictDrugMapper dictDrugMapper;
    private final FuDictExerciseMapper dictExerciseMapper;
    private final FuDictDietMapper dictDietMapper;
    private final FollowupContext context;

    @Override
    public Map<String, String> names(String type, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        if (ids.size() > MAX_IDS) {
            throw new ServiceException("单次最多解析 " + MAX_IDS + " 个");
        }
        return switch (type) {
            case "project" -> map(projectMapper.selectByIds(ids), FuProject::getId, FuProject::getProjectName);
            case "projectGroup" -> map(groupMapper.selectByIds(ids), FuProjectGroup::getId, FuProjectGroup::getGroupName);
            case "company" -> map(companyMapper.selectByIds(ids), FuCompany::getId, FuCompany::getName);
            case "form" -> map(formMapper.selectByIds(ids), FuForm::getId, FuForm::getFormName);
            case "article" -> map(articleMapper.selectByIds(ids), FuArticle::getId, FuArticle::getTitle);
            case "alertRule" -> map(alertRuleMapper.selectByIds(ids), FuAlertRule::getId, FuAlertRule::getRuleName);
            case "planFollowup" -> map(planFollowupMapper.selectByIds(ids), FuPlanFollowup::getId, FuPlanFollowup::getPlanName);
            case "dictDrug" -> map(dictDrugMapper.selectByIds(ids), FuDictDrug::getId, FuDictDrug::getDrugName);
            case "dictExercise" -> map(dictExerciseMapper.selectByIds(ids), FuDictExercise::getId, FuDictExercise::getExerciseName);
            case "dictDiet" -> map(dictDietMapper.selectByIds(ids), FuDictDiet::getId, FuDictDiet::getDietDesc);
            case "doctor" -> map(doctorMapper.selectList(QueryBuilder.lambda(FuDoctor.class).in(FuDoctor::getUserId, ids).build()),
                FuDoctor::getUserId, FuDoctor::getName);
            case "patient" -> {
                String scope = context.patientScopeSql();
                yield map(patientMapper.selectList(QueryBuilder.lambda(FuPatient.class)
                    .in(FuPatient::getId, ids)
                    .inSql(scope != null, FuPatient::getId, scope)
                    .build()), FuPatient::getId, FuPatient::getName);
            }
            default -> throw new ServiceException("不支持的引用类型：" + type);
        };
    }

    private static <T> Map<String, String> map(List<T> list, Function<T, Long> id, Function<T, String> name) {
        Map<String, String> result = new LinkedHashMap<>();
        for (T t : list) {
            if (id.apply(t) != null) {
                result.put(String.valueOf(id.apply(t)), name.apply(t));
            }
        }
        return result;
    }
}
