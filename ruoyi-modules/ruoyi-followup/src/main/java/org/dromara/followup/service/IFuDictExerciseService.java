package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuDictExerciseBo;
import org.dromara.followup.domain.vo.FuDictExerciseVo;

import java.util.Collection;
import java.util.List;

/**
 * 运动字典Service接口
 *
 * @author followup
 */
public interface IFuDictExerciseService {

    /**
     * 查询运动字典
     *
     * @param id 主键
     * @return 运动字典
     */
    FuDictExerciseVo queryById(Long id);

    /**
     * 分页查询运动字典列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 运动字典分页列表
     */
    PageResult<FuDictExerciseVo> queryPageList(FuDictExerciseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的运动字典列表
     *
     * @param bo 查询条件
     * @return 运动字典列表
     */
    List<FuDictExerciseVo> queryList(FuDictExerciseBo bo);

    /**
     * 新增运动字典
     *
     * @param bo 运动字典
     * @return 是否新增成功
     */
    Boolean insertByBo(FuDictExerciseBo bo);

    /**
     * 修改运动字典
     *
     * @param bo 运动字典
     * @return 是否修改成功
     */
    Boolean updateByBo(FuDictExerciseBo bo);

    /**
     * 校验并批量删除运动字典信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
