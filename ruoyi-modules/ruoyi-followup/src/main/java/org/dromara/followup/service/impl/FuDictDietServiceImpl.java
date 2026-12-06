package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuDictDiet;
import org.dromara.followup.domain.bo.FuDictDietBo;
import org.dromara.followup.domain.vo.FuDictDietVo;
import org.dromara.followup.mapper.FuDictDietMapper;
import org.dromara.followup.service.IFuDictDietService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 饮食字典Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuDictDietServiceImpl implements IFuDictDietService {

    private final FuDictDietMapper dictDietMapper;

    /**
     * 查询饮食字典
     *
     * @param id 主键
     * @return 饮食字典
     */
    @Override
    public FuDictDietVo queryById(Long id) {
        return dictDietMapper.selectVoById(id);
    }

    /**
     * 分页查询饮食字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 饮食字典分页列表
     */
    @Override
    public PageResult<FuDictDietVo> queryPageList(FuDictDietBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuDictDiet> lqw = buildQueryWrapper(bo);
        Page<FuDictDietVo> result = dictDietMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的饮食字典列表
     *
     * @param bo 查询条件
     * @return 饮食字典列表
     */
    @Override
    public List<FuDictDietVo> queryList(FuDictDietBo bo) {
        return dictDietMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuDictDiet> buildQueryWrapper(FuDictDietBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuDictDiet.class)
            .likeIfText(FuDictDiet::getDietDesc, bo.getDietDesc())
            .eqIfText(FuDictDiet::getMealType, bo.getMealType())
            .eqIfText(FuDictDiet::getStatus, bo.getStatus())
            .betweenParams(FuDictDiet::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuDictDiet::getCreateTime)
            .build();
    }

    /**
     * 新增饮食字典
     *
     * @param bo 饮食字典
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuDictDietBo bo) {
        FuDictDiet add = MapstructUtils.convert(bo, FuDictDiet.class);
        validEntityBeforeSave(add);
        boolean flag = dictDietMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改饮食字典
     *
     * @param bo 饮食字典
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuDictDietBo bo) {
        FuDictDiet update = MapstructUtils.convert(bo, FuDictDiet.class);
        validEntityBeforeSave(update);
        return dictDietMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuDictDiet entity) {
    }

    /**
     * 校验并批量删除饮食字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return dictDietMapper.deleteByIds(ids) > 0;
    }
}
