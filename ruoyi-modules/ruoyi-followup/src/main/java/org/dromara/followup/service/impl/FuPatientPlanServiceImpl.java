package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPatientPlan;
import org.dromara.followup.domain.bo.FuPatientPlanBo;
import org.dromara.followup.domain.vo.FuPatientPlanVo;
import org.dromara.followup.mapper.FuPatientPlanMapper;
import org.dromara.followup.service.IFuPatientPlanService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 患者健康方案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientPlanServiceImpl implements IFuPatientPlanService {

    private final FuPatientPlanMapper patientPlanMapper;

    /**
     * 查询患者健康方案
     *
     * @param id 主键
     * @return 患者健康方案
     */
    @Override
    public FuPatientPlanVo queryById(Long id) {
        return patientPlanMapper.selectVoById(id);
    }

    /**
     * 分页查询患者健康方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者健康方案分页列表
     */
    @Override
    public PageResult<FuPatientPlanVo> queryPageList(FuPatientPlanBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatientPlan> lqw = buildQueryWrapper(bo);
        Page<FuPatientPlanVo> result = patientPlanMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的患者健康方案列表
     *
     * @param bo 查询条件
     * @return 患者健康方案列表
     */
    @Override
    public List<FuPatientPlanVo> queryList(FuPatientPlanBo bo) {
        return patientPlanMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPatientPlan> buildQueryWrapper(FuPatientPlanBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPatientPlan.class)
            .eqIfPresent(FuPatientPlan::getPatientId, bo.getPatientId())
            .eqIfPresent(FuPatientPlan::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPatientPlan::getGroupId, bo.getGroupId())
            .eqIfPresent(FuPatientPlan::getDoctorId, bo.getDoctorId())
            .eqIfText(FuPatientPlan::getStatus, bo.getStatus())
            .betweenParams(FuPatientPlan::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatientPlan::getCreateTime)
            .build();
    }

    /**
     * 新增患者健康方案
     *
     * @param bo 患者健康方案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPatientPlanBo bo) {
        FuPatientPlan add = MapstructUtils.convert(bo, FuPatientPlan.class);
        validEntityBeforeSave(add);
        boolean flag = patientPlanMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改患者健康方案
     *
     * @param bo 患者健康方案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPatientPlanBo bo) {
        FuPatientPlan update = MapstructUtils.convert(bo, FuPatientPlan.class);
        validEntityBeforeSave(update);
        return patientPlanMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPatientPlan entity) {
    }

    /**
     * 校验并批量删除患者健康方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return patientPlanMapper.deleteByIds(ids) > 0;
    }
}
