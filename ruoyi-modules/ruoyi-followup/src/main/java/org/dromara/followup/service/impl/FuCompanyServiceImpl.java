package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuCompany;
import org.dromara.followup.domain.bo.FuCompanyBo;
import org.dromara.followup.domain.vo.FuCompanyVo;
import org.dromara.followup.mapper.FuCompanyMapper;
import org.dromara.followup.service.IFuCompanyService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.mapper.FuProjectMapper;
import org.dromara.followup.mapper.FuCompanyUserMapper;
import org.dromara.followup.domain.FuProject;
import org.dromara.followup.domain.FuCompanyUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 合作企业Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuCompanyServiceImpl implements IFuCompanyService {

    private final FuCompanyMapper companyMapper;
    private final FuProjectMapper projectRefMapper;
    private final FuCompanyUserMapper companyUserRefMapper;

    /**
     * 查询合作企业
     *
     * @param id 主键
     * @return 合作企业
     */
    @Override
    public FuCompanyVo queryById(Long id) {
        return companyMapper.selectVoById(id);
    }

    /**
     * 分页查询合作企业列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 合作企业分页列表
     */
    @Override
    public PageResult<FuCompanyVo> queryPageList(FuCompanyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuCompany> lqw = buildQueryWrapper(bo);
        Page<FuCompanyVo> result = companyMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的合作企业列表
     *
     * @param bo 查询条件
     * @return 合作企业列表
     */
    @Override
    public List<FuCompanyVo> queryList(FuCompanyBo bo) {
        return companyMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuCompany> buildQueryWrapper(FuCompanyBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuCompany.class)
            .likeIfText(FuCompany::getName, bo.getName())
            .eqIfText(FuCompany::getStatus, bo.getStatus())
            .betweenParams(FuCompany::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuCompany::getCreateTime)
            .build();
    }

    /**
     * 新增合作企业
     *
     * @param bo 合作企业
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuCompanyBo bo) {
        FuCompany add = MapstructUtils.convert(bo, FuCompany.class);
        validEntityBeforeSave(add);
        boolean flag = companyMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改合作企业
     *
     * @param bo 合作企业
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuCompanyBo bo) {
        FuCompany update = MapstructUtils.convert(bo, FuCompany.class);
        validEntityBeforeSave(update);
        return companyMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuCompany entity) {
    }

    /**
     * 校验并批量删除合作企业信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            if (projectRefMapper.exists(QueryBuilder.lambda(FuProject.class).in(FuProject::getCompanyId, ids).build())) {
                throw new ServiceException("企业下存在随访项目，不能删除");
            }
            if (companyUserRefMapper.exists(QueryBuilder.lambda(FuCompanyUser.class).in(FuCompanyUser::getCompanyId, ids).build())) {
                throw new ServiceException("企业下存在单位人员，请先删除人员");
            }
        }
        return companyMapper.deleteByIds(ids) > 0;
    }
}
