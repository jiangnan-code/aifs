package org.dromara.followup.mapper;

import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.followup.domain.FuRiskModel;
import org.dromara.followup.domain.vo.FuRiskModelVo;

/**
 * 风险预测模型（Logistic 回归，系数来自院内建模结果） Mapper
 */
public interface FuRiskModelMapper extends BaseMapperPlus<FuRiskModel, FuRiskModelVo> {
}
