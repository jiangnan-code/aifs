package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuProject;
import org.dromara.followup.domain.bo.FuProjectBo;
import org.dromara.followup.domain.vo.FuProjectVo;
import org.dromara.followup.mapper.FuProjectMapper;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 随访项目Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuProjectServiceImpl implements IFuProjectService {

    private final FuProjectMapper projectMapper;

    /**
     * 查询随访项目
     *
     * @param id 主键
     * @return 随访项目
     */
    @Override
    public FuProjectVo queryById(Long id) {
        return projectMapper.selectVoById(id);
    }

    /**
     * 分页查询随访项目列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访项目分页列表
     */
    @Override
    public PageResult<FuProjectVo> queryPageList(FuProjectBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuProject> lqw = buildQueryWrapper(bo);
        Page<FuProjectVo> result = projectMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的随访项目列表
     *
     * @param bo 查询条件
     * @return 随访项目列表
     */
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

    /**
     * 新增随访项目
     *
     * @param bo 随访项目
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuProjectBo bo) {
        FuProject add = MapstructUtils.convert(bo, FuProject.class);
        validEntityBeforeSave(add);
        boolean flag = projectMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改随访项目
     *
     * @param bo 随访项目
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuProjectBo bo) {
        FuProject update = MapstructUtils.convert(bo, FuProject.class);
        validEntityBeforeSave(update);
        return projectMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuProject entity) {
    }

    /**
     * 校验并批量删除随访项目信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return projectMapper.deleteByIds(ids) > 0;
    }
}
