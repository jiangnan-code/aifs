package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.bo.FuEducationBo;
import org.dromara.followup.domain.vo.FuEducationRecordVo;
import org.dromara.followup.domain.vo.FuEducationVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 健康宣教服务
 */
public interface IFuEducationService {

    FuEducationVo queryById(Long id);

    PageResult<FuEducationVo> queryPageList(FuEducationBo bo, PageQuery pageQuery);

    List<FuEducationVo> queryList(FuEducationBo bo);

    Boolean insertByBo(FuEducationBo bo);

    Boolean updateByBo(FuEducationBo bo);

    Boolean deleteByIds(Collection<Long> ids);

    /**
     * 推送宣教（同一任务同一宣教不重复推送）。
     *
     * @return 新推送条数
     */
    int push(FuPatient patient, Long taskId, Collection<Long> educationIds, String source, String reason);

    PageResult<FuEducationRecordVo> recordPage(Long patientId, Long educationId, PageQuery pageQuery);

    /**
     * 各宣教推送量与阅读率
     */
    List<Map<String, Object>> readStats();

    /**
     * 患者阅读（公开令牌），记录阅读时间与次数
     */
    Map<String, Object> read(String token);
}
