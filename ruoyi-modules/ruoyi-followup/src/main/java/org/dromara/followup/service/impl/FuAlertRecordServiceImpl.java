package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuAlertRecord;
import org.dromara.followup.domain.bo.FuAlertRecordBo;
import org.dromara.followup.domain.vo.FuAlertRecordVo;
import org.dromara.followup.mapper.FuAlertRecordMapper;
import org.dromara.followup.service.IFuAlertRecordService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 预警记录Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuAlertRecordServiceImpl implements IFuAlertRecordService {

    private final FuAlertRecordMapper alertRecordMapper;
    private final FollowupContext context;

    /**
     * 查询预警记录
     *
     * @param id 主键
     * @return 预警记录
     */
    @Override
    public FuAlertRecordVo queryById(Long id) {
        return alertRecordMapper.selectVoById(id);
    }

    /**
     * 分页查询预警记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 预警记录分页列表
     */
    @Override
    public PageResult<FuAlertRecordVo> queryPageList(FuAlertRecordBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuAlertRecord> lqw = buildQueryWrapper(bo);
        Page<FuAlertRecordVo> result = alertRecordMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的预警记录列表
     *
     * @param bo 查询条件
     * @return 预警记录列表
     */
    @Override
    public List<FuAlertRecordVo> queryList(FuAlertRecordBo bo) {
        return alertRecordMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuAlertRecord> buildQueryWrapper(FuAlertRecordBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuAlertRecord.class)
            .eqIfPresent(FuAlertRecord::getPatientId, bo.getPatientId())
            .eqIfPresent(FuAlertRecord::getDoctorId, context.doctorScope() != null ? context.doctorScope() : bo.getDoctorId())
            .eqIfPresent(FuAlertRecord::getRuleId, bo.getRuleId())
            .eqIfText(FuAlertRecord::getLevel, bo.getLevel())
            .eqIfText(FuAlertRecord::getHandleStatus, bo.getHandleStatus())
            .betweenParams(FuAlertRecord::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuAlertRecord::getCreateTime)
            .build();
    }

    /**
     * 新增预警记录
     *
     * @param bo 预警记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuAlertRecordBo bo) {
        FuAlertRecord add = MapstructUtils.convert(bo, FuAlertRecord.class);
        validEntityBeforeSave(add);
        boolean flag = alertRecordMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改预警记录
     *
     * @param bo 预警记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuAlertRecordBo bo) {
        FuAlertRecord update = MapstructUtils.convert(bo, FuAlertRecord.class);
        validEntityBeforeSave(update);
        return alertRecordMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuAlertRecord entity) {
    }

    /**
     * 校验并批量删除预警记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return alertRecordMapper.deleteByIds(ids) > 0;
    }

    @Override
    public void handle(Long id, String handleStatus, String note) {
        FuAlertRecord alert = alertRecordMapper.selectById(id);
        if (alert == null) {
            throw new ServiceException("预警记录不存在");
        }
        context.checkPatientAccess(alert.getPatientId());
        FuAlertRecord update = new FuAlertRecord();
        update.setId(id);
        update.setHandleStatus(handleStatus);
        update.setHandleNote(note);
        update.setHandlerId(LoginHelper.getUserId());
        update.setHandleTime(LocalDateTime.now());
        alertRecordMapper.updateById(update);
    }
}
