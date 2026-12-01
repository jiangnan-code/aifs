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
 * 宣教推送记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fu_education_record")
public class FuEducationRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 宣教ID */
    private Long educationId;
    /** 宣教标题（冗余） */
    private String title;
    /** 患者ID */
    private Long patientId;
    /** 患者姓名 */
    private String patientName;
    /** 关联任务 */
    private Long taskId;
    /** 触发来源（OPTION 答案触发 / PLAN 计划节点 / MANUAL 手工） */
    private String source;
    /** 触发说明，如 题目=用药依从性 答案=已停药 */
    private String reason;
    /** 阅读令牌 */
    private String accessToken;
    /** 发送时间 */
    private LocalDateTime sendTime;
    /** 首次阅读时间 */
    private LocalDateTime readTime;
    /** 阅读次数 */
    private Integer readCount;
}
