package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuProjectMember;
import org.dromara.followup.domain.bo.FuProjectMemberBo;
import org.dromara.followup.domain.vo.FuProjectMemberVo;
import org.dromara.followup.mapper.FuProjectMemberMapper;
import org.dromara.followup.service.IFuProjectMemberService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuCompanyUser;
import org.dromara.followup.domain.FuDoctor;
import org.dromara.followup.domain.FuProject;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.mapper.FuCompanyUserMapper;
import org.dromara.followup.mapper.FuDoctorMapper;
import org.dromara.followup.mapper.FuProjectMapper;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Set;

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
    private final FuProjectMapper projectMapper;
    private final FuCompanyUserMapper companyUserMapper;
    private final FuDoctorMapper doctorMapper;
    private final IFuProjectService projectService;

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
        projectService.checkWritable(entity.getProjectId());
        boolean exist = projectMemberMapper.exists(QueryBuilder.lambda(FuProjectMember.class)
            .eq(FuProjectMember::getProjectId, entity.getProjectId())
            .eq(FuProjectMember::getMemberType, entity.getMemberType())
            .eq(FuProjectMember::getUserId, entity.getUserId())
            .ne(entity.getId() != null, FuProjectMember::getId, entity.getId())
            .build());
        if (exist) {
            throw new ServiceException("该人员已在项目中");
        }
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

    /**
     * 查询项目下某类人员已选择的ID集合
     */
    private Set<Long> selectedIds(Long projectId, String type) {
        List<FuProjectMember> list = projectMemberMapper.selectList(QueryBuilder.lambda(FuProjectMember.class)
            .select(FuProjectMember::getUserId)
            .eq(FuProjectMember::getProjectId, projectId)
            .eq(FuProjectMember::getMemberType, type)
            .build());
        return StreamUtils.toSet(list, FuProjectMember::getUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchAdd(BatchSelectBo bo) {
        projectService.checkWritable(bo.getProjectId());
        Set<Long> selected = selectedIds(bo.getProjectId(), bo.getType());
        Map<Long, String> names = new java.util.HashMap<>();
        for (CandidateVo c : candidates(bo.getProjectId(), bo.getType(), null)) {
            names.put(c.getId(), c.getName());
        }
        List<FuProjectMember> adds = new ArrayList<>();
        for (Long id : bo.getIds()) {
            if (selected.contains(id)) {
                continue;
            }
            if (!names.containsKey(id)) {
                throw new ServiceException("所选人员不在可选范围内");
            }
            FuProjectMember m = new FuProjectMember();
            m.setProjectId(bo.getProjectId());
            m.setMemberType(bo.getType());
            m.setUserId(id);
            m.setMemberName(names.get(id));
            m.setJoinStatus(FollowupConstants.NO);
            adds.add(m);
            selected.add(id);
        }
        if (!adds.isEmpty()) {
            projectMemberMapper.insertBatch(adds);
        }
        return adds.size();
    }

    @Override
    public List<CandidateVo> candidates(Long projectId, String type, String keyword) {
        FuProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new ServiceException("项目不存在");
        }
        Set<Long> selected = selectedIds(projectId, type);
        if (FollowupConstants.MEMBER_COMPANY.equals(type)) {
            // 企业人员：项目所属合作企业下的单位人员（ID 为单位人员ID）
            List<FuCompanyUser> users = companyUserMapper.selectList(QueryBuilder.lambda(FuCompanyUser.class)
                .eq(FuCompanyUser::getCompanyId, project.getCompanyId())
                .likeIfText(FuCompanyUser::getName, keyword)
                .build());
            return StreamUtils.toList(users, u -> new CandidateVo(u.getId(), u.getName(), u.getPhone(), selected.contains(u.getId())));
        }
        if (FollowupConstants.MEMBER_DOCTOR.equals(type)) {
            // 医生：账号信息中的医生（ID 为医生的系统用户ID）
            List<FuDoctor> doctors = doctorMapper.selectList(QueryBuilder.lambda(FuDoctor.class)
                .eq(FuDoctor::getStatus, FollowupConstants.ENABLE)
                .isNotNull(FuDoctor::getUserId)
                .likeIfText(FuDoctor::getName, keyword)
                .build());
            return StreamUtils.toList(doctors, d -> new CandidateVo(d.getUserId(), d.getName(),
                StringUtils.join(new String[]{d.getHospital(), d.getDept()}, " "), selected.contains(d.getUserId())));
        }
        throw new ServiceException("人员类型不正确");
    }
}
