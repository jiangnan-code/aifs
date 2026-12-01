package org.dromara.followup.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目选项。
 */
@Data
public class FormOption implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 选项值（入库编码） */
    private String value;
    /** 选项文字 */
    private String label;
    /** 口语同义词（规则引擎匹配用，如“没有/挺好/还行”） */
    private List<String> keywords = new ArrayList<>();
    /** 分值 */
    private BigDecimal score;
    /** 异常级别（空表示正常；HIGH/MEDIUM/LOW） */
    private String abnormal;
    /** 异常提示 / 建议处置 */
    private String tip;
    /** 选中后跳转题目编码（END = 结束） */
    private String jump;
    /** 选中后推送的宣教ID（随访结束后发送） */
    private List<Long> educationIds = new ArrayList<>();
}
