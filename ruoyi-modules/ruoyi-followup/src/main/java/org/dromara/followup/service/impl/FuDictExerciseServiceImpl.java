package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuDictExercise;
import org.dromara.followup.domain.bo.FuDictExerciseBo;
import org.dromara.followup.domain.vo.FuDictExerciseVo;
import org.dromara.followup.mapper.FuDictExerciseMapper;
import org.dromara.followup.service.IFuDictExerciseService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 运动字典Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuDictExerciseServiceImpl implements IFuDictExerciseService {

    private final FuDictExerciseMapper dictExerciseMapper;

    /**
     * 查询运动字典
     *
     * @param id 主键
     * @return 运动字典
     */
    @Override
    public FuDictExerciseVo queryById(Long id) {
        return dictExerciseMapper.selectVoById(id);
    }

    /**
     * 分页查询运动字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 运动字典分页列表
     */
    @Override
    public PageResult<FuDictExerciseVo> queryPageList(FuDictExerciseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuDictExercise> lqw = buildQueryWrapper(bo);
        Page<FuDictExerciseVo> result = dictExerciseMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的运动字典列表
     *
     * @param bo 查询条件
     * @return 运动字典列表
     */
    @Override
    public List<FuDictExerciseVo> queryList(FuDictExerciseBo bo) {
        return dictExerciseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuDictExercise> buildQueryWrapper(FuDictExerciseBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuDictExercise.class)
            .likeIfText(FuDictExercise::getExerciseName, bo.getExerciseName())
            .eqIfText(FuDictExercise::getStatus, bo.getStatus())
            .betweenParams(FuDictExercise::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuDictExercise::getCreateTime)
            .build();
    }

    /**
     * 新增运动字典
     *
     * @param bo 运动字典
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuDictExerciseBo bo) {
        FuDictExercise add = MapstructUtils.convert(bo, FuDictExercise.class);
        validEntityBeforeSave(add);
        boolean flag = dictExerciseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改运动字典
     *
     * @param bo 运动字典
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuDictExerciseBo bo) {
        FuDictExercise update = MapstructUtils.convert(bo, FuDictExercise.class);
        validEntityBeforeSave(update);
        return dictExerciseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuDictExercise entity) {
    }

    /**
     * 校验并批量删除运动字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return dictExerciseMapper.deleteByIds(ids) > 0;
    }
}
