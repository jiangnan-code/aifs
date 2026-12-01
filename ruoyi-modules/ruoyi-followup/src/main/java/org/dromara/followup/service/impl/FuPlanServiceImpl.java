package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuPlan;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.bo.FuPlanBo;
import org.dromara.followup.domain.dto.PlanNode;
import org.dromara.followup.domain.vo.FuPlanVo;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPlanMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.dromara.followup.service.IFuPlanService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 随访计划服务实现
 */
@RequiredArgsConstructor
@Service
public class FuPlanServiceImpl implements IFuPlanService {

    private final FuPlanMapper planMapper;
    private final FuFormMapper formMapper;
    private final FuTaskMapper taskMapper;

    @Override
    public FuPlanVo queryById(Long id) {
        return planMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuPlanVo> queryPageList(FuPlanBo bo, PageQuery pageQuery) {
        Page<FuPlanVo> result = planMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuPlanVo> queryList(FuPlanBo bo) {
        return planMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuPlan> buildQueryWrapper(FuPlanBo bo) {
        LambdaQueryWrapper<FuPlan> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getPlanName()), FuPlan::getPlanName, bo.getPlanName());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), FuPlan::getStatus, bo.getStatus());
        lqw.orderByDesc(FuPlan::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(FuPlanBo bo) {
        FuPlan add = MapstructUtils.convert(bo, FuPlan.class);
        validEntityBeforeSave(add);
        add.setStatus(StringUtils.defaultIfBlank(add.getStatus(), "0"));
        add.setAutoEnroll(StringUtils.defaultIfBlank(add.getAutoEnroll(), "Y"));
        boolean flag = planMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(FuPlanBo bo) {
        FuPlan update = MapstructUtils.convert(bo, FuPlan.class);
        validEntityBeforeSave(update);
        return planMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(FuPlan entity) {
        List<PlanNode> nodes;
        try {
            nodes = FormSupport.nodes(entity.getNodes());
        } catch (Exception e) {
            throw new ServiceException("随访节点 JSON 格式错误：" + e.getMessage());
        }
        if (nodes.isEmpty()) {
            throw new ServiceException("计划至少需要一个随访节点");
        }
        Set<String> tps = new HashSet<>();
        for (PlanNode n : nodes) {
            if ("SURGERY".equals(n.getAnchor())) {
                if (n.getOffsetHours() == null) {
                    throw new ServiceException("节点 " + n.getName() + " 缺少距手术小时数");
                }
            } else if (n.getOffsetDays() == null || n.getOffsetDays() < 0) {
                throw new ServiceException("节点 " + n.getName() + " 出院后天数不合法");
            }
            if (FuConstants.CH_REMIND.equals(n.getChannel())) {
                if (StringUtils.isBlank(n.getMessage())) {
                    throw new ServiceException("提醒节点 " + n.getName() + " 缺少提醒内容");
                }
            } else if (n.getFormId() == null || formMapper.selectById(n.getFormId()) == null) {
                throw new ServiceException("节点 " + n.getName() + " 的随访表单不存在");
            }
            if (StringUtils.isBlank(n.getTimepoint())) {
                n.setTimepoint("SURGERY".equals(n.getAnchor()) ? "H" + n.getOffsetHours() : "D" + n.getOffsetDays());
            }
            if (!tps.add(n.getTimepoint())) {
                throw new ServiceException("时间点编码重复：" + n.getTimepoint());
            }
        }
        entity.setNodes(org.dromara.common.json.utils.JsonUtils.toJsonString(nodes));
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids) {
        boolean used = taskMapper.exists(Wrappers.<FuTask>lambdaQuery().in(FuTask::getPlanId, ids)
            .in(FuTask::getStatus, FuConstants.TASK_OPEN));
        if (used) {
            throw new ServiceException("计划存在未完成的随访任务，不能删除，可改为停用");
        }
        return planMapper.deleteByIds(ids) > 0;
    }
}
