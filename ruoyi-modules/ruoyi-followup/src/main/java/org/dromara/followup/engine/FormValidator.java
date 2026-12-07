package org.dromara.followup.engine;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuFormVariable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * CRF 表单填报校验器（PC、医生端、患者端共用）：必填、数值范围、正则、选项合法性
 *
 * @author followup
 */
@Component
public class FormValidator {

    /**
     * 校验表单数据
     *
     * @param variables 表单变量
     * @param data      填写数据 varCode -> 值
     * @param submit    是否提交（暂存不校验必填）
     */
    public void validate(List<FuFormVariable> variables, Map<String, Object> data, boolean submit) {
        Set<String> hidden = applyLogic(variables, data);
        List<String> errors = new ArrayList<>();
        for (FuFormVariable v : variables) {
            if (hidden.contains(v.getVarCode())) {
                continue;
            }
            Object value = data.get(v.getVarCode());
            String name = v.getVarName();
            if (isEmpty(value)) {
                if (submit && FollowupConstants.YES.equals(v.getRequired())) {
                    errors.add(name + "不能为空");
                }
                continue;
            }
            switch (v.getVarType()) {
                case "number" -> {
                    BigDecimal num = toNumber(value);
                    if (num == null) {
                        errors.add(name + "必须是数字");
                    } else if (v.getMinValue() != null && num.compareTo(v.getMinValue()) < 0) {
                        errors.add(name + "不能小于" + v.getMinValue().stripTrailingZeros().toPlainString());
                    } else if (v.getMaxValue() != null && num.compareTo(v.getMaxValue()) > 0) {
                        errors.add(name + "不能大于" + v.getMaxValue().stripTrailingZeros().toPlainString());
                    }
                }
                case "radio", "select" -> {
                    List<String> options = options(v);
                    if (!options.isEmpty() && !options.contains(String.valueOf(value))) {
                        errors.add(name + "的选项不正确");
                    }
                }
                case "checkbox" -> {
                    List<String> options = options(v);
                    if (!(value instanceof Collection<?> c)) {
                        errors.add(name + "必须是多选数组");
                    } else if (!options.isEmpty() && c.stream().anyMatch(o -> !options.contains(String.valueOf(o)))) {
                        errors.add(name + "的选项不正确");
                    }
                }
                default -> {
                }
            }
            if (StringUtils.isNotBlank(v.getRegex()) && !(value instanceof Collection<?>)
                && !Pattern.matches(v.getRegex(), String.valueOf(value))) {
                errors.add(name + "格式不正确");
            }
        }
        if (!errors.isEmpty()) {
            throw new ServiceException(String.join("；", errors));
        }
    }

    /**
     * 执行表单逻辑：按顺序计算公式字段（结果保留 2 位小数），并移除不满足显示条件的变量值
     *
     * @return 被隐藏的变量编码
     */
    public static Set<String> applyLogic(List<FuFormVariable> variables, Map<String, Object> data) {
        for (FuFormVariable v : variables) {
            if (StringUtils.isNotBlank(v.getFormula())) {
                Object r = ConditionEvaluator.evaluateForm(v.getFormula(), data);
                if (r instanceof Number n && Double.isFinite(n.doubleValue())) {
                    data.put(v.getVarCode(), BigDecimal.valueOf(n.doubleValue()).setScale(2, RoundingMode.HALF_UP));
                } else {
                    data.remove(v.getVarCode());
                }
            }
        }
        Set<String> hidden = new HashSet<>();
        for (FuFormVariable v : variables) {
            if (StringUtils.isNotBlank(v.getShowIf()) && !Boolean.TRUE.equals(ConditionEvaluator.evaluateForm(v.getShowIf(), data))) {
                hidden.add(v.getVarCode());
                data.remove(v.getVarCode());
            }
        }
        return hidden;
    }

    private static boolean isEmpty(Object value) {
        return value == null
            || (value instanceof String s && StringUtils.isBlank(s))
            || (value instanceof Collection<?> c && c.isEmpty());
    }

    /**
     * 转换为数值，失败返回 null
     */
    public static BigDecimal toNumber(Object value) {
        if (value instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static List<String> options(FuFormVariable v) {
        if (StringUtils.isBlank(v.getOptions())) {
            return List.of();
        }
        if (JsonUtils.isJsonArray(v.getOptions())) {
            List<Object> list = JsonUtils.parseArray(v.getOptions(), Object.class);
            List<String> result = new ArrayList<>();
            for (Object o : list) {
                // 兼容 ["A","B"] 与 [{"label":"A","value":"a"}]
                if (o instanceof Map<?, ?> m && m.containsKey("value")) {
                    result.add(String.valueOf(m.get("value")));
                } else {
                    result.add(String.valueOf(o));
                }
            }
            return result;
        }
        return List.of(v.getOptions().split("[|｜,，]"));
    }
}
