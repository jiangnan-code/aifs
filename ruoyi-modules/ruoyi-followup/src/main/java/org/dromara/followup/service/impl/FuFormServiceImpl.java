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
import org.springframework.stereotype.Service;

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
        validEntityBeforeSave(update);
        return formMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuForm entity) {
    }

    /**
     * 校验并批量删除CRF表单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return formMapper.deleteByIds(ids) > 0;
    }
}
