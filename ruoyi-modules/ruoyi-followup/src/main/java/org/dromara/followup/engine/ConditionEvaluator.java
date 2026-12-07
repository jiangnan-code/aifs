package org.dromara.followup.engine;

import cn.hutool.core.date.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.followup.domain.FuFormRecordValue;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPatientArchive;
import org.dromara.followup.mapper.FuFormRecordValueMapper;
import org.dromara.followup.mapper.FuPatientArchiveMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访方案前置条件/生效条件、组别自动分配规则求值器。
 * <p>
 * 条件使用 SpEL 布尔表达式，在只读的 {@link SimpleEvaluationContext} 中求值（禁止类型引用与方法调用，避免注入风险）。
 * 可用变量：
 * <ul>
 *     <li>#age 年龄（整数）、#gender 性别（0男 1女）、#bmi BMI</li>
 *     <li>#diagnosis 疾病诊断、#diseaseCourse 病程、#complication 并发症（字符串）</li>
 *     <li>#vars['变量编码'] 患者该变量最近一次提交的值（数值变量为 BigDecimal，其余为字符串）</li>
 *     <li>#taskCount 当前方案已生成的该随访次数</li>
 * </ul>
 * 示例：{@code #vars['VAS'] != null && #vars['VAS'] >= 4}、{@code #age >= 60 or #diseaseCourse == '重度'}
 *
 * @author followup
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {

    private static final SpelExpressionParser PARSER = new SpelExpressionParser();

    private final FuPatientMapper patientMapper;
    private final FuPatientArchiveMapper archiveMapper;
    private final FuFormRecordValueMapper recordValueMapper;

    /**
     * 构建患者的条件求值变量
     *
     * @param patientId 患者ID
     * @return 变量表
     */
    public Map<String, Object> buildVariables(Long patientId) {
        Map<String, Object> vars = new HashMap<>();
        FuPatient patient = patientMapper.selectById(patientId);
        if (patient != null) {
            vars.put("gender", patient.getGender());
            vars.put("bmi", patient.getBmi());
            vars.put("age", patient.getBirthDate() == null ? null : Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
        }
        FuPatientArchive archive = archiveMapper.selectOne(QueryBuilder.lambda(FuPatientArchive.class)
            .eq(FuPatientArchive::getPatientId, patientId).build(), false);
        if (archive != null) {
            vars.put("diagnosis", archive.getDiagnosis());
            vars.put("diseaseCourse", archive.getDiseaseCourse());
            vars.put("complication", archive.getComplication());
        }
        // 按记录ID升序遍历，后写入的覆盖先写入的，得到每个变量的最新值
        List<FuFormRecordValue> values = recordValueMapper.selectList(QueryBuilder.lambda(FuFormRecordValue.class)
            .eq(FuFormRecordValue::getPatientId, patientId)
            .orderByAsc(FuFormRecordValue::getRecordId)
            .build());
        Map<String, Object> latest = new HashMap<>();
        for (FuFormRecordValue v : values) {
            Object val = v.getValueNum() != null ? v.getValueNum()
                : v.getValueDate() != null ? DateUtil.formatLocalDateTime(v.getValueDate()) : v.getValueText();
            latest.put(v.getVarCode(), val);
        }
        vars.put("vars", latest);
        return vars;
    }

    /**
     * 求值条件，空条件视为满足；表达式错误按不满足处理并记录日志
     *
     * @param condition SpEL 条件
     * @param variables 变量表
     * @return 是否满足
     */
    public boolean test(String condition, Map<String, Object> variables) {
        if (StringUtils.isBlank(condition)) {
            return true;
        }
        try {
            Expression expression = PARSER.parseExpression(condition);
            SimpleEvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
            variables.forEach(context::setVariable);
            return Boolean.TRUE.equals(expression.getValue(context, Boolean.class));
        } catch (Exception e) {
            log.warn("随访条件求值失败：{}，原因：{}", condition, e.getMessage());
            return false;
        }
    }

    /**
     * 以表单数据为变量求值表达式（表单显示条件、计算公式），数值型字符串转为 Double 参与运算
     *
     * @param expression SpEL 表达式，#变量编码 引用变量
     * @param data       表单数据
     * @return 求值结果，失败或变量缺失返回 null
     */
    public static Object evaluateForm(String expression, Map<String, Object> data) {
        if (StringUtils.isBlank(expression)) {
            return null;
        }
        try {
            SimpleEvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
            data.forEach((k, v) -> context.setVariable(k, toOperand(v)));
            return PARSER.parseExpression(expression).getValue(context);
        } catch (Exception e) {
            return null;
        }
    }

    private static Object toOperand(Object v) {
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        if (v instanceof String s && s.matches("-?\\d+(\\.\\d+)?")) {
            return Double.valueOf(s);
        }
        return v;
    }

    /**
     * 校验条件表达式语法
     *
     * @param condition 条件
     * @return 错误信息，正确返回 null
     */
    public String validate(String condition) {
        if (StringUtils.isBlank(condition)) {
            return null;
        }
        try {
            PARSER.parseExpression(condition);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
