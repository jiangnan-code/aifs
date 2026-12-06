package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuAlertRuleBo;
import org.dromara.followup.domain.vo.FuAlertRuleVo;

import java.util.Collection;
import java.util.List;

/**
 * 预警规则Service接口
 *
 * @author followup
 */
public interface IFuAlertRuleService {

    /**
     * 查询预警规则
     *
     * @param id 主键
     * @return 预警规则
     */
    FuAlertRuleVo queryById(Long id);

    /**
     * 分页查询预警规则列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 预警规则分页列表
     */
    PageResult<FuAlertRuleVo> queryPageList(FuAlertRuleBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的预警规则列表
     *
     * @param bo 查询条件
     * @return 预警规则列表
     */
    List<FuAlertRuleVo> queryList(FuAlertRuleBo bo);

    /**
     * 新增预警规则
     *
     * @param bo 预警规则
     * @return 是否新增成功
     */
    Boolean insertByBo(FuAlertRuleBo bo);

    /**
     * 修改预警规则
     *
     * @param bo 预警规则
     * @return 是否修改成功
     */
    Boolean updateByBo(FuAlertRuleBo bo);

    /**
     * 校验并批量删除预警规则信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
