package org.dromara.followup.engine;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuFormVariable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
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
        List<String> errors = new ArrayList<>();
        for (FuFormVariable v : variables) {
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
