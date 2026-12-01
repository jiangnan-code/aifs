package org.dromara.followup.mapper;

import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.followup.domain.FuAnswer;
import org.dromara.followup.domain.vo.FuAnswerVo;

/**
 * 随访答案明细（一题一行，便于 SQL 统计与对接） Mapper
 */
public interface FuAnswerMapper extends BaseMapperPlus<FuAnswer, FuAnswerVo> {
}
