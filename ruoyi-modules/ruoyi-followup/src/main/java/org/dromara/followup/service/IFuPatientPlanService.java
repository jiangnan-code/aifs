package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPatientPlanBo;
import org.dromara.followup.domain.vo.FuPatientPlanVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.dromara.followup.domain.FuPatientPlan;
import org.dromara.followup.domain.dto.PlanAssignBo;

/**
 * 患者健康方案Service接口
 *
 * @author followup
 */
public interface IFuPatientPlanService {

    /**
     * 查询患者健康方案
     *
     * @param id 主键
     * @return 患者健康方案
     */
    FuPatientPlanVo queryById(Long id);

    /**
     * 分页查询患者健康方案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者健康方案分页列表
     */
    PageResult<FuPatientPlanVo> queryPageList(FuPatientPlanBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的患者健康方案列表
     *
     * @param bo 查询条件
     * @return 患者健康方案列表
     */
    List<FuPatientPlanVo> queryList(FuPatientPlanBo bo);

    /**
     * 新增患者健康方案
     *
     * @param bo 患者健康方案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPatientPlanBo bo);

    /**
     * 修改患者健康方案
     *
     * @param bo 患者健康方案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPatientPlanBo bo);

    /**
     * 校验并批量删除患者健康方案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 分配健康方案（自动生成随访任务）
     */
    FuPatientPlan assign(PlanAssignBo bo);

    /**
     * 切换健康方案（原方案未执行任务取消，按新组别重新生成）
     */
    FuPatientPlan switchPlan(Long id, PlanAssignBo bo);

    /**
     * 取消健康方案
     */
    void cancel(Long id, String reason);

    /**
     * 按状态统计数量（进行中/已取消/已切换）
     */
    Map<String, Long> statusCount();
}
