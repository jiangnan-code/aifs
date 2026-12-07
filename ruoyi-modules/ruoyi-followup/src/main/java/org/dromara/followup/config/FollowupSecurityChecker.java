package org.dromara.followup.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 启动时检查随访模块密钥配置：生产环境（prod）使用默认/弱密钥直接拒绝启动，其他环境告警
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FollowupSecurityChecker implements SmartInitializingSingleton {

    private static final List<String> WEAK = List.of("change-me", "change-me-followup-qrcode", "your-app-secret", "secret", "123456");

    private final FollowupProperties properties;
    private final Environment environment;

    @Override
    public void afterSingletonsInstantiated() {
        List<String> problems = new ArrayList<>();
        String secret = properties.getQrcode().getSecret();
        if (StringUtils.isBlank(secret) || WEAK.contains(secret) || secret.length() < 16) {
            problems.add("followup.qrcode.secret 未修改或长度不足 16 位");
        }
        properties.getWx().getApps().forEach((appid, appSecret) -> {
            if (StringUtils.isBlank(appSecret) || WEAK.contains(appSecret) || appid.startsWith("wx0000")) {
                problems.add("followup.wx.apps 中 " + appid + " 仍为示例配置");
            }
        });
        if (problems.isEmpty()) {
            return;
        }
        String msg = "随访模块密钥配置不安全：" + String.join("；", problems);
        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException(msg);
        }
        log.warn("{}（生产环境将拒绝启动）", msg);
    }
}
