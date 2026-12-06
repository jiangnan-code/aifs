package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.vo.FuFormVo;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.service.IFuFormService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuFormRecord;
import org.dromara.followup.domain.FuFormVariable;
import org.dromara.followup.domain.dto.BatchSelectBo;
import org.dromara.followup.domain.dto.CandidateVo;
import org.dromara.followup.mapper.FuFormRecordMapper;
import org.dromara.followup.mapper.FuFormVariableMapper;
import org.dromara.followup.service.IFuProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Set;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * CRF表单Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFormServiceImpl implements IFuFormService {

    private final FuFormMapper formMapper;
    private final FuFormVariableMapper formVariableMapper;
    private final FuFormRecordMapper formRecordMapper;
    private final IFuProjectService projectService;

    /**
     * 查询CRF表单
     *
     * @param id 主键
     * @return CRF表单
     */
    @Override
    public FuFormVo queryById(Long id) {
        return formMapper.selectVoById(id);
    }

    /**
     * 分页查询CRF表单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return CRF表单分页列表
     */
    @Override
    public PageResult<FuFormVo> queryPageList(FuFormBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuForm> lqw = buildQueryWrapper(bo);
        Page<FuFormVo> result = formMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的CRF表单列表
     *
     * @param bo 查询条件
     * @return CRF表单列表
     */
    @Override
    public List<FuFormVo> queryList(FuFormBo bo) {
        return formMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuForm> buildQueryWrapper(FuFormBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuForm.class)
            .likeIfText(FuForm::getFormName, bo.getFormName())
            .eqIfText(FuForm::getFormCode, bo.getFormCode())
            .likeIfText(FuForm::getTags, bo.getTags())
            .eqIfText(FuForm::getStatus, bo.getStatus())
            .eqIfPresent(FuForm::getProjectId, bo.getProjectId())
            .isNull(bo.getProjectId() == null, FuForm::getProjectId)
            .betweenParams(FuForm::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuForm::getCreateTime)
            .build();
    }

    /**
     * 新增CRF表单
     *
     * @param bo CRF表单
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuFormBo bo) {
        FuForm add = MapstructUtils.convert(bo, FuForm.class);
        add.setStatus(FollowupConstants.FORM_DRAFT);
        add.setVersion(1);
        validEntityBeforeSave(add);
        boolean flag = formMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改CRF表单
     *
     * @param bo CRF表单
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuFormBo bo) {
        FuForm update = MapstructUtils.convert(bo, FuForm.class);
        // 状态、版本、归属只能通过发布/新版本/批量添加接口修改
        update.setStatus(null);
        update.setVersion(null);
        update.setProjectId(null);
        update.setSourceFormId(null);
        validEntityBeforeSave(update);
        return formMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuForm entity) {
        Long projectId = entity.getProjectId();
        if (entity.getId() != null) {
            projectId = formMapper.selectById(entity.getId()).getProjectId();
        }
        projectService.checkWritable(projectId);
    }

    /**
     * 校验并批量删除CRF表单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid && formRecordMapper.exists(QueryBuilder.lambda(FuFormRecord.class).in(FuFormRecord::getFormId, ids).build())) {
            throw new ServiceException("表单已有填写数据，不允许删除");
        }
        formVariableMapper.delete(QueryBuilder.lambda(FuFormVariable.class).in(FuFormVariable::getFormId, ids).build());
        return formMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publish(Collection<Long> ids) {
        int count = 0;
        for (FuForm form : formMapper.selectByIds(ids)) {
            if (FollowupConstants.FORM_PUBLISHED.equals(form.getStatus())) {
                continue;
            }
            projectService.checkWritable(form.getProjectId());
            boolean hasVar = formVariableMapper.exists(QueryBuilder.lambda(FuFormVariable.class)
                .eq(FuFormVariable::getFormId, form.getId()).build());
            if (!hasVar) {
                throw new ServiceException("表单【" + form.getFormName() + "】没有变量，不能发布");
            }
            FuForm update = new FuForm();
            update.setId(form.getId());
            update.setStatus(FollowupConstants.FORM_PUBLISHED);
            formMapper.updateById(update);
            count++;
        }
        return count;
    }

    @Override
    public void newVersion(Long id) {
        FuForm form = formMapper.selectById(id);
        if (form == null || !FollowupConstants.FORM_PUBLISHED.equals(form.getStatus())) {
            throw new ServiceException("只有已发布的表单才能生成新版本");
        }
        projectService.checkWritable(form.getProjectId());
        FuForm update = new FuForm();
        update.setId(id);
        update.setStatus(FollowupConstants.FORM_DRAFT);
        update.setVersion(form.getVersion() == null ? 2 : form.getVersion() + 1);
        formMapper.updateById(update);
    }

    /**
     * 项目中已添加过的平台表单ID
     */
    private Set<Long> copiedSourceIds(Long projectId) {
        List<FuForm> list = formMapper.selectList(QueryBuilder.lambda(FuForm.class)
            .select(FuForm::getSourceFormId)
            .eq(FuForm::getProjectId, projectId)
            .isNotNull(FuForm::getSourceFormId)
            .build());
        return StreamUtils.toSet(list, FuForm::getSourceFormId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int copyToProject(BatchSelectBo bo) {
        projectService.checkWritable(bo.getProjectId());
        Set<Long> copied = copiedSourceIds(bo.getProjectId());
        int count = 0;
        for (FuForm src : formMapper.selectByIds(bo.getIds())) {
            if (copied.contains(src.getId())) {
                continue;
            }
            if (src.getProjectId() != null || !FollowupConstants.FORM_PUBLISHED.equals(src.getStatus())) {
                throw new ServiceException("只能选择平台表单库中已发布的表单");
            }
            FuForm form = new FuForm();
            form.setFormName(src.getFormName());
            form.setFormCode(src.getFormCode());
            form.setTags(src.getTags());
            form.setRemark(src.getRemark());
            form.setUiConfig(src.getUiConfig());
            form.setProjectId(bo.getProjectId());
            form.setSourceFormId(src.getId());
            form.setStatus(FollowupConstants.FORM_DRAFT);
            form.setVersion(1);
            formMapper.insert(form);
            List<FuFormVariable> vars = formVariableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
                .eq(FuFormVariable::getFormId, src.getId()).build());
            List<FuFormVariable> copies = new ArrayList<>(vars.size());
            for (FuFormVariable v : vars) {
                FuFormVariable c = MapstructUtils.convert(v, FuFormVariable.class);
                c.setId(null);
                c.setFormId(form.getId());
                c.setCreateBy(null);
                c.setCreateTime(null);
                c.setCreateDept(null);
                c.setUpdateBy(null);
                c.setUpdateTime(null);
                copies.add(c);
            }
            if (!copies.isEmpty()) {
                formVariableMapper.insertBatch(copies);
            }
            copied.add(src.getId());
            count++;
        }
        return count;
    }

    @Override
    public List<CandidateVo> libraryCandidates(Long projectId, String keyword) {
        Set<Long> copied = copiedSourceIds(projectId);
        List<FuForm> list = formMapper.selectList(QueryBuilder.lambda(FuForm.class)
            .isNull(FuForm::getProjectId)
            .eq(FuForm::getStatus, FollowupConstants.FORM_PUBLISHED)
            .likeIfText(FuForm::getFormName, keyword)
            .orderByDesc(FuForm::getCreateTime)
            .build());
        return StreamUtils.toList(list, f -> new CandidateVo(f.getId(), f.getFormName(), f.getTags(), copied.contains(f.getId())));
    }
}
