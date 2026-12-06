package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuFormRecord;
import org.dromara.followup.domain.bo.FuFormRecordBo;
import org.dromara.followup.domain.vo.FuFormRecordVo;
import org.dromara.followup.mapper.FuFormRecordMapper;
import org.dromara.followup.service.IFuFormRecordService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 表单填写记录Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuFormRecordServiceImpl implements IFuFormRecordService {

    private final FuFormRecordMapper formRecordMapper;
    private final FollowupContext context;

    /**
     * 查询表单填写记录
     *
     * @param id 主键
     * @return 表单填写记录
     */
    @Override
    public FuFormRecordVo queryById(Long id) {
        return formRecordMapper.selectVoById(id);
    }

    /**
     * 分页查询表单填写记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 表单填写记录分页列表
     */
    @Override
    public PageResult<FuFormRecordVo> queryPageList(FuFormRecordBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuFormRecord> lqw = buildQueryWrapper(bo);
        Page<FuFormRecordVo> result = formRecordMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的表单填写记录列表
     *
     * @param bo 查询条件
     * @return 表单填写记录列表
     */
    @Override
    public List<FuFormRecordVo> queryList(FuFormRecordBo bo) {
        return formRecordMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuFormRecord> buildQueryWrapper(FuFormRecordBo bo) {
        Map<String, Object> params = bo.getParams();
        String scope = context.patientScopeSql();
        return QueryBuilder.lambda(FuFormRecord.class)
            .inSql(scope != null, FuFormRecord::getPatientId, scope)
            .eqIfPresent(FuFormRecord::getFormId, bo.getFormId())
            .eqIfPresent(FuFormRecord::getPatientId, bo.getPatientId())
            .eqIfPresent(FuFormRecord::getTaskId, bo.getTaskId())
            .eqIfPresent(FuFormRecord::getProjectId, bo.getProjectId())
            .eqIfText(FuFormRecord::getFillBy, bo.getFillBy())
            .eqIfText(FuFormRecord::getStatus, bo.getStatus())
            .eqIfText(FuFormRecord::getValid, bo.getValid())
            .eqIfText(FuFormRecord::getSource, bo.getSource())
            .betweenParams(FuFormRecord::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuFormRecord::getCreateTime)
            .build();
    }

    /**
     * 新增表单填写记录
     *
     * @param bo 表单填写记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(FuFormRecordBo bo) {
        FuFormRecord add = MapstructUtils.convert(bo, FuFormRecord.class);
        validEntityBeforeSave(add);
        boolean flag = formRecordMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改表单填写记录
     *
     * @param bo 表单填写记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuFormRecordBo bo) {
        FuFormRecord update = MapstructUtils.convert(bo, FuFormRecord.class);
        validEntityBeforeSave(update);
        return formRecordMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuFormRecord entity) {
    }

    /**
     * 校验并批量删除表单填写记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return formRecordMapper.deleteByIds(ids) > 0;
    }
}
