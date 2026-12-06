package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuPatientService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

/**
 * 患者Service业务层处理
 * <p>
 * 平台层患者唯一：优先按身份证号匹配，其次按"姓名+手机号"匹配；医生只能看到自己绑定的患者。
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuPatientServiceImpl implements IFuPatientService {

    private final FuPatientMapper patientMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuPatientArchiveMapper archiveMapper;
    private final FuProjectGroupMapper groupMapper;
    private final FuFollowupTaskMapper taskMapper;
    private final FollowupContext context;

    @Override
    public FuPatientVo queryById(Long id) {
        context.checkPatientAccess(id);
        FuPatientVo vo = patientMapper.selectVoById(id);
        if (vo != null) {
            fill(List.of(vo), context.doctorScope());
        }
        return vo;
    }

    @Override
    public PageResult<FuPatientVo> queryPageList(FuPatientBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuPatient> lqw = buildQueryWrapper(bo);
        Page<FuPatientVo> result = patientMapper.selectVoPage(pageQuery.build(), lqw);
        fill(result.getRecords(), context.doctorScope());
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<FuPatientVo> queryList(FuPatientBo bo) {
        List<FuPatientVo> list = patientMapper.selectVoList(buildQueryWrapper(bo));
        fill(list, context.doctorScope());
        return list;
    }

    /**
     * 查询条件。params 支持：
     * tab=all/month/unassigned（全部/本月新增/待分配），projectId、groupId（按项目/组别筛选），keyword（姓名或手机号）
     */
    private LambdaQueryWrapper<FuPatient> buildQueryWrapper(FuPatientBo bo) {
        Map<String, Object> params = bo.getParams();
        Long doctorId = context.doctorScope();
        String tab = Objects.toString(params.get("tab"), "all");
        Long projectId = toLong(params.get("projectId"));
        Long groupId = toLong(params.get("groupId"));
        String keyword = Objects.toString(params.getOrDefault("keyword", ""), "");
        StringBuilder bind = new StringBuilder("select patient_id from fu_patient_doctor where del_flag = '0' and bind_status = '0'");
        boolean needBind = false;
        if (doctorId != null) {
            bind.append(" and doctor_id = ").append(doctorId);
            needBind = true;
        }
        if (projectId != null) {
            bind.append(" and project_id = ").append(projectId);
            needBind = true;
        }
        if (groupId != null) {
            bind.append(" and group_id = ").append(groupId);
            needBind = true;
        }
        if ("unassigned".equals(tab)) {
            bind.append(" and group_id is null");
            needBind = true;
        }
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        return QueryBuilder.lambda(FuPatient.class)
            .likeIfText(FuPatient::getName, bo.getName())
            .eqIfText(FuPatient::getGender, bo.getGender())
            .likeIfText(FuPatient::getPhone, bo.getPhone())
            .likeIfText(FuPatient::getDiseaseInfo, bo.getDiseaseInfo())
            .eqIfText(FuPatient::getSource, bo.getSource())
            .eqIfPresent(FuPatient::getUserId, bo.getUserId())
            .and(StringUtils.isNotBlank(keyword), w -> w.like(FuPatient::getName, keyword).or().like(FuPatient::getPhone, keyword))
            .inSql(needBind, FuPatient::getId, bind.toString())
            .ge("month".equals(tab), FuPatient::getCreateTime, monthStart.atStartOfDay())
            .betweenParams(FuPatient::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuPatient::getCreateTime)
            .build();
    }

    private static Long toLong(Object o) {
        if (o == null || StringUtils.isBlank(o.toString())) {
            return null;
        }
        try {
            return Long.valueOf(o.toString());
        } catch (NumberFormatException e) {
            throw new ServiceException("参数格式不正确");
        }
    }

    /**
     * 填充年龄、组别、加入时间、随访次数等派生字段
     */
    private void fill(List<FuPatientVo> list, Long doctorId) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> ids = StreamUtils.toList(list, FuPatientVo::getId);
        List<FuPatientDoctor> binds = patientDoctorMapper.selectList(QueryBuilder.lambda(FuPatientDoctor.class)
            .in(FuPatientDoctor::getPatientId, ids)
            .eqIfPresent(FuPatientDoctor::getDoctorId, doctorId)
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .orderByDesc(FuPatientDoctor::getBindTime)
            .build());
        Map<Long, FuPatientDoctor> bindMap = new HashMap<>();
        for (FuPatientDoctor b : binds) {
            bindMap.putIfAbsent(b.getPatientId(), b);
        }
        Set<Long> groupIds = StreamUtils.toSet(binds, FuPatientDoctor::getGroupId);
        groupIds.remove(null);
        Map<Long, String> groupNames = groupIds.isEmpty() ? Map.of()
            : StreamUtils.toMap(groupMapper.selectByIds(groupIds), FuProjectGroup::getId, FuProjectGroup::getGroupName);
        for (FuPatientVo vo : list) {
            if (vo.getBirthDate() != null) {
                vo.setAge(Period.between(vo.getBirthDate(), LocalDate.now()).getYears());
            }
            FuPatientDoctor b = bindMap.get(vo.getId());
            if (b != null) {
                vo.setBindTime(b.getBindTime());
                vo.setGroupName(b.getGroupId() == null ? null : groupNames.get(b.getGroupId()));
            }
            vo.setFollowupCount(taskMapper.selectCount(QueryBuilder.lambda(FuFollowupTask.class)
                .eq(FuFollowupTask::getPatientId, vo.getId())
                .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_DONE)
                .build()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(FuPatientBo bo) {
        FuPatient add = MapstructUtils.convert(bo, FuPatient.class);
        FuPatient exist = findExisting(add.getIdCard(), add.getName(), add.getPhone());
        if (exist != null) {
            throw new ServiceException("患者【" + exist.getName() + "】已存在，请直接绑定");
        }
        computeBmi(add);
        add.setSource(StringUtils.blankToDefault(add.getSource(), FollowupConstants.SOURCE_DOCTOR));
        boolean flag = patientMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            bindToCurrentDoctor(add.getId(), toLong(bo.getParams().get("projectId")));
        }
        return flag;
    }

    /**
     * 医生新增患者后自动绑定到当前医生（待分配）
     */
    private void bindToCurrentDoctor(Long patientId, Long projectId) {
        FuDoctor doctor = context.currentDoctor();
        if (doctor != null) {
            bind(patientId, doctor.getUserId(), projectId, FollowupConstants.SOURCE_DOCTOR);
        }
    }

    @Override
    public Boolean updateByBo(FuPatientBo bo) {
        context.checkPatientAccess(bo.getId());
        FuPatient update = MapstructUtils.convert(bo, FuPatient.class);
        FuPatient exist = findExisting(update.getIdCard(), update.getName(), update.getPhone());
        if (exist != null && !exist.getId().equals(update.getId())) {
            throw new ServiceException("与患者【" + exist.getName() + "】信息重复");
        }
        computeBmi(update);
        return patientMapper.updateById(update) > 0;
    }

    @Override
    public FuPatient findExisting(String idCard, String name, String phone) {
        if (StringUtils.isNotBlank(idCard)) {
            FuPatient p = patientMapper.selectOne(QueryBuilder.lambda(FuPatient.class).eq(FuPatient::getIdCard, idCard).build(), false);
            if (p != null) {
                return p;
            }
        }
        if (StringUtils.isAnyBlank(name, phone)) {
            return null;
        }
        return patientMapper.selectOne(QueryBuilder.lambda(FuPatient.class)
            .eq(FuPatient::getName, name)
            .eq(FuPatient::getPhone, phone)
            .build(), false);
    }

    @Override
    public void computeBmi(FuPatient p) {
        if (p.getHeight() != null && p.getWeight() != null && p.getHeight().signum() > 0) {
            BigDecimal m = p.getHeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            p.setBmi(p.getWeight().divide(m.multiply(m), 2, RoundingMode.HALF_UP));
        }
    }

    @Override
    public FuPatientDoctor bind(Long patientId, Long doctorUserId, Long projectId, String source) {
        FuPatientDoctor exist = patientDoctorMapper.selectOne(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, patientId)
            .eq(FuPatientDoctor::getDoctorId, doctorUserId)
            .and(projectId != null, w -> w.eq(FuPatientDoctor::getProjectId, projectId).or().isNull(FuPatientDoctor::getProjectId))
            .last("limit 1")
            .build(), false);
        if (exist != null) {
            if (!FollowupConstants.BIND_ON.equals(exist.getBindStatus()) || (exist.getProjectId() == null && projectId != null)) {
                FuPatientDoctor update = new FuPatientDoctor();
                update.setId(exist.getId());
                update.setBindStatus(FollowupConstants.BIND_ON);
                update.setProjectId(projectId == null ? exist.getProjectId() : projectId);
                update.setBindTime(LocalDateTime.now());
                patientDoctorMapper.updateById(update);
            }
            return exist;
        }
        FuPatientDoctor b = new FuPatientDoctor();
        b.setPatientId(patientId);
        b.setDoctorId(doctorUserId);
        b.setProjectId(projectId);
        b.setBindStatus(FollowupConstants.BIND_ON);
        b.setBindTime(LocalDateTime.now());
        b.setSource(source);
        patientDoctorMapper.insert(b);
        return b;
    }

    @Override
    public Map<String, Long> tabCount() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (String tab : List.of("all", "month", "unassigned")) {
            FuPatientBo bo = new FuPatientBo();
            bo.getParams().put("tab", tab);
            result.put(tab, patientMapper.selectCount(buildQueryWrapper(bo)));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            boolean hasTask = taskMapper.exists(QueryBuilder.lambda(FuFollowupTask.class)
                .in(FuFollowupTask::getPatientId, ids)
                .eq(FuFollowupTask::getStatus, FollowupConstants.TASK_DONE)
                .build());
            if (hasTask) {
                throw new ServiceException("患者已有随访数据，不允许删除");
            }
            ids.forEach(context::checkPatientAccess);
        }
        patientDoctorMapper.delete(QueryBuilder.lambda(FuPatientDoctor.class).in(FuPatientDoctor::getPatientId, ids).build());
        archiveMapper.delete(QueryBuilder.lambda(FuPatientArchive.class).in(FuPatientArchive::getPatientId, ids).build());
        return patientMapper.deleteByIds(ids) > 0;
    }
}
