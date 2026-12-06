package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuVisitRecord;
import org.dromara.followup.domain.bo.FuVisitRecordBo;
import org.dromara.followup.domain.vo.FuVisitRecordVo;
import org.dromara.followup.mapper.FuVisitRecordMapper;
import org.dromara.followup.service.IFuVisitRecordService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 就诊记录Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuVisitRecordServiceImpl implements IFuVisitRecordService {

    private final FuVisitRecordMapper visitRecordMapper;
    private final FollowupContext context;

    /**
     * 查询就诊记录
     *
     * @param id 主键
     * @return 就诊记录
     */
    @Override
    public FuVisitRecordVo queryById(Long id) {
        FuVisitRecordVo vo = visitRecordMapper.selectVoById(id);
        if (vo != null) {
            context.checkPatientAccess(vo.getPatientId());
        }
        return vo;
    }

    /**
     * 分页查询就诊记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 就诊记录分页列表
     */
    @Override
    public PageResult<FuVisitRecordVo> queryPageList(FuVisitRecordBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuVisitRecord> lqw = buildQueryWrapper(bo);
        Page<FuVisitRecordVo> result = visitRecordMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的就诊记录列表
     *
     * @param bo 查询条件
     * @return 就诊记录列表
     */
    @Override
    public List<FuVisitRecordVo> queryList(FuVisitRecordBo bo) {
        return visitRecordMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuVisitRecord> buildQueryWrapper(FuVisitRecordBo bo) {
        Map<String, Object> params = bo.getParams();
        String scope = context.patientScopeSql();
        return QueryBuilder.lambda(FuVisitRecord.class)
            .inSql(scope != null, FuVisitRecord::getPatientId, scope)
            .eqIfPresent(FuVisitRecord::getPatientId, bo.getPatientId())
            .likeIfText(FuVisitRecord::getHospital, bo.getHospital())
            .betweenParams(FuVisitRecord::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuVisitRecord::getCreateTime)
            .build();
    }

    /**
     * 新增就诊记录
     *
     * @param bo 就诊记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuVisitRecordBo bo) {
        FuVisitRecord add = MapstructUtils.convert(bo, FuVisitRecord.class);
        validEntityBeforeSave(add);
        boolean flag = visitRecordMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改就诊记录
     *
     * @param bo 就诊记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuVisitRecordBo bo) {
        FuVisitRecord update = MapstructUtils.convert(bo, FuVisitRecord.class);
        validEntityBeforeSave(update);
        return visitRecordMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuVisitRecord entity) {
        Long patientId = entity.getPatientId() != null ? entity.getPatientId()
            : entity.getId() == null ? null : visitRecordMapper.selectById(entity.getId()).getPatientId();
        if (patientId != null) {
            context.checkPatientAccess(patientId);
        }
    }

    /**
     * 校验并批量删除就诊记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        visitRecordMapper.selectByIds(ids).forEach(r -> context.checkPatientAccess(r.getPatientId()));
        return visitRecordMapper.deleteByIds(ids) > 0;
    }
}
