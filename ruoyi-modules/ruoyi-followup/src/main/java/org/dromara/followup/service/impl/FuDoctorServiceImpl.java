package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuDoctor;
import org.dromara.followup.domain.bo.FuDoctorBo;
import org.dromara.followup.domain.vo.FuDoctorVo;
import org.dromara.followup.mapper.FuDoctorMapper;
import org.dromara.followup.service.IFuDoctorService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 医生Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuDoctorServiceImpl implements IFuDoctorService {

    private final FuDoctorMapper doctorMapper;

    /**
     * 查询医生
     *
     * @param id 主键
     * @return 医生
     */
    @Override
    public FuDoctorVo queryById(Long id) {
        return doctorMapper.selectVoById(id);
    }

    /**
     * 分页查询医生列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 医生分页列表
     */
    @Override
    public PageResult<FuDoctorVo> queryPageList(FuDoctorBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuDoctor> lqw = buildQueryWrapper(bo);
        Page<FuDoctorVo> result = doctorMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的医生列表
     *
     * @param bo 查询条件
     * @return 医生列表
     */
    @Override
    public List<FuDoctorVo> queryList(FuDoctorBo bo) {
        return doctorMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuDoctor> buildQueryWrapper(FuDoctorBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuDoctor.class)
            .eqIfPresent(FuDoctor::getUserId, bo.getUserId())
            .likeIfText(FuDoctor::getName, bo.getName())
            .likeIfText(FuDoctor::getPhone, bo.getPhone())
            .likeIfText(FuDoctor::getHospital, bo.getHospital())
            .likeIfText(FuDoctor::getDept, bo.getDept())
            .eqIfText(FuDoctor::getStatus, bo.getStatus())
            .betweenParams(FuDoctor::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuDoctor::getCreateTime)
            .build();
    }

    /**
     * 新增医生
     *
     * @param bo 医生
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuDoctorBo bo) {
        FuDoctor add = MapstructUtils.convert(bo, FuDoctor.class);
        validEntityBeforeSave(add);
        boolean flag = doctorMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改医生
     *
     * @param bo 医生
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuDoctorBo bo) {
        FuDoctor update = MapstructUtils.convert(bo, FuDoctor.class);
        validEntityBeforeSave(update);
        return doctorMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuDoctor entity) {
        if (entity.getUserId() != null && doctorMapper.exists(QueryBuilder.lambda(FuDoctor.class)
            .eq(FuDoctor::getUserId, entity.getUserId())
            .ne(entity.getId() != null, FuDoctor::getId, entity.getId()).build())) {
            throw new org.dromara.common.core.exception.ServiceException("该账号已关联医生");
        }
        if (entity.getPhone() != null && doctorMapper.exists(QueryBuilder.lambda(FuDoctor.class)
            .eq(FuDoctor::getPhone, entity.getPhone())
            .ne(entity.getId() != null, FuDoctor::getId, entity.getId()).build())) {
            throw new org.dromara.common.core.exception.ServiceException("手机号已被其他医生使用");
        }
    }

    /**
     * 校验并批量删除医生信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return doctorMapper.deleteByIds(ids) > 0;
    }
}
