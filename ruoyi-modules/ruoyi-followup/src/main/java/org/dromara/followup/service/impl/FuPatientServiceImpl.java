package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.service.IFuPatientService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 患者Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientServiceImpl implements IFuPatientService {

    private final FuPatientMapper patientMapper;

    /**
     * 查询患者
     *
     * @param id 主键
     * @return 患者
     */
    @Override
    public FuPatientVo queryById(Long id) {
        return patientMapper.selectVoById(id);
    }

    /**
     * 分页查询患者列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者分页列表
     */
    @Override
    public PageResult<FuPatientVo> queryPageList(FuPatientBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatient> lqw = buildQueryWrapper(bo);
        Page<FuPatientVo> result = patientMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的患者列表
     *
     * @param bo 查询条件
     * @return 患者列表
     */
    @Override
    public List<FuPatientVo> queryList(FuPatientBo bo) {
        return patientMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPatient> buildQueryWrapper(FuPatientBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuPatient.class)
            .eqIfPresent(FuPatient::getUserId, bo.getUserId())
            .likeIfText(FuPatient::getName, bo.getName())
            .eqIfText(FuPatient::getGender, bo.getGender())
            .likeIfText(FuPatient::getPhone, bo.getPhone())
            .likeIfText(FuPatient::getDiseaseInfo, bo.getDiseaseInfo())
            .eqIfText(FuPatient::getSource, bo.getSource())
            .betweenParams(FuPatient::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatient::getCreateTime)
            .build();
    }

    /**
     * 新增患者
     *
     * @param bo 患者
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPatientBo bo) {
        FuPatient add = MapstructUtils.convert(bo, FuPatient.class);
        validEntityBeforeSave(add);
        boolean flag = patientMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改患者
     *
     * @param bo 患者
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPatientBo bo) {
        FuPatient update = MapstructUtils.convert(bo, FuPatient.class);
        validEntityBeforeSave(update);
        return patientMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPatient entity) {
    }

    /**
     * 校验并批量删除患者信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return patientMapper.deleteByIds(ids) > 0;
    }
}
