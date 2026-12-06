package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuFollowupTask;
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;
import org.dromara.followup.mapper.FuFollowupTaskMapper;
import org.dromara.followup.service.IFuFollowupTaskService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 随访任务Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFollowupTaskServiceImpl implements IFuFollowupTaskService {

    private final FuFollowupTaskMapper followupTaskMapper;

    /**
     * 查询随访任务
     *
     * @param id 主键
     * @return 随访任务
     */
    @Override
    public FuFollowupTaskVo queryById(Long id) {
        return followupTaskMapper.selectVoById(id);
    }

    /**
     * 分页查询随访任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访任务分页列表
     */
    @Override
    public PageResult<FuFollowupTaskVo> queryPageList(FuFollowupTaskBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuFollowupTask> lqw = buildQueryWrapper(bo);
        Page<FuFollowupTaskVo> result = followupTaskMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的随访任务列表
     *
     * @param bo 查询条件
     * @return 随访任务列表
     */
    @Override
    public List<FuFollowupTaskVo> queryList(FuFollowupTaskBo bo) {
        return followupTaskMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuFollowupTask> buildQueryWrapper(FuFollowupTaskBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuFollowupTask.class)
            .eqIfPresent(FuFollowupTask::getPatientPlanId, bo.getPatientPlanId())
            .eqIfPresent(FuFollowupTask::getPlanFollowupId, bo.getPlanFollowupId())
            .eqIfPresent(FuFollowupTask::getPatientId, bo.getPatientId())
            .eqIfPresent(FuFollowupTask::getDoctorId, bo.getDoctorId())
            .eqIfPresent(FuFollowupTask::getProjectId, bo.getProjectId())
            .eqIfPresent(FuFollowupTask::getGroupId, bo.getGroupId())
            .likeIfText(FuFollowupTask::getTaskName, bo.getTaskName())
            .eqIfText(FuFollowupTask::getFillMode, bo.getFillMode())
            .eqIfText(FuFollowupTask::getStatus, bo.getStatus())
            .betweenParams(FuFollowupTask::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuFollowupTask::getCreateTime)
            .build();
    }

    /**
     * 新增随访任务
     *
     * @param bo 随访任务
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuFollowupTaskBo bo) {
        FuFollowupTask add = MapstructUtils.convert(bo, FuFollowupTask.class);
        validEntityBeforeSave(add);
        boolean flag = followupTaskMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改随访任务
     *
     * @param bo 随访任务
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuFollowupTaskBo bo) {
        FuFollowupTask update = MapstructUtils.convert(bo, FuFollowupTask.class);
        validEntityBeforeSave(update);
        return followupTaskMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuFollowupTask entity) {
    }

    /**
     * 校验并批量删除随访任务信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return followupTaskMapper.deleteByIds(ids) > 0;
    }
}
