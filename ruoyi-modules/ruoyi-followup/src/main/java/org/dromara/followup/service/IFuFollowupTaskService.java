package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.vo.FuFollowupTaskVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.dromara.followup.domain.dto.CalendarItemVo;

/**
 * 随访任务Service接口
 *
 * @author followup
 */
public interface IFuFollowupTaskService {

    /**
     * 查询随访任务
     *
     * @param id 主键
     * @return 随访任务
     */
    FuFollowupTaskVo queryById(Long id);

    /**
     * 分页查询随访任务列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 随访任务分页列表
     */
    PageResult<FuFollowupTaskVo> queryPageList(FuFollowupTaskBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的随访任务列表
     *
     * @param bo 查询条件
     * @return 随访任务列表
     */
    List<FuFollowupTaskVo> queryList(FuFollowupTaskBo bo);

    /**
     * 新增随访任务
     *
     * @param bo 随访任务
     * @return 是否新增成功
     */
    Boolean insertByBo(FuFollowupTaskBo bo);

    /**
     * 修改随访任务
     *
     * @param bo 随访任务
     * @return 是否修改成功
     */
    Boolean updateByBo(FuFollowupTaskBo bo);

    /**
     * 校验并批量删除随访任务信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 填充患者姓名、显示状态、显示文案
     */
    void fill(List<FuFollowupTaskVo> list);

    /**
     * 任务日历
     *
     * @param start         开始日期
     * @param end           结束日期
     * @param type          填写方式（1医生 2患者，可空）
     * @param displayStatus 显示状态筛选（done/todo/overdue，可空）
     * @param patientId     患者（可空）
     */
    List<CalendarItemVo> calendar(LocalDate start, LocalDate end, String type, String displayStatus, Long patientId);

    /**
     * 多标签数量：pending待执行 week未来一周待执行 done已执行
     */
    Map<String, Long> tabCount(Long patientId);
}
