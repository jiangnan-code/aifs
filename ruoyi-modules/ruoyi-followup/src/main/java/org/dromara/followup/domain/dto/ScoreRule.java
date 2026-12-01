package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 量表总分分级规则（如 PHQ-9：0-4 无，5-9 轻度，10-14 中度，15-19 中重度，20-27 重度）。
 */
@Data
public class ScoreRule implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private BigDecimal min;
    private BigDecimal max;
    /** 分级名称 */
    private String label;
    /** 异常级别（空=正常，LOW/MEDIUM/HIGH） */
    private String level;
    /** 建议处置 */
    private String tip;
}
