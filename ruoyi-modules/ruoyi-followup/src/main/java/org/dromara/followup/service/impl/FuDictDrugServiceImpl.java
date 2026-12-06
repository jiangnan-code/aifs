package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuDictDrug;
import org.dromara.followup.domain.bo.FuDictDrugBo;
import org.dromara.followup.domain.vo.FuDictDrugVo;
import org.dromara.followup.mapper.FuDictDrugMapper;
import org.dromara.followup.service.IFuDictDrugService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用药字典Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuDictDrugServiceImpl implements IFuDictDrugService {

    private final FuDictDrugMapper dictDrugMapper;

    /**
     * 查询用药字典
     *
     * @param id 主键
     * @return 用药字典
     */
    @Override
    public FuDictDrugVo queryById(Long id) {
        return dictDrugMapper.selectVoById(id);
    }

    /**
     * 分页查询用药字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用药字典分页列表
     */
    @Override
    public PageResult<FuDictDrugVo> queryPageList(FuDictDrugBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuDictDrug> lqw = buildQueryWrapper(bo);
        Page<FuDictDrugVo> result = dictDrugMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的用药字典列表
     *
     * @param bo 查询条件
     * @return 用药字典列表
     */
    @Override
    public List<FuDictDrugVo> queryList(FuDictDrugBo bo) {
        return dictDrugMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuDictDrug> buildQueryWrapper(FuDictDrugBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuDictDrug.class)
            .likeIfText(FuDictDrug::getDrugName, bo.getDrugName())
            .eqIfText(FuDictDrug::getStatus, bo.getStatus())
            .betweenParams(FuDictDrug::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuDictDrug::getCreateTime)
            .build();
    }

    /**
     * 新增用药字典
     *
     * @param bo 用药字典
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuDictDrugBo bo) {
        FuDictDrug add = MapstructUtils.convert(bo, FuDictDrug.class);
        validEntityBeforeSave(add);
        boolean flag = dictDrugMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改用药字典
     *
     * @param bo 用药字典
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuDictDrugBo bo) {
        FuDictDrug update = MapstructUtils.convert(bo, FuDictDrug.class);
        validEntityBeforeSave(update);
        return dictDrugMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuDictDrug entity) {
    }

    /**
     * 校验并批量删除用药字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return dictDrugMapper.deleteByIds(ids) > 0;
    }
}
