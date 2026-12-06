package org.dromara.followup.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 随访平台配置
 * <pre>
 * followup:
 *   wx:
 *     apps:
 *       wx1234567890: 小程序密钥   # 医生端小程序
 *       wx0987654321: 小程序密钥   # 患者端小程序
 *   qrcode:
 *     secret: 医生二维码签名密钥
 *     page: pages/bind/index
 * </pre>
 *
 * @author followup
 */
@Data
@Component
@ConfigurationProperties(prefix = "followup")
public class FollowupProperties {

    /**
     * 微信小程序配置
     */
    private Wx wx = new Wx();

    /**
     * 医生二维码配置
     */
    private Qrcode qrcode = new Qrcode();

    /**
     * 微信小程序配置
     */
    @Data
    public static class Wx {
        /**
         * appid -> appsecret
         */
        private Map<String, String> apps = new HashMap<>();
    }

    /**
     * 医生二维码配置
     */
    @Data
    public static class Qrcode {
        /**
         * 二维码 scene 签名密钥（务必修改）
         */
        private String secret = "change-me";

        /**
         * 患者扫码后进入的小程序页面
         */
        private String page = "pages/bind/index";
    }
}
