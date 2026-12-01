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
        alert.setDueTime(LocalDateTime.now().plusHours(switch (level) {
            case FuConstants.RISK_HIGH -> 2;
            case FuConstants.RISK_MEDIUM -> 24;
            default -> 72;
        }));
        alertMapper.insert(alert);
        return alert;
    }
}
