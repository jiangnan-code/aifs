package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuProject;
import org.dromara.followup.domain.bo.FuProjectBo;
import org.dromara.followup.domain.vo.FuProjectVo;
import org.dromara.followup.mapper.FuProjectMapper;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 随访项目Service业务层处理
 * <p>
 * 项目状态工作流：初始化 -> 已发布 -> 已关闭 -> 已发布；已关闭项目禁止写入项目下的数据。
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuProjectServiceImpl implements IFuProjectService {

    /**
     * 合法的状态流转：当前状态 -> 允许的目标状态
     */
    private static final Map<String, Set<String>> TRANSITIONS = Map.of(
        FollowupConstants.PROJECT_INIT, Set.of(FollowupConstants.PROJECT_PUBLISHED),
        FollowupConstants.PROJECT_PUBLISHED, Set.of(FollowupConstants.PROJECT_CLOSED),
        FollowupConstants.PROJECT_CLOSED, Set.of(FollowupConstants.PROJECT_PUBLISHED)
    );

    private final FuProjectMapper projectMapper;

    @Override
    public FuProjectVo queryById(Long id) {
        return projectMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuProjectVo> queryPageList(FuProjectBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuProject> lqw = buildQueryWrapper(bo);
        Page<FuProjectVo> result = projectMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuProjectVo> queryList(FuProjectBo bo) {
        return projectMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuProject> buildQueryWrapper(FuProjectBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuProject.class)
            .likeIfText(FuProject::getProjectCode, bo.getProjectCode())
            .likeIfText(FuProject::getProjectName, bo.getProjectName())
            .eqIfPresent(FuProject::getCompanyId, bo.getCompanyId())
            .eqIfText(FuProject::getProjectType, bo.getProjectType())
            .eqIfText(FuProject::getDiseaseCode, bo.getDiseaseCode())
            .eqIfText(FuProject::getStatus, bo.getStatus())
            .betweenParams(FuProject::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuProject::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(FuProjectBo bo) {
        FuProject add = MapstructUtils.convert(bo, FuProject.class);
        add.setStatus(FollowupConstants.PROJECT_INIT);
        add.setIsPublic(StringUtils.blankToDefault(add.getIsPublic(), FollowupConstants.NO));
        add.setAllowFormAdjust(StringUtils.blankToDefault(add.getAllowFormAdjust(), FollowupConstants.NO));
        validEntityBeforeSave(add);
        boolean flag = projectMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(FuProjectBo bo) {
        FuProject update = MapstructUtils.convert(bo, FuProject.class);
        // 状态只能通过状态流转接口修改
        update.setStatus(null);
        validEntityBeforeSave(update);
        return projectMapper.updateById(update) > 0;
    }

    /**
     * 保存前校验：项目代码唯一、项目介绍必填
     */
    private void validEntityBeforeSave(FuProject entity) {
        if (entity.getIntro() != null && StringUtils.isBlank(StringUtils.trim(entity.getIntro()))) {
            throw new ServiceException("项目介绍不能为空");
        }
        boolean exist = projectMapper.exists(QueryBuilder.lambda(FuProject.class)
            .eq(FuProject::getProjectCode, entity.getProjectCode())
            .ne(entity.getId() != null, FuProject::getId, entity.getId())
            .build());
        if (exist) {
            throw new ServiceException("项目代码【" + entity.getProjectCode() + "】已存在");
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            boolean notInit = projectMapper.exists(QueryBuilder.lambda(FuProject.class)
                .in(FuProject::getId, ids)
                .ne(FuProject::getStatus, FollowupConstants.PROJECT_INIT)
                .build());
            if (notInit) {
                throw new ServiceException("只能删除初始化状态的项目");
            }
        }
        return projectMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean changeStatus(Long id, String status) {
        FuProject project = projectMapper.selectById(id);
        if (project == null) {
            throw new ServiceException("项目不存在");
        }
        if (!TRANSITIONS.getOrDefault(project.getStatus(), Set.of()).contains(status)) {
            throw new ServiceException("项目状态不允许从【" + project.getStatus() + "】变更为【" + status + "】");
        }
        if (FollowupConstants.PROJECT_PUBLISHED.equals(status) && StringUtils.isBlank(project.getIntro())) {
            throw new ServiceException("发布前请先填写项目介绍");
        }
        FuProject update = new FuProject();
        update.setId(id);
        update.setStatus(status);
        return projectMapper.updateById(update) > 0;
    }

    @Override
    public Map<String, Long> statusCount() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("all", projectMapper.selectCount(null));
        for (String s : List.of(FollowupConstants.PROJECT_INIT, FollowupConstants.PROJECT_PUBLISHED, FollowupConstants.PROJECT_CLOSED)) {
            result.put(s, projectMapper.selectCount(QueryBuilder.lambda(FuProject.class).eq(FuProject::getStatus, s).build()));
        }
        return result;
    }

    @Override
    public void checkWritable(Long projectId) {
        if (projectId == null) {
            return;
        }
        FuProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new ServiceException("项目不存在");
        }
        if (FollowupConstants.PROJECT_CLOSED.equals(project.getStatus())) {
            throw new ServiceException("项目【" + project.getProjectName() + "】已关闭，不允许修改数据");
        }
    }
}
