package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuAlert;
import org.dromara.followup.domain.bo.FuAlertBo;
import org.dromara.followup.domain.vo.FuAlertVo;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuAlertMapper;
import org.dromara.followup.service.IFuAlertService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常工单服务实现
 */
@RequiredArgsConstructor
@Service
public class FuAlertServiceImpl implements IFuAlertService {

    private final FuAlertMapper alertMapper;

    @Override
    public FuAlertVo queryById(Long id) {
        return alertMapper.selectVoById(id);
    }

    @Override
    public PageResult<FuAlertVo> queryPageList(FuAlertBo bo, PageQuery pageQuery) {
        Page<FuAlertVo> result = alertMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuAlertVo> queryList(FuAlertBo bo) {
        return alertMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuAlert> buildQueryWrapper(FuAlertBo bo) {
        LambdaQueryWrapper<FuAlert> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getPatientId() != null, FuAlert::getPatientId, bo.getPatientId());
        lqw.eq(bo.getRecordId() != null, FuAlert::getRecordId, bo.getRecordId());
        lqw.like(StringUtils.isNotBlank(bo.getPatientName()), FuAlert::getPatientName, bo.getPatientName());
        lqw.eq(StringUtils.isNotBlank(bo.getDeptName()), FuAlert::getDeptName, bo.getDeptName());
        lqw.eq(StringUtils.isNotBlank(bo.getOrgName()), FuAlert::getOrgName, bo.getOrgName());
        lqw.eq(StringUtils.isNotBlank(bo.getAlertLevel()), FuAlert::getAlertLevel, bo.getAlertLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getAlertType()), FuAlert::getAlertType, bo.getAlertType());
        if (StringUtils.isNotBlank(bo.getStatus())) {
            lqw.in(FuAlert::getStatus, List.of(bo.getStatus().split(",")));
        }
        // 未关闭的按级别、到期时间优先
        lqw.last("order by case alert_level when 'HIGH' then 0 when 'MEDIUM' then 1 else 2 end, "
            + "case status when 'OPEN' then 0 when 'PROCESSING' then 1 else 2 end, due_time asc, id desc");
        return lqw;
    }

    @Override
    public Boolean claim(Long id, String handlerName) {
        FuAlert a = require(id);
        if (FuConstants.ALERT_CLOSED.equals(a.getStatus())) {
            throw new ServiceException("工单已关闭");
        }
        a.setStatus(FuConstants.ALERT_PROCESSING);
        a.setHandlerName(handlerName);
        return alertMapper.updateById(a) > 0;
    }

    @Override
    public Boolean handle(Long id, String handlerName, String handleResult) {
        if (StringUtils.isBlank(handleResult)) {
            throw new ServiceException("请填写处置结果");
        }
        FuAlert a = require(id);
        a.setStatus(FuConstants.ALERT_CLOSED);
        a.setHandlerName(handlerName);
        a.setHandleTime(LocalDateTime.now());
        a.setHandleResult(handleResult);
        return alertMapper.updateById(a) > 0;
    }

    private FuAlert require(Long id) {
        FuAlert a = alertMapper.selectById(id);
        if (a == null) {
            throw new ServiceException("工单不存在");
        }
        return a;
    }
}
