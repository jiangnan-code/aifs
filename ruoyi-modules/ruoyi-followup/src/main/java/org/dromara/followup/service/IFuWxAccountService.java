package org.dromara.followup.service;

import org.dromara.system.domain.SysUser;

/**
 * 微信小程序账号服务
 *
 * @author followup
 */
public interface IFuWxAccountService {

    /**
     * 获取小程序密钥
     *
     * @param appid 小程序 appid
     * @return appsecret
     */
    String appSecret(String appid);

    /**
     * 按 openid 查找或自动注册系统账号（医生端/患者端各自独立账号）
     *
     * @param appid       小程序 appid
     * @param openid      openid
     * @param unionid     unionid（可空）
     * @param accountType doctor/patient
     * @return 系统用户
     */
    SysUser loadOrRegister(String appid, String openid, String unionid, String accountType);
}
