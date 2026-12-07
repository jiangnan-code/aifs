package org.dromara.followup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.lang.Validator;
import cn.hutool.crypto.digest.BCrypt;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.enums.UserType;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.system.domain.SysRole;
import org.dromara.system.domain.SysUser;
import org.dromara.system.domain.SysUserRole;
import org.dromara.system.mapper.SysRoleMapper;
import org.dromara.system.mapper.SysUserMapper;
import org.dromara.system.mapper.SysUserRoleMapper;
import org.dromara.system.service.ISysConfigService;
import org.springframework.transaction.annotation.Transactional;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuDoctor;
import org.dromara.followup.domain.bo.FuDoctorBo;
import org.dromara.followup.domain.vo.FuDoctorVo;
import org.dromara.followup.mapper.FuDoctorMapper;
import org.dromara.followup.service.IFuDoctorService;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.mapper.FuPatientDoctorMapper;
import org.dromara.followup.mapper.FuFollowupTaskMapper;
import org.dromara.followup.domain.FuPatientDoctor;
import org.dromara.followup.domain.FuFollowupTask;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 医生Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class FuDoctorServiceImpl implements IFuDoctorService {

    /** 医生 PC 端角色标识（见 ry_followup.sql） */
    private static final String DOCTOR_ROLE_KEY = "followup_doctor";

    private final FuDoctorMapper doctorMapper;
    private final FuPatientDoctorMapper patientDoctorRefMapper;
    private final FuFollowupTaskMapper followupTaskRefMapper;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final ISysConfigService configService;

    /**
     * 查询医生
     *
     * @param id 主键
     * @return 医生
     */
    @Override
    public FuDoctorVo queryById(Long id) {
        return doctorMapper.selectVoById(id);
    }

    /**
     * 分页查询医生列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 医生分页列表
     */
    @Override
    public PageResult<FuDoctorVo> queryPageList(FuDoctorBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FuDoctor> lqw = buildQueryWrapper(bo);
        Page<FuDoctorVo> result = doctorMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的医生列表
     *
     * @param bo 查询条件
     * @return 医生列表
     */
    @Override
    public List<FuDoctorVo> queryList(FuDoctorBo bo) {
        return doctorMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<FuDoctor> buildQueryWrapper(FuDoctorBo bo) {
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda(FuDoctor.class)
            .eqIfPresent(FuDoctor::getUserId, bo.getUserId())
            .likeIfText(FuDoctor::getName, bo.getName())
            .likeIfText(FuDoctor::getPhone, bo.getPhone())
            .likeIfText(FuDoctor::getHospital, bo.getHospital())
            .likeIfText(FuDoctor::getDept, bo.getDept())
            .eqIfText(FuDoctor::getStatus, bo.getStatus())
            .betweenParams(FuDoctor::getCreateTime, params, "beginCreateTime", "endCreateTime")
            .orderByDesc(FuDoctor::getCreateTime)
            .build();
    }

    /**
     * 新增医生
     *
     * @param bo 医生
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(FuDoctorBo bo) {
        FuDoctor add = MapstructUtils.convert(bo, FuDoctor.class);
        validEntityBeforeSave(add);
        if (add.getUserId() == null) {
            add.setUserId(ensureAccount(add));
            validEntityBeforeSave(add);
        }
        boolean flag = doctorMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改医生
     *
     * @param bo 医生
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(FuDoctorBo bo) {
        FuDoctor update = MapstructUtils.convert(bo, FuDoctor.class);
        validEntityBeforeSave(update);
        return doctorMapper.updateById(update) > 0;
    }

    /**
     * 后台新增医生未指定账号时，按手机号复用已有系统用户，否则创建账号（初始密码取系统参数）并授予随访医生角色
     */
    private Long ensureAccount(FuDoctor doctor) {
        if (StringUtils.isBlank(doctor.getPhone())) {
            throw new ServiceException("未关联系统账号时手机号不能为空");
        }
        if (!Validator.isMobile(doctor.getPhone())) {
            throw new ServiceException("手机号格式不正确");
        }
        SysUser exist = userMapper.selectOne(QueryBuilder.lambda(SysUser.class)
            .eq(SysUser::getUserName, doctor.getPhone()).or().eq(SysUser::getPhoneNumber, doctor.getPhone()).build(), false);
        Long userId;
        if (exist != null) {
            userId = exist.getUserId();
        } else {
            SysUser user = new SysUser();
            user.setUserName(doctor.getPhone());
            user.setNickName(doctor.getName());
            user.setPhoneNumber(doctor.getPhone());
            user.setUserType(UserType.SYS_USER.getUserType());
            user.setPassword(BCrypt.hashpw(StringUtils.blankToDefault(configService.selectConfigByKey("sys.user.initPassword"), "123456")));
            user.setStatus(SystemConstants.NORMAL);
            user.setRemark("随访医生账号（后台新增医生自动创建）");
            userMapper.insert(user);
            userId = user.getUserId();
        }
        SysRole role = roleMapper.selectOne(QueryBuilder.lambda(SysRole.class).eq(SysRole::getRoleKey, DOCTOR_ROLE_KEY).build(), false);
        if (role != null && !userRoleMapper.exists(QueryBuilder.lambda(SysUserRole.class)
            .eq(SysUserRole::getUserId, userId).eq(SysUserRole::getRoleId, role.getRoleId()).build())) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(role.getRoleId());
            userRoleMapper.insert(ur);
        }
        return userId;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FuDoctor entity) {
        if (entity.getUserId() != null && doctorMapper.exists(QueryBuilder.lambda(FuDoctor.class)
            .eq(FuDoctor::getUserId, entity.getUserId())
            .ne(entity.getId() != null, FuDoctor::getId, entity.getId()).build())) {
            throw new ServiceException("该账号已关联医生");
        }
        if (entity.getPhone() != null && doctorMapper.exists(QueryBuilder.lambda(FuDoctor.class)
            .eq(FuDoctor::getPhone, entity.getPhone())
            .ne(entity.getId() != null, FuDoctor::getId, entity.getId()).build())) {
            throw new ServiceException("手机号已被其他医生使用");
        }
    }

    /**
     * 校验并批量删除医生信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<Long> userIds = new java.util.ArrayList<>(StreamUtils.toList(doctorMapper.selectByIds(ids), FuDoctor::getUserId));
            userIds.removeIf(java.util.Objects::isNull);
            if (!userIds.isEmpty() && patientDoctorRefMapper.exists(QueryBuilder.lambda(FuPatientDoctor.class)
                .in(FuPatientDoctor::getDoctorId, userIds).eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON).build())) {
                throw new ServiceException("医生仍有绑定的患者，请先转移或解绑患者");
            }
            if (!userIds.isEmpty() && followupTaskRefMapper.exists(QueryBuilder.lambda(FuFollowupTask.class)
                .in(FuFollowupTask::getDoctorId, userIds).eq(FuFollowupTask::getStatus, FollowupConstants.TASK_PENDING).build())) {
                throw new ServiceException("医生仍有待执行的随访任务，不能删除");
            }
        }
        return doctorMapper.deleteByIds(ids) > 0;
    }
}
