package org.dromara.followup.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 双向转诊
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_referral")
public class FuReferral extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    private Long patientId;
    private String patientName;
    /** 方向 UP 上转 / DOWN 下转 */
    private String direction;
    /** 绿色通道（Y/N） */
    private String greenChannel;
    /** 转出机构 */
    private String fromOrg;
    /** 转出科室 */
    private String fromDept;
    /** 转入机构 */
    private String toOrg;
    /** 转入科室 */
    private String toDept;
    /** 转诊指征（如 腰痛红旗征 / 共病高风险 / 重度抑郁 / 病情稳定下转） */
    private String indication;
    /** 转诊原因 / 病情摘要 */
    private String reason;
    /** 交接内容（量表得分、风险分层、用药、注意事项） */
    private String handover;
    /** 关联风险评估 */
    private Long assessmentId;
    /** 来源 AUTO 自动 / MANUAL 手工 */
    private String source;
    /** 状态 PENDING 待接收 / ACCEPTED 已接收 / VISITED 已就诊 / CLOSED 已闭环 / REJECTED 已拒绝 / CANCELLED 已撤销 */
    private String status;
    private String applicantName;
    private LocalDateTime applyTime;
    private String receiverName;
    private LocalDateTime receiveTime;
    /** 预约 / 实际就诊时间 */
    private LocalDateTime visitTime;
    /** 就诊结果（诊断与处置） */
    private String visitResult;
    /** 回转要求 / 下转随访要求 */
    private String followAdvice;
    /** 下转后社区接续随访计划 */
    private Long followPlanId;
    private LocalDateTime closeTime;
    /** 拒绝 / 撤销原因 */
    private String rejectReason;
    /** 操作留痕 JSON：[{time, user, action, note}] */
    private String timeline;
}
