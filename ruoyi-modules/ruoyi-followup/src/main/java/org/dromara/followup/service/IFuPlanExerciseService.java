package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanExerciseBo;
import org.dromara.followup.domain.vo.FuPlanExerciseVo;

import java.util.Collection;
import java.util.List;

/**
 * 运动方案Service接口
 *
 * @author followup
 */
public interface IFuPlanExerciseService {

    /**
     * 查询运动方案
     *
     * @param id 主键
     * @return 运动方案
     */
    FuPlanExerciseVo queryById(Long id);

    /**
     * 分页查询运动方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 运动方案分页列表
     */
    PageResult<FuPlanExerciseVo> queryPageList(FuPlanExerciseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的运动方案列表
     *
     * @param bo 查询条件
     * @return 运动方案列表
     */
    List<FuPlanExerciseVo> queryList(FuPlanExerciseBo bo);

    /**
     * 新增运动方案
     *
     * @param bo 运动方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPlanExerciseBo bo);

    /**
     * 修改运动方案
     *
     * @param bo 运动方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPlanExerciseBo bo);

    /**
     * 校验并批量删除运动方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
