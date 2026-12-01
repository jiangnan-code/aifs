package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OpenAI 兼容协议的大模型客户端。
 * <p>
 * 只做“理解”（结构化抽取、小结），不做“发挥”（诊疗建议）。任何异常都返回空，由调用方回落规则引擎，
 * 保证大模型不可用时随访流程不中断；支持私有化部署的 vLLM / Ollama / 国产模型网关。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmClient {

    private final FollowupProperties properties;

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    public boolean available() {
        FollowupProperties.Ai ai = properties.getAi();
        return ai.isEnabled() && StringUtils.isNotBlank(ai.getBaseUrl());
    }

    /**
     * 对话补全。
     *
     * @param system 系统提示
     * @param user   用户内容
     * @param json   是否要求 JSON 输出
     * @return 模型输出文本
     */
    public Optional<String> chat(String system, String user, boolean json) {
        if (!available()) {
            return Optional.empty();
        }
        FollowupProperties.Ai ai = properties.getAi();
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", ai.getModel());
            body.put("temperature", 0);
            body.put("messages", List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user", "content", user)));
            if (json) {
                body.put("response_format", Map.of("type", "json_object"));
            }
            String url = StringUtils.removeEnd(ai.getBaseUrl(), "/") + "/chat/completions";
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(ai.getTimeoutSeconds()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.toJsonString(body)));
            if (StringUtils.isNotBlank(ai.getApiKey())) {
                builder.header("Authorization", "Bearer " + ai.getApiKey());
            }
            HttpResponse<String> resp = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                log.warn("LLM 调用失败 status={} body={}", resp.statusCode(), StringUtils.substring(resp.body(), 0, 300));
                return Optional.empty();
            }
            JsonNode root = JsonUtils.getJsonMapper().readTree(resp.body());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            return content.isMissingNode() ? Optional.empty() : Optional.of(content.asString());
        } catch (Exception e) {
            log.warn("LLM 调用异常，回落规则引擎: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * 解析模型返回的 JSON（容忍 ```json 包裹）。
     */
    public Optional<JsonNode> chatJson(String system, String user) {
        return chat(system, user, true).map(text -> {
            String t = text.trim();
            int s = t.indexOf('{');
            int e = t.lastIndexOf('}');
            if (s < 0 || e <= s) {
                return null;
            }
            try {
                return JsonUtils.getJsonMapper().readTree(t.substring(s, e + 1));
            } catch (Exception ex) {
                log.warn("LLM JSON 解析失败: {}", ex.getMessage());
                return null;
            }
        });
    }
}
