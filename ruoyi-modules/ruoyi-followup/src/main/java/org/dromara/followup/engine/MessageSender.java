package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuTask;
import org.dromara.sms4j.api.SmsBlend;
import org.dromara.sms4j.api.entity.SmsResponse;
import org.dromara.sms4j.core.factory.SmsFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

/**
 * 短信通道：发送患者自填问卷链接（外呼未接通的兜底通道）。
 * 未配置 sms4j 时仅记录日志，便于联调。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageSender {

    private final FollowupProperties properties;

    public String formLink(FuTask task) {
        return properties.getPublicFormUrl() + task.getAccessToken();
    }

    public void sendFormLink(FuPatient patient, FuTask task) {
        if (patient == null || StringUtils.isBlank(patient.getPhone())) {
            throw new ServiceException("患者缺少联系电话");
        }
        String link = formLink(task);
        FollowupProperties.Sms sms = properties.getSms();
        if (StringUtils.isBlank(sms.getConfigId())) {
            log.info("[随访短信-未配置通道] to={} name={} link={}", mask(patient.getPhone()), patient.getPatientName(), link);
            return;
        }
        LinkedHashMap<String, String> vars = new LinkedHashMap<>();
        vars.put("name", patient.getPatientName());
        vars.put("hospital", properties.getHospitalName());
        vars.put("link", link);
        SmsBlend blend = SmsFactory.getSmsBlend(sms.getConfigId());
        if (blend == null) {
            throw new ServiceException("短信通道未配置：" + sms.getConfigId());
        }
        SmsResponse resp = blend.sendMessage(patient.getPhone(), sms.getTemplateId(), vars);
        if (!resp.isSuccess()) {
            log.error("随访短信发送失败 => {}", resp);
            throw new ServiceException("随访短信发送失败");
        }
    }

    /**
     * 发送通知类短信（提醒 / 宣教）。
     */
    public void sendText(FuPatient patient, String content) {
        if (patient == null || StringUtils.isBlank(patient.getPhone())) {
            throw new ServiceException("患者缺少联系电话");
        }
        FollowupProperties.Sms sms = properties.getSms();
        if (StringUtils.isBlank(sms.getConfigId()) || StringUtils.isBlank(sms.getNoticeTemplateId())) {
            log.info("[随访通知-未配置通道] to={} content={}", mask(patient.getPhone()), content);
            return;
        }
        LinkedHashMap<String, String> vars = new LinkedHashMap<>();
        vars.put("content", content);
        SmsBlend blend = SmsFactory.getSmsBlend(sms.getConfigId());
        if (blend == null) {
            throw new ServiceException("短信通道未配置：" + sms.getConfigId());
        }
        SmsResponse resp = blend.sendMessage(patient.getPhone(), sms.getNoticeTemplateId(), vars);
        if (!resp.isSuccess()) {
            log.error("随访通知发送失败 => {}", resp);
            throw new ServiceException("随访通知发送失败");
        }
    }

    private String mask(String phone) {
        return phone.length() >= 7 ? phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4) : phone;
    }
}
