package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPatientDoctor;
import org.dromara.followup.domain.bo.FuPatientDoctorBo;
import org.dromara.followup.domain.vo.FuPatientDoctorVo;
import org.dromara.followup.mapper.FuPatientDoctorMapper;
import org.dromara.followup.service.IFuPatientDoctorService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 患者医生绑定Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientDoctorServiceImpl implements IFuPatientDoctorService {

    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FollowupContext context;

    /**
     * 查询患者医生绑定
     *
     * @param id 主键
     * @return 患者医生绑定
     */
    @Override
    public FuPatientDoctorVo queryById(Long id) {
        return patientDoctorMapper.selectVoById(id);
    }

    /**
     * 分页查询患者医生绑定列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者医生绑定分页列表
     */
    @Override
    public PageResult<FuPatientDoctorVo> queryPageList(FuPatientDoctorBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatientDoctor> lqw = buildQueryWrapper(bo);
        Page<FuPatientDoctorVo> result = patientDoctorMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的患者医生绑定列表
     *
     * @param bo 查询条件
     * @return 患者医生绑定列表
     */
    @Override
    public List<FuPatientDoctorVo> queryList(FuPatientDoctorBo bo) {
        return patientDoctorMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPatientDoctor> buildQueryWrapper(FuPatientDoctorBo bo) {
        Map<String, Object> params = bo.getParams();
        String scope = context.patientScopeSql();
        return QueryBuilder.lambda(FuPatientDoctor.class)
            .inSql(scope != null, FuPatientDoctor::getPatientId, scope)
            .eqIfPresent(FuPatientDoctor::getPatientId, bo.getPatientId())
            .eqIfPresent(FuPatientDoctor::getDoctorId, bo.getDoctorId())
            .eqIfPresent(FuPatientDoctor::getProjectId, bo.getProjectId())
            .eqIfPresent(FuPatientDoctor::getGroupId, bo.getGroupId())
            .eqIfText(FuPatientDoctor::getBindStatus, bo.getBindStatus())
            .eqIfText(FuPatientDoctor::getSource, bo.getSource())
            .betweenParams(FuPatientDoctor::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatientDoctor::getCreateTime)
            .build();
    }

    /**
     * 新增患者医生绑定
     *
     * @param bo 患者医生绑定
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPatientDoctorBo bo) {
        FuPatientDoctor add = MapstructUtils.convert(bo, FuPatientDoctor.class);
        validEntityBeforeSave(add);
        boolean flag = patientDoctorMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改患者医生绑定
     *
     * @param bo 患者医生绑定
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPatientDoctorBo bo) {
        FuPatientDoctor update = MapstructUtils.convert(bo, FuPatientDoctor.class);
        validEntityBeforeSave(update);
        return patientDoctorMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPatientDoctor entity) {
    }

    /**
     * 校验并批量删除患者医生绑定信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return patientDoctorMapper.deleteByIds(ids) > 0;
    }
}
