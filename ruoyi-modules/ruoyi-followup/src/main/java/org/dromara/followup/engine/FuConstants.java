package org.dromara.followup.engine;

import java.util.List;

/**
 * 随访常量。
 */
public final class FuConstants {

    private FuConstants() {
    }

    public static final String CH_AI_CALL = "AI_CALL";
    public static final String CH_SMS_FORM = "SMS_FORM";
    public static final String CH_MANUAL = "MANUAL";
    public static final String CH_SIMULATION = "SIMULATION";
    /** 复诊 / 用药 / 检查提醒，只发消息不做问卷 */
    public static final String CH_REMIND = "REMIND";

    public static final String TASK_PENDING = "PENDING";
    public static final String TASK_CALLING = "CALLING";
    public static final String TASK_COMPLETED = "COMPLETED";
    public static final String TASK_NO_ANSWER = "NO_ANSWER";
    public static final String TASK_SMS_SENT = "SMS_SENT";
    public static final String TASK_ESCALATED = "ESCALATED";
    public static final String TASK_CANCELLED = "CANCELLED";
    public static final String TASK_LOST = "LOST";

    /** 任务仍可执行的状态（Arrays.asList：contains(null) 返回 false 而不是抛异常） */
    public static final List<String> TASK_OPEN = java.util.Collections.unmodifiableList(
        java.util.Arrays.asList(TASK_PENDING, TASK_CALLING, TASK_NO_ANSWER, TASK_SMS_SENT));

    public static final String REC_ACTIVE = "ACTIVE";
    public static final String REC_FINISHED = "FINISHED";
    public static final String REC_ESCALATED = "ESCALATED";
    public static final String REC_ABORTED = "ABORTED";

    public static final String RISK_NONE = "NONE";
    public static final String RISK_LOW = "LOW";
    public static final String RISK_MEDIUM = "MEDIUM";
    public static final String RISK_HIGH = "HIGH";

    public static final String ALERT_OPEN = "OPEN";
    public static final String ALERT_PROCESSING = "PROCESSING";
    public static final String ALERT_CLOSED = "CLOSED";

    /** 缺失值编码（科研数据集需区分“不知道”“拒答”“未获取”） */
    public static final String MISSING_UNKNOWN = "UNK";
    public static final String MISSING_REFUSED = "REFUSED";
    public static final String MISSING_NOT_ASKED = "NA";

    /** 身份确认伪题目 */
    public static final String ITEM_IDENTITY = "__identity";

    public static int riskRank(String level) {
        if (level == null) {
            return 0;
        }
        return switch (level) {
            case RISK_HIGH -> 3;
            case RISK_MEDIUM -> 2;
            case RISK_LOW -> 1;
            default -> 0;
        };
    }

    public static String maxRisk(String a, String b) {
        return riskRank(a) >= riskRank(b) ? (a == null ? RISK_NONE : a) : b;
    }
}
