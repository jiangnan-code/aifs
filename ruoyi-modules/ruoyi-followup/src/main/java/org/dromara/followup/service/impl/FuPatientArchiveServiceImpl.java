package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuPatientArchive;
import org.dromara.followup.domain.bo.FuPatientArchiveBo;
import org.dromara.followup.domain.vo.FuPatientArchiveVo;
import org.dromara.followup.mapper.FuPatientArchiveMapper;
import org.dromara.followup.service.IFuPatientArchiveService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 健康档案Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientArchiveServiceImpl implements IFuPatientArchiveService {

    private final FuPatientArchiveMapper patientArchiveMapper;
    private final FollowupContext context;

    /**
     * 查询健康档案
     *
     * @param id 主键
     * @return 健康档案
     */
    @Override
    public FuPatientArchiveVo queryById(Long id) {
        FuPatientArchiveVo vo = patientArchiveMapper.selectVoById(id);
        if (vo != null) {
            context.checkPatientAccess(vo.getPatientId());
        }
        return vo;
    }

    /**
     * 分页查询健康档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 健康档案分页列表
     */
    @Override
    public PageResult<FuPatientArchiveVo> queryPageList(FuPatientArchiveBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatientArchive> lqw = buildQueryWrapper(bo);
        Page<FuPatientArchiveVo> result = patientArchiveMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的健康档案列表
     *
     * @param bo 查询条件
     * @return 健康档案列表
     */
    @Override
    public List<FuPatientArchiveVo> queryList(FuPatientArchiveBo bo) {
        return patientArchiveMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPatientArchive> buildQueryWrapper(FuPatientArchiveBo bo) {
        Map<String, Object> params = bo.getParams();
        String scope = context.patientScopeSql();
        return QueryBuilder.lambda(FuPatientArchive.class)
            .inSql(scope != null, FuPatientArchive::getPatientId, scope)
            .eqIfPresent(FuPatientArchive::getPatientId, bo.getPatientId())
            .betweenParams(FuPatientArchive::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatientArchive::getCreateTime)
            .build();
    }

    /**
     * 新增健康档案
     *
     * @param bo 健康档案
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuPatientArchiveBo bo) {
        FuPatientArchive add = MapstructUtils.convert(bo, FuPatientArchive.class);
        validEntityBeforeSave(add);
        boolean flag = patientArchiveMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改健康档案
     *
     * @param bo 健康档案
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuPatientArchiveBo bo) {
        FuPatientArchive update = MapstructUtils.convert(bo, FuPatientArchive.class);
        validEntityBeforeSave(update);
        return patientArchiveMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuPatientArchive entity) {
        Long patientId = entity.getPatientId() != null ? entity.getPatientId() : patientArchiveMapper.selectById(entity.getId()).getPatientId();
        context.checkPatientAccess(patientId);
        boolean exist = patientArchiveMapper.exists(QueryBuilder.lambda(FuPatientArchive.class)
            .eq(FuPatientArchive::getPatientId, patientId)
            .ne(entity.getId() != null, FuPatientArchive::getId, entity.getId())
            .build());
        if (exist) {
            throw new ServiceException("该患者已有健康档案");
        }
    }

    /**
     * 校验并批量删除健康档案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        patientArchiveMapper.selectByIds(ids).forEach(r -> context.checkPatientAccess(r.getPatientId()));
        return patientArchiveMapper.deleteByIds(ids) > 0;
    }

    @Override
    public FuPatientArchiveVo queryByPatient(Long patientId) {
        context.checkPatientAccess(patientId);
        return patientArchiveMapper.selectVoOne(QueryBuilder.lambda(FuPatientArchive.class)
            .eq(FuPatientArchive::getPatientId, patientId).build(), false);
    }

    @Override
    public void saveByPatient(FuPatientArchiveBo bo) {
        FuPatientArchive exist = patientArchiveMapper.selectOne(QueryBuilder.lambda(FuPatientArchive.class)
            .eq(FuPatientArchive::getPatientId, bo.getPatientId()).build(), false);
        bo.setId(exist == null ? null : exist.getId());
        if (exist == null) {
            insertByBo(bo);
        } else {
            updateByBo(bo);
        }
    }
}
