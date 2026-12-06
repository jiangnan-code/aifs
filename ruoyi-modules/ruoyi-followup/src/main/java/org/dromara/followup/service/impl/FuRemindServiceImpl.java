package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuRemind;
import org.dromara.followup.domain.bo.FuRemindBo;
import org.dromara.followup.domain.vo.FuRemindVo;
import org.dromara.followup.mapper.FuRemindMapper;
import org.dromara.followup.service.IFuRemindService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 提醒Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuRemindServiceImpl implements IFuRemindService {

    private final FuRemindMapper remindMapper;
    private final FollowupContext context;

    /**
     * 查询提醒
     *
     * @param id 主键
     * @return 提醒
     */
    @Override
    public FuRemindVo queryById(Long id) {
        return remindMapper.selectVoById(id);
    }

    /**
     * 分页查询提醒列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 提醒分页列表
     */
    @Override
    public PageResult<FuRemindVo> queryPageList(FuRemindBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuRemind> lqw = buildQueryWrapper(bo);
        Page<FuRemindVo> result = remindMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的提醒列表
     *
     * @param bo 查询条件
     * @return 提醒列表
     */
    @Override
    public List<FuRemindVo> queryList(FuRemindBo bo) {
        return remindMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuRemind> buildQueryWrapper(FuRemindBo bo) {
        Map<String, Object> params = bo.getParams();
        String scope = context.patientScopeSql();
        return QueryBuilder.lambda(FuRemind.class)
            .inSql(scope != null, FuRemind::getPatientId, scope)
            .eqIfPresent(FuRemind::getPatientId, bo.getPatientId())
            .eqIfPresent(FuRemind::getUserId, bo.getUserId())
            .eqIfText(FuRemind::getRemindType, bo.getRemindType())
            .eqIfText(FuRemind::getSendStatus, bo.getSendStatus())
            .betweenParams(FuRemind::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuRemind::getCreateTime)
            .build();
    }

    /**
     * 新增提醒
     *
     * @param bo 提醒
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuRemindBo bo) {
        FuRemind add = MapstructUtils.convert(bo, FuRemind.class);
        validEntityBeforeSave(add);
        boolean flag = remindMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改提醒
     *
     * @param bo 提醒
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuRemindBo bo) {
        FuRemind update = MapstructUtils.convert(bo, FuRemind.class);
        validEntityBeforeSave(update);
        return remindMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuRemind entity) {
    }

    /**
     * 校验并批量删除提醒信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return remindMapper.deleteByIds(ids) > 0;
    }
}
