package org.dromara.followup.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.enums.UserType;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuWxAccount;
import org.dromara.followup.mapper.FuWxAccountMapper;
import org.dromara.followup.service.IFuWxAccountService;
import org.dromara.system.domain.SysUser;
import org.dromara.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 微信小程序账号服务：首次授权自动注册 app_user 类型系统账号，后续按 openid 登录
 *
 * @author followup
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FuWxAccountServiceImpl implements IFuWxAccountService {

    private static final Set<String> TYPES = Set.of(FollowupConstants.ACCOUNT_DOCTOR, FollowupConstants.ACCOUNT_PATIENT);

    private final FuWxAccountMapper wxAccountMapper;
    private final SysUserMapper userMapper;
    private final FollowupProperties properties;

    @Override
    public String appSecret(String appid) {
        String secret = properties.getWx().getApps().get(appid);
        if (StringUtils.isBlank(secret)) {
            throw new ServiceException("未配置小程序 " + appid + " 的密钥（followup.wx.apps）");
        }
        return secret;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser loadOrRegister(String appid, String openid, String unionid, String accountType) {
        if (!TYPES.contains(accountType)) {
            throw new ServiceException("账号类型不正确");
        }
        FuWxAccount account = wxAccountMapper.selectOne(QueryBuilder.lambda(FuWxAccount.class)
            .eq(FuWxAccount::getAppid, appid)
            .eq(FuWxAccount::getOpenid, openid)
            .eq(FuWxAccount::getAccountType, accountType)
            .build(), false);
        if (account != null) {
            SysUser user = userMapper.selectById(account.getUserId());
            if (user == null) {
                throw new ServiceException("账号不存在，请联系管理员");
            }
            if (SystemConstants.DISABLE.equals(user.getStatus())) {
                throw new ServiceException("账号已被停用");
            }
            if (StringUtils.isNotBlank(unionid) && StringUtils.isBlank(account.getUnionid())) {
                FuWxAccount update = new FuWxAccount();
                update.setId(account.getId());
                update.setUnionid(unionid);
                wxAccountMapper.updateById(update);
            }
            return user;
        }
        SysUser user = new SysUser();
        user.setUserName(accountType + "_" + IdUtil.getSnowflakeNextIdStr());
        user.setNickName(FollowupConstants.ACCOUNT_DOCTOR.equals(accountType) ? "微信医生" : "微信用户");
        user.setUserType(UserType.APP_USER.getUserType());
        user.setPassword(BCrypt.hashpw(IdUtil.fastSimpleUUID()));
        user.setStatus(SystemConstants.NORMAL);
        user.setRemark("微信小程序自动注册-" + accountType);
        userMapper.insert(user);
        FuWxAccount add = new FuWxAccount();
        add.setAppid(appid);
        add.setOpenid(openid);
        add.setUnionid(unionid);
        add.setUserId(user.getUserId());
        add.setAccountType(accountType);
        wxAccountMapper.insert(add);
        log.info("微信小程序自动注册账号 userId={} type={}", user.getUserId(), accountType);
        return user;
    }
}
