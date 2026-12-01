package org.dromara.followup.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 对话轮次。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Turn implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** AI / PATIENT / STAFF / SYSTEM */
    private String role;
    private String text;
    /** 时间戳 yyyy-MM-dd HH:mm:ss */
    private String time;
    /** 本轮所在题目 */
    private String itemCode;
}
