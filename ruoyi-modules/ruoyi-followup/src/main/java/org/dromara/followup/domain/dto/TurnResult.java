package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 对话引擎单轮输出（供 Web 控制台与语音网关共用）。
 */
@Data
public class TurnResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long recordId;
    /** AI 需要播报的话 */
    private String reply;
    /** 会话状态 ACTIVE / FINISHED / ESCALATED / ABORTED */
    private String state;
    /** 是否需要挂机 */
    private boolean hangup;
    /** 是否需要转人工 */
    private boolean transferToHuman;
    /** 当前题目 */
    private String cursor;
    /** 本轮新识别的答案 */
    private List<Answer> captured = new ArrayList<>();
    /** 本轮触发的预警 */
    private List<String> alerts = new ArrayList<>();
    /** 全部答案 */
    private Map<String, Answer> answers;
    /** 引擎决策说明（调试 / 可解释性） */
    private List<String> trace = new ArrayList<>();
}
