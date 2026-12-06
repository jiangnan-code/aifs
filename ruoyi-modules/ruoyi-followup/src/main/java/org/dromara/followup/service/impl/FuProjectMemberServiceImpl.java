package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuProjectMember;
import org.dromara.followup.domain.bo.FuProjectMemberBo;
import org.dromara.followup.domain.vo.FuProjectMemberVo;
import org.dromara.followup.mapper.FuProjectMemberMapper;
import org.dromara.followup.service.IFuProjectMemberService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 项目人员Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuProjectMemberServiceImpl implements IFuProjectMemberService {

    private final FuProjectMemberMapper projectMemberMapper;

    /**
     * 查询项目人员
     *
     * @param id 主键
     * @return 项目人员
     */
    @Override
    public FuProjectMemberVo queryById(Long id) {
        return projectMemberMapper.selectVoById(id);
    }

    /**
     * 分页查询项目人员列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 项目人员分页列表
     */
    @Override
    public PageResult<FuProjectMemberVo> queryPageList(FuProjectMemberBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuProjectMember> lqw = buildQueryWrapper(bo);
        Page<FuProjectMemberVo> result = projectMemberMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的项目人员列表
     *
     * @param bo 查询条件
     * @return 项目人员列表
     */
    @Override
    public List<FuProjectMemberVo> queryList(FuProjectMemberBo bo) {
        return projectMemberMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuProjectMember> buildQueryWrapper(FuProjectMemberBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuProjectMember.class)
            .eqIfPresent(FuProjectMember::getProjectId, bo.getProjectId())
            .eqIfPresent(FuProjectMember::getUserId, bo.getUserId())
            .likeIfText(FuProjectMember::getMemberName, bo.getMemberName())
            .eqIfText(FuProjectMember::getMemberType, bo.getMemberType())
            .eqIfText(FuProjectMember::getProjectRole, bo.getProjectRole())
            .eqIfText(FuProjectMember::getJoinStatus, bo.getJoinStatus())
            .betweenParams(FuProjectMember::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuProjectMember::getCreateTime)
            .build();
    }

    /**
     * 新增项目人员
     *
     * @param bo 项目人员
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuProjectMemberBo bo) {
        FuProjectMember add = MapstructUtils.convert(bo, FuProjectMember.class);
        validEntityBeforeSave(add);
        boolean flag = projectMemberMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改项目人员
     *
     * @param bo 项目人员
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuProjectMemberBo bo) {
        FuProjectMember update = MapstructUtils.convert(bo, FuProjectMember.class);
        validEntityBeforeSave(update);
        return projectMemberMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuProjectMember entity) {
    }

    /**
     * 校验并批量删除项目人员信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return projectMemberMapper.deleteByIds(ids) > 0;
    }
}
