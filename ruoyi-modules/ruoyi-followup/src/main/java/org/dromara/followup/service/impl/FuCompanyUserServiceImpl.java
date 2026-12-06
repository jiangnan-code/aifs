package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuCompanyUser;
import org.dromara.followup.domain.bo.FuCompanyUserBo;
import org.dromara.followup.domain.vo.FuCompanyUserVo;
import org.dromara.followup.mapper.FuCompanyUserMapper;
import org.dromara.followup.service.IFuCompanyUserService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 企业单位人员Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuCompanyUserServiceImpl implements IFuCompanyUserService {

    private final FuCompanyUserMapper companyUserMapper;

    /**
     * 查询企业单位人员
     *
     * @param id 主键
     * @return 企业单位人员
     */
    @Override
    public FuCompanyUserVo queryById(Long id) {
        return companyUserMapper.selectVoById(id);
    }

    /**
     * 分页查询企业单位人员列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 企业单位人员分页列表
     */
    @Override
    public PageResult<FuCompanyUserVo> queryPageList(FuCompanyUserBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuCompanyUser> lqw = buildQueryWrapper(bo);
        Page<FuCompanyUserVo> result = companyUserMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的企业单位人员列表
     *
     * @param bo 查询条件
     * @return 企业单位人员列表
     */
    @Override
    public List<FuCompanyUserVo> queryList(FuCompanyUserBo bo) {
        return companyUserMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuCompanyUser> buildQueryWrapper(FuCompanyUserBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuCompanyUser.class)
            .eqIfPresent(FuCompanyUser::getCompanyId, bo.getCompanyId())
            .eqIfPresent(FuCompanyUser::getUserId, bo.getUserId())
            .likeIfText(FuCompanyUser::getName, bo.getName())
            .likeIfText(FuCompanyUser::getPhone, bo.getPhone())
            .betweenParams(FuCompanyUser::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuCompanyUser::getCreateTime)
            .build();
    }

    /**
     * 新增企业单位人员
     *
     * @param bo 企业单位人员
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuCompanyUserBo bo) {
        FuCompanyUser add = MapstructUtils.convert(bo, FuCompanyUser.class);
        validEntityBeforeSave(add);
        boolean flag = companyUserMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改企业单位人员
     *
     * @param bo 企业单位人员
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuCompanyUserBo bo) {
        FuCompanyUser update = MapstructUtils.convert(bo, FuCompanyUser.class);
        validEntityBeforeSave(update);
        return companyUserMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuCompanyUser entity) {
    }

    /**
     * 校验并批量删除企业单位人员信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return companyUserMapper.deleteByIds(ids) > 0;
    }
}
