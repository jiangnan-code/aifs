package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuFormBo;
import org.dromara.followup.domain.vo.FuFormVo;

import java.util.Collection;
import java.util.List;

/**
 * 随访表单服务
 */
public interface IFuFormService {

    FuFormVo queryById(Long id);

    PageResult<FuFormVo> queryPageList(FuFormBo bo, PageQuery pageQuery);

    List<FuFormVo> queryList(FuFormBo bo);

    Boolean insertByBo(FuFormBo bo);

    Boolean updateByBo(FuFormBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids);
}
