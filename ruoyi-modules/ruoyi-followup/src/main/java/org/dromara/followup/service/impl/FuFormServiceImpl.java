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
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPlan;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPlanMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.dromara.followup.service.IFuFormService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 随访表单服务实现
 */
@RequiredArgsConstructor
@Service
public class FuFormServiceImpl implements IFuFormService {

    private static final Set<String> TYPES = new HashSet<>(java.util.List.of("SINGLE", "MULTI", "NUMBER", "TEXT", "YESNO", "SCALE"));

    private final FuFormMapper formMapper;
    private final FuPlanMapper planMapper;
    private final FuTaskMapper taskMapper;

    @Override
    public FuFormVo queryById(Long id) {
        return formMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuFormVo> queryPageList(FuFormBo bo, PageQuery pageQuery) {
        Page<FuFormVo> result = formMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuFormVo> queryList(FuFormBo bo) {
        return formMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuForm> buildQueryWrapper(FuFormBo bo) {
        LambdaQueryWrapper<FuForm> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getFormName()), FuForm::getFormName, bo.getFormName());
        lqw.eq(StringUtils.isNotBlank(bo.getFormType()), FuForm::getFormType, bo.getFormType());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), FuForm::getStatus, bo.getStatus());
        lqw.orderByDesc(FuForm::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(FuFormBo bo) {
        FuForm add = MapstructUtils.convert(bo, FuForm.class);
        validEntityBeforeSave(add);
        add.setVersion(1);
        add.setStatus(StringUtils.defaultIfBlank(add.getStatus(), "0"));
        boolean flag = formMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(FuFormBo bo) {
        FuForm update = MapstructUtils.convert(bo, FuForm.class);
        validEntityBeforeSave(update);
        FuForm old = formMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("表单不存在");
        }
        // 题目结构变化则版本 +1，历史记录保存作答时版本，保证科研数据可追溯
        boolean changed = !Objects.equals(normalize(old.getItems()), normalize(update.getItems()));
        update.setVersion((old.getVersion() == null ? 1 : old.getVersion()) + (changed ? 1 : 0));
        return formMapper.updateById(update) > 0;
    }

    private String normalize(String json) {
        return StringUtils.isBlank(json) ? "" : json.replaceAll("\\s", "");
    }

    /**
     * 题目结构校验：编码唯一、题型合法、选择题必须有选项、跳转目标存在、科研变量名唯一。
     */
    private void validEntityBeforeSave(FuForm entity) {
        List<FormItem> items;
        try {
            items = FormSupport.items(entity.getItems());
        } catch (Exception e) {
            throw new ServiceException("题目 JSON 格式错误：" + e.getMessage());
        }
        if (items.isEmpty()) {
            throw new ServiceException("表单至少需要一道题目");
        }
        Set<String> codes = new HashSet<>();
        Set<String> vars = new HashSet<>();
        for (FormItem it : items) {
            if (StringUtils.isBlank(it.getCode()) || !codes.add(it.getCode())) {
                throw new ServiceException("题目编码为空或重复：" + it.getCode());
            }
            if (StringUtils.isNotBlank(it.getVarCode()) && !vars.add(it.getVarCode())) {
                throw new ServiceException("科研变量名重复：" + it.getVarCode());
            }
            if (StringUtils.isBlank(it.getTitle())) {
                throw new ServiceException("题目 " + it.getCode() + " 缺少题干");
            }
            if (!TYPES.contains(it.getType())) {
                throw new ServiceException("题目 " + it.getCode() + " 题型不合法：" + it.getType());
            }
            if (("SINGLE".equals(it.getType()) || "MULTI".equals(it.getType()))
                && (it.getOptions() == null || it.getOptions().isEmpty())) {
                throw new ServiceException("选择题 " + it.getCode() + " 缺少选项");
            }
        }
        for (FormItem it : items) {
            checkTarget(codes, it.getNext(), it.getCode());
            checkTarget(codes, it.getDependsOn(), it.getCode());
            if (it.getOptions() != null) {
                for (FormOption o : it.getOptions()) {
                    if (StringUtils.isBlank(o.getValue())) {
                        throw new ServiceException("题目 " + it.getCode() + " 存在空选项值");
                    }
                    checkTarget(codes, o.getJump(), it.getCode());
                }
            }
        }
    }

    private void checkTarget(Set<String> codes, String target, String from) {
        if (StringUtils.isNotBlank(target) && !"END".equalsIgnoreCase(target) && !codes.contains(target)) {
            throw new ServiceException("题目 " + from + " 跳转/依赖的题目不存在：" + target);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids) {
        for (Long id : ids) {
            boolean used = taskMapper.exists(Wrappers.<FuTask>lambdaQuery().eq(FuTask::getFormId, id)
                .in(FuTask::getStatus, FuConstants.TASK_OPEN));
            if (used) {
                throw new ServiceException("表单存在未完成的随访任务，不能删除，可改为停用");
            }
            boolean inPlan = planMapper.selectList(Wrappers.<FuPlan>lambdaQuery().select(FuPlan::getId, FuPlan::getNodes)).stream()
                .flatMap(p -> FormSupport.nodes(p.getNodes()).stream())
                .anyMatch(n -> Objects.equals(n.getFormId(), id));
            if (inPlan) {
                throw new ServiceException("表单已被随访计划引用，不能删除，可改为停用");
            }
        }
        return formMapper.deleteByIds(ids) > 0;
    }
}
