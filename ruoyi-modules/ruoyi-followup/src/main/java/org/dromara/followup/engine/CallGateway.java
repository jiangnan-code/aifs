package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuTask;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 语音呼叫网关适配。
 * <p>
 * 系统不绑定任何线路厂商：向呼叫平台（FreeSWITCH / 运营商 AI 外呼平台 / 讯飞等）下发外呼指令，
 * 平台接通后通过开放接口 {@code /followup/open/call/start}、{@code /turn}、{@code /status}
 * 以“ASR 文本进、TTS 文本出”的方式驱动对话引擎。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CallGateway {

    private final FollowupProperties properties;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public boolean enabled() {
        FollowupProperties.Call call = properties.getCall();
        return "http".equalsIgnoreCase(call.getGateway()) && StringUtils.isNotBlank(call.getGatewayUrl());
    }

    /**
     * 下发外呼。
     *
     * @return 是否已被呼叫平台受理
     */
    public boolean dial(FuTask task, FuPatient patient) {
        if (!enabled()) {
            return false;
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("taskId", String.valueOf(task.getId()));
            body.put("phone", patient.getPhone());
            body.put("patientName", patient.getPatientName());
            body.put("callerTag", properties.getHospitalName() + "随访中心");
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(properties.getCall().getGatewayUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.toJsonString(body)));
            if (StringUtils.isNotBlank(properties.getCall().getGatewayToken())) {
                b.header("Authorization", "Bearer " + properties.getCall().getGatewayToken());
            }
            HttpResponse<String> resp = httpClient.send(b.build(), HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() / 100 == 2;
        } catch (Exception e) {
            log.warn("外呼下发失败 task={} : {}", task.getId(), e.getMessage());
            return false;
        }
    }
}
