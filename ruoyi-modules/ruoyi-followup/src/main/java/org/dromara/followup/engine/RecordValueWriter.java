package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuFormRecord;
import org.dromara.followup.domain.FuFormRecordValue;
import org.dromara.followup.domain.FuFormVariable;
import org.dromara.followup.mapper.FuFormRecordValueMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 表单记录按变量拆分存储（科研检索、统计、预警、条件规则使用）
 *
 * @author followup
 */
@Component
@RequiredArgsConstructor
public class RecordValueWriter {

    private final FuFormRecordValueMapper recordValueMapper;

    /**
     * 重写记录的变量值
     *
     * @param record    表单记录
     * @param variables 表单变量
     * @param data      表单数据
     */
    public void write(FuFormRecord record, List<FuFormVariable> variables, Map<String, Object> data) {
        recordValueMapper.delete(QueryBuilder.lambda(FuFormRecordValue.class).eq(FuFormRecordValue::getRecordId, record.getId()).build());
        List<FuFormRecordValue> values = new ArrayList<>();
        for (FuFormVariable v : variables) {
            Object value = data.get(v.getVarCode());
            if (value == null || (value instanceof String s && StringUtils.isBlank(s))) {
                continue;
            }
            FuFormRecordValue rv = new FuFormRecordValue();
            rv.setRecordId(record.getId());
            rv.setFormId(record.getFormId());
            rv.setPatientId(record.getPatientId());
            rv.setVarCode(v.getVarCode());
            if ("number".equals(v.getVarType())) {
                rv.setValueNum(FormValidator.toNumber(value));
            } else if ("date".equals(v.getVarType()) || "datetime".equals(v.getVarType())) {
                rv.setValueDate(parseDate(String.valueOf(value)));
                rv.setValueText(String.valueOf(value));
            } else {
                rv.setValueText(value instanceof Collection<?> ? JsonUtils.toJsonString(value)
                    : StringUtils.substring(String.valueOf(value), 0, 2000));
            }
            values.add(rv);
        }
        if (!values.isEmpty()) {
            recordValueMapper.insertBatch(values);
        }
    }

    /**
     * 解析日期（yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss），失败返回 null
     */
    public static LocalDateTime parseDate(String s) {
        try {
            String v = s.trim().replace('/', '-');
            return v.length() <= 10 ? LocalDate.parse(v).atStartOfDay() : LocalDateTime.parse(v.replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
