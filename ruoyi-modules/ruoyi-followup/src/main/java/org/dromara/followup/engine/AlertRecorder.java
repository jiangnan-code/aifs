package org.dromara.followup.engine;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.followup.domain.FuAlert;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.mapper.FuAlertMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 异常工单生成（含 SLA 与去重）。
 */
@Component
@RequiredArgsConstructor
public class AlertRecorder {

    private final FuAlertMapper alertMapper;
    private final org.dromara.followup.config.FollowupProperties properties;

    private static int sla(String level) {
        return switch (level) {
            case FuConstants.RISK_HIGH -> 2;
            case FuConstants.RISK_MEDIUM -> 24;
            default -> 72;
        };
    }

    /**
     * 生成工单；同一次随访同一题目同一类型只生成一张。
     */
    public FuAlert raise(FuTask task, Long recordId, String level, String type, String itemCode,
                         String content, String evidence, String suggestion) {
        if (recordId != null) {
            boolean exists = alertMapper.exists(Wrappers.<FuAlert>lambdaQuery()
                .eq(FuAlert::getRecordId, recordId)
                .eq(FuAlert::getAlertType, type)
                .eq(itemCode != null, FuAlert::getItemCode, itemCode)
                .isNull(itemCode == null, FuAlert::getItemCode));
            if (exists) {
                return null;
            }
        }
        // 同一患者在合并时长内已有未关闭工单：合并为一张，内容追加、级别取高、时限取早，减少预警疲劳
        int mergeHours = properties.getAlert().getMergeHours();
        if (mergeHours > 0 && task.getPatientId() != null) {
            FuAlert open = alertMapper.selectOne(Wrappers.<FuAlert>lambdaQuery()
                .eq(FuAlert::getPatientId, task.getPatientId())
                .in(FuAlert::getStatus, FuConstants.ALERT_OPEN, FuConstants.ALERT_PROCESSING)
                .ge(FuAlert::getCreateTime, LocalDateTime.now().minusHours(mergeHours))
                .orderByDesc(FuAlert::getId), false);
            if (open != null) {
                if (open.getContent() != null && open.getContent().contains(content)) {
                    return open;
                }
                open.setContent(org.dromara.common.core.utils.StringUtils.substring(open.getContent() + "；" + content, 0, 500));
                if (evidence != null) {
                    open.setEvidence(org.dromara.common.core.utils.StringUtils.substring(
                        (open.getEvidence() == null ? "" : open.getEvidence() + "；") + evidence, 0, 1000));
                }
                if (suggestion != null && (open.getSuggestion() == null || !open.getSuggestion().contains(suggestion))) {
                    open.setSuggestion(org.dromara.common.core.utils.StringUtils.substring(
                        (open.getSuggestion() == null ? "" : open.getSuggestion() + "；") + suggestion, 0, 500));
                }
                if (FuConstants.riskRank(level) > FuConstants.riskRank(open.getAlertLevel())) {
                    open.setAlertLevel(level);
                    open.setAlertType(type);
                }
                LocalDateTime due = LocalDateTime.now().plusHours(sla(level));
                if (open.getDueTime() == null || due.isBefore(open.getDueTime())) {
                    open.setDueTime(due);
                }
                open.setMergedCount((open.getMergedCount() == null ? 1 : open.getMergedCount()) + 1);
                alertMapper.updateById(open);
                return open;
            }
        }
        FuAlert alert = new FuAlert();
        alert.setPatientId(task.getPatientId());
        alert.setPatientName(task.getPatientName());
        alert.setDeptName(task.getDeptName());
        alert.setOrgName(task.getOrgName());
        alert.setTaskId(task.getId());
        alert.setRecordId(recordId);
        alert.setAlertLevel(level);
        alert.setAlertType(type);
        alert.setItemCode(itemCode);
        alert.setContent(content);
        alert.setEvidence(evidence);
        alert.setSuggestion(suggestion);
        alert.setStatus(FuConstants.ALERT_OPEN);
        alert.setDueTime(LocalDateTime.now().plusHours(sla(level)));
        alert.setMergedCount(1);
        alertMapper.insert(alert);
        return alert;
    }
}
