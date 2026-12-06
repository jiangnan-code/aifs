package org.dromara.followup.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.enums.PushSourceEnum;
import org.dromara.common.core.enums.PushTypeEnum;
import org.dromara.system.api.domain.PushPayloadDTO;
import org.dromara.followup.domain.FuRemind;
import org.dromara.system.api.MessageService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 提醒发送器：默认通过系统消息中心（站内信 + SSE/WebSocket 实时推送）送达。
 * <p>
 * 小程序订阅消息、短信等渠道可在此扩展（需配置微信模板ID或短信模板）。
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RemindSender {

    private final MessageService messageService;

    /**
     * 发送提醒
     *
     * @param remind 提醒
     * @return 是否发送成功
     */
    public boolean send(FuRemind remind) {
        if (remind.getUserId() == null) {
            // 患者尚未注册小程序账号，无法送达
            return false;
        }
        try {
            PushPayloadDTO payload = PushPayloadDTO.of(PushTypeEnum.MESSAGE, PushSourceEnum.BACKEND,
                "【" + remind.getTitle() + "】" + remind.getContent(),
                Map.of("remindType", remind.getRemindType(), "bizId", String.valueOf(remind.getBizId())),
                path(remind));
            messageService.publishMessage(List.of(remind.getUserId()), payload);
            return true;
        } catch (Exception e) {
            log.warn("随访提醒发送失败 id={}：{}", remind.getId(), e.getMessage());
            return false;
        }
    }

    private static String path(FuRemind remind) {
        return switch (remind.getRemindType()) {
            case "followup" -> "/followup/task?taskId=" + remind.getBizId();
            case "education" -> "/followup/article?id=" + remind.getBizId();
            case "alert" -> "/followup/alertRecord?patientId=" + remind.getPatientId();
            default -> null;
        };
    }
}
