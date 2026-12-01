package org.dromara.followup.mapper;

import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.followup.domain.FuCheckin;
import org.dromara.followup.domain.vo.FuCheckinVo;

/**
 * 患者自我管理打卡（疼痛自评 / 用药 / 功能锻炼 / 情绪） Mapper
 */
public interface FuCheckinMapper extends BaseMapperPlus<FuCheckin, FuCheckinVo> {
}
