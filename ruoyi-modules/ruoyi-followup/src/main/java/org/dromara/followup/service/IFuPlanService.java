package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPlanBo;
import org.dromara.followup.domain.vo.FuPlanVo;

import java.util.Collection;
import java.util.List;

/**
 * 随访计划服务
 */
public interface IFuPlanService {

    FuPlanVo queryById(Long id);

    PageResult<FuPlanVo> queryPageList(FuPlanBo bo, PageQuery pageQuery);

    List<FuPlanVo> queryList(FuPlanBo bo);

    Boolean insertByBo(FuPlanBo bo);

    Boolean updateByBo(FuPlanBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids);
}
