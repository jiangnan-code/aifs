package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 随访患者服务
 */
public interface IFuPatientService {

    FuPatientVo queryById(Long id);

    PageResult<FuPatientVo> queryPageList(FuPatientBo bo, PageQuery pageQuery);

    List<FuPatientVo> queryList(FuPatientBo bo);

    /**
     * 新增患者，autoEnroll 为 true 时按诊断/科室自动匹配随访计划并生成任务。
     */
    Boolean insertByBo(FuPatientBo bo, boolean autoEnroll);

    Boolean updateByBo(FuPatientBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids);

    /**
     * 手动入组指定计划。
     *
     * @return 生成的任务数
     */
    int enroll(Long patientId, Long planId);

    /**
     * HIS 出院患者同步（按 住院号 + 出院日期 去重）。
     *
     * @return 新增数、更新数、生成任务数
     */
    Map<String, Integer> sync(List<FuPatientBo> list);
}
