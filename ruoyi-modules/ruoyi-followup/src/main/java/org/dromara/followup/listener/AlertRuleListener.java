package org.dromara.followup.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.engine.FormValidator;
import org.dromara.followup.event.FormSubmittedEvent;
import org.dromara.followup.mapper.*;
import org.dromara.followup.support.RemindSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据监测与预警：表单提交（事务提交）后异步匹配预警规则，命中后记录预警并提醒负责医生
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AlertRuleListener {

    private static final String[] LEVEL_NAMES = {"", "提示", "警告", "危急"};

    private final FuAlertRuleMapper ruleMapper;
    private final FuAlertRecordMapper alertMapper;
    private final FuFormRecordValueMapper valueMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuPatientMapper patientMapper;
    private final FuRemindMapper remindMapper;
    private final RemindSender remindSender;

    /**
     * 评估预警规则
     *
     * @param event 表单提交事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onSubmitted(FormSubmittedEvent event) {
        try {
            evaluate(event);
        } catch (Exception e) {
            log.error("预警规则评估失败 recordId={}", event.recordId(), e);
        }
    }

    private void evaluate(FormSubmittedEvent event) {
        List<FuAlertRule> rules = ruleMapper.selectList(QueryBuilder.lambda(FuAlertRule.class)
            .eq(FuAlertRule::getStatus, FollowupConstants.ENABLE)
            .and(w -> w.isNull(FuAlertRule::getFormId).or().eq(FuAlertRule::getFormId, event.formId()))
            .and(w -> w.isNull(FuAlertRule::getProjectId).or().eq(FuAlertRule::getProjectId, event.projectId()))
            .build());
        if (rules.isEmpty()) {
            return;
        }
        List<FuFormRecordValue> values = valueMapper.selectList(QueryBuilder.lambda(FuFormRecordValue.class)
            .eq(FuFormRecordValue::getRecordId, event.recordId()).build());
        List<FuPatientDoctor> doctors = patientDoctorMapper.selectList(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, event.patientId())
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .eqIfPresent(FuPatientDoctor::getProjectId, event.projectId())
            .build());
        FuPatient patient = patientMapper.selectById(event.patientId());
        for (FuAlertRule rule : rules) {
            for (FuFormRecordValue v : values) {
                if (!rule.getVarCode().equals(v.getVarCode()) || !hit(rule, v)) {
                    continue;
                }
                String value = v.getValueNum() != null ? v.getValueNum().stripTrailingZeros().toPlainString() : v.getValueText();
                for (FuPatientDoctor d : doctors) {
                    FuAlertRecord alert = new FuAlertRecord();
                    alert.setPatientId(event.patientId());
                    alert.setDoctorId(d.getDoctorId());
                    alert.setRuleId(rule.getId());
                    alert.setRecordId(event.recordId());
                    alert.setRuleName(rule.getRuleName());
                    alert.setVarCode(rule.getVarCode());
                    alert.setValue(value);
                    alert.setLevel(rule.getLevel());
                    alert.setHandleStatus(FollowupConstants.ALERT_WAIT);
                    alertMapper.insert(alert);
                    FuRemind remind = new FuRemind();
                    remind.setPatientId(event.patientId());
                    remind.setUserId(d.getDoctorId());
                    remind.setRemindType(FollowupConstants.REMIND_ALERT);
                    remind.setBizId(alert.getId());
                    remind.setRemindTime(LocalDateTime.now());
                    remind.setTitle("患者预警-" + levelName(rule.getLevel()));
                    remind.setContent((patient == null ? "" : patient.getName()) + "：" + rule.getRuleName() + "，当前值 " + value);
                    boolean sent = remindSender.send(remind);
                    remind.setSendStatus(sent ? FollowupConstants.SEND_DONE : FollowupConstants.SEND_FAIL);
                    remind.setSendTime(sent ? LocalDateTime.now() : null);
                    remindMapper.insert(remind);
                }
            }
        }
    }

    private static String levelName(String level) {
        int i = StringUtils.isNumeric(level) ? Integer.parseInt(level) : 0;
        return i > 0 && i < LEVEL_NAMES.length ? LEVEL_NAMES[i] : "预警";
    }

    /**
     * 判断是否命中：数值变量按数值比较，其它按字符串比较（仅 eq/ne）
     */
    static boolean hit(FuAlertRule rule, FuFormRecordValue v) {
        String op = rule.getOperator();
        if (v.getValueNum() != null) {
            BigDecimal threshold = FormValidator.toNumber(rule.getThreshold());
            if (threshold == null) {
                return false;
            }
            int c = v.getValueNum().compareTo(threshold);
            return switch (op) {
                case "gt" -> c > 0;
                case "ge" -> c >= 0;
                case "lt" -> c < 0;
                case "le" -> c <= 0;
                case "eq" -> c == 0;
                case "ne" -> c != 0;
                default -> false;
            };
        }
        String text = StringUtils.blankToDefault(v.getValueText(), "");
        return switch (op) {
            case "eq" -> text.equals(rule.getThreshold());
            case "ne" -> !text.equals(rule.getThreshold());
            case "contains" -> text.contains(rule.getThreshold());
            default -> false;
        };
    }
}
