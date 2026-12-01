package org.dromara.followup.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AI 随访配置。
 */
@Data
@ConfigurationProperties(prefix = "followup")
public class FollowupProperties {

    /** 医院名称（话术变量 {hospital}） */
    private String hospitalName = "本院";

    /** 患者自填链接前缀，如 https://fu.xxx.com/fu/h5/ */
    private String publicFormUrl = "http://localhost/fu/h5/";

    /** 患者端智能体地址前缀（前端路由 /fu/app/:token），可配置为公众号菜单 / 模板消息链接 */
    private String publicAppUrl = "http://localhost/fu/app/";

    /** 宣教阅读页地址前缀（前端路由 /fu/edu/:token） */
    private String publicEduUrl = "http://localhost/fu/edu/";

    private Ai ai = new Ai();
    private Scheduler scheduler = new Scheduler();
    private Call call = new Call();
    private Sms sms = new Sms();
    private Open open = new Open();
    private Research research = new Research();
    private Alert alert = new Alert();

    @Data
    public static class Alert {
        /** 同一患者在该时长（小时）内的未关闭工单合并为一张；0 = 不合并 */
        private int mergeHours = 24;
    }

    @Data
    public static class Ai {
        /** 是否启用大模型（关闭时完全使用规则引擎，离线可用） */
        private boolean enabled = false;
        /** OpenAI 兼容接口地址，如 https://api.deepseek.com/v1 或院内 vLLM 地址 */
        private String baseUrl;
        private String apiKey;
        private String model = "deepseek-chat";
        /** 单次调用超时（秒），外呼场景需控制在 3 秒内 */
        private int timeoutSeconds = 8;
        /** 规则引擎置信度低于该值时调用大模型 */
        private double llmThreshold = 0.7;
    }

    @Data
    public static class Scheduler {
        /** 是否启用自动派发 */
        private boolean enabled = true;
        /** 每次派发上限 */
        private int batchSize = 50;
        /** 允许外呼时段 */
        private String callStart = "08:30";
        private String callEnd = "20:00";
        /** 最多外呼次数 */
        private int maxAttempts = 3;
        /** 重拨间隔（分钟） */
        private int retryMinutes = 120;
    }

    @Data
    public static class Call {
        /** 语音网关类型：none（无线路，自动降级为短信自填）/ http（调用外部呼叫平台） */
        private String gateway = "none";
        /** http 网关地址，平台收到后按 /followup/open/call/* 协议回调 */
        private String gatewayUrl;
        private String gatewayToken;
    }

    @Data
    public static class Sms {
        /** sms4j 配置标识，空则仅记录日志 */
        private String configId;
        /** 问卷链接短信模板ID（变量 name/hospital/link） */
        private String templateId;
        /** 通知类短信模板ID（变量 content），用于提醒与宣教 */
        private String noticeTemplateId;
    }

    @Data
    public static class Open {
        /** 开放接口（HIS 推送 / 呼叫平台回调）密钥，空则关闭开放接口 */
        private String apiKey;
    }

    @Data
    public static class Research {
        /** 假名化盐值（务必在生产修改并妥善保管） */
        private String salt = "change-me";
        /** 导出是否仅包含签署科研知情同意的患者 */
        private boolean consentOnly = true;
    }
}
