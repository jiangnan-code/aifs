package org.dromara.followup.support;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.config.FollowupProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * 医生二维码 scene 编解码。
 * <p>
 * 格式：{医生用户ID(36进制)}-{项目ID(36进制)}-{HMAC前6位}，总长不超过微信 scene 限制的 32 字符，
 * 带签名防止患者篡改医生或项目 ID。
 *
 * @author followup
 */
@Component
@RequiredArgsConstructor
public class DoctorQrCode {

    private final FollowupProperties properties;

    /**
     * 二维码解析结果
     *
     * @param doctorUserId 医生用户ID
     * @param projectId    项目ID（0 表示不限项目）
     */
    public record Scene(Long doctorUserId, Long projectId) {
    }

    /**
     * 生成 scene
     */
    public String encode(Long doctorUserId, Long projectId) {
        String body = Long.toString(doctorUserId, 36) + "-" + Long.toString(projectId == null ? 0L : projectId, 36);
        return body + "-" + sign(body);
    }

    /**
     * 解析并验签 scene
     */
    public Scene decode(String scene) {
        String[] parts = scene == null ? new String[0] : scene.split("-");
        if (parts.length != 3) {
            throw new ServiceException("二维码无效");
        }
        String body = parts[0] + "-" + parts[1];
        if (!sign(body).equals(parts[2])) {
            throw new ServiceException("二维码无效或已被篡改");
        }
        try {
            long pid = Long.parseLong(parts[1], 36);
            return new Scene(Long.parseLong(parts[0], 36), pid == 0 ? null : pid);
        } catch (NumberFormatException e) {
            throw new ServiceException("二维码无效");
        }
    }

    private String sign(String body) {
        HMac mac = new HMac(HmacAlgorithm.HmacSHA256, properties.getQrcode().getSecret().getBytes(StandardCharsets.UTF_8));
        return mac.digestHex(body).substring(0, 6);
    }
}
