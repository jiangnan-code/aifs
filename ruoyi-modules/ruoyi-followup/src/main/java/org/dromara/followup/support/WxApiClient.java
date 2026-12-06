package org.dromara.followup.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.followup.service.IFuWxAccountService;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/**
 * 微信小程序服务端接口（access_token、无限量小程序码）
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WxApiClient {

    private static final String TOKEN_KEY = "followup:wx:token:";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private final IFuWxAccountService wxAccountService;

    /**
     * 获取 access_token（Redis 缓存，提前 5 分钟过期）
     */
    public String accessToken(String appid) {
        String cached = RedisUtils.getCacheObject(TOKEN_KEY + appid);
        if (cached != null) {
            return cached;
        }
        String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid="
            + URLEncoder.encode(appid, StandardCharsets.UTF_8) + "&secret="
            + URLEncoder.encode(wxAccountService.appSecret(appid), StandardCharsets.UTF_8);
        try {
            HttpResponse<String> resp = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
            Map<String, Object> body = JsonUtils.parseMap(resp.body());
            Object token = body == null ? null : body.get("access_token");
            if (token == null) {
                throw new ServiceException("获取微信 access_token 失败：" + resp.body());
            }
            long expires = Long.parseLong(String.valueOf(body.getOrDefault("expires_in", 7200)));
            RedisUtils.setCacheObject(TOKEN_KEY + appid, token.toString(), Duration.ofSeconds(Math.max(60, expires - 300)));
            return token.toString();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("调用微信接口失败：" + e.getMessage());
        }
    }

    /**
     * 生成无限量小程序码（getwxacodeunlimit）
     *
     * @param appid 患者端小程序 appid
     * @param scene 场景值（最多32字符）
     * @param page  页面路径
     * @return PNG 图片字节
     */
    public byte[] unlimitedCode(String appid, String scene, String page) {
        String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + accessToken(appid);
        String json = JsonUtils.toJsonString(Map.of("scene", scene, "page", page, "check_path", false, "width", 430));
        try {
            HttpResponse<byte[]> resp = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofByteArray());
            String type = resp.headers().firstValue("Content-Type").orElse("");
            if (!type.startsWith("image")) {
                throw new ServiceException("生成小程序码失败：" + new String(resp.body(), StandardCharsets.UTF_8));
            }
            return resp.body();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("调用微信接口失败：" + e.getMessage());
        }
    }
}
