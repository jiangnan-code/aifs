package org.dromara.followup;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.FuAlertRule;
import org.dromara.followup.domain.FuFormRecordValue;
import org.dromara.followup.domain.FuFormVariable;
import org.dromara.followup.engine.ConditionEvaluator;
import org.dromara.followup.engine.FormValidator;
import org.dromara.followup.service.impl.FuFollowupTaskServiceImpl;
import org.dromara.followup.support.DoctorQrCode;
import org.dromara.common.core.utils.SpringUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 随访核心规则单元测试：表单校验、条件规则、任务显示状态、预警匹配、二维码签名
 *
 * @author followup
 */
class FollowupRulesTest {

    /**
     * 在 JsonUtils 初始化前注册其依赖的 JsonMapper（与 ruoyi-common-json 的测试做法一致）
     */
    @BeforeAll
    static void initJson() {
        GenericApplicationContext context = new GenericApplicationContext();
        context.registerBean(JsonMapper.class, () -> JsonMapper.builder().build());
        context.refresh();
        new SpringUtils().setApplicationContext(context);
    }

    private static FuFormVariable var(String code, String type, String required) {
        FuFormVariable v = new FuFormVariable();
        v.setVarCode(code);
        v.setVarName(code);
        v.setVarType(type);
        v.setRequired(required);
        return v;
    }

    @Test
    void formValidatorChecksRequiredRangeAndOptions() {
        FuFormVariable vas = var("VAS", "number", "1");
        vas.setMinValue(BigDecimal.ZERO);
        vas.setMaxValue(BigDecimal.TEN);
        FuFormVariable sleep = var("SLEEP", "radio", "0");
        sleep.setOptions("[\"无\",\"轻度\",\"重度\"]");
        FuFormVariable sym = var("SYM", "checkbox", "0");
        sym.setOptions("[{\"label\":\"麻木\",\"value\":\"numb\"},{\"label\":\"刺痛\",\"value\":\"pain\"}]");
        List<FuFormVariable> vars = List.of(vas, sleep, sym);
        FormValidator validator = new FormValidator();

        // 暂存不校验必填
        validator.validate(vars, new HashMap<>(), false);
        assertThrows(ServiceException.class, () -> validator.validate(vars, new HashMap<>(), true));
        assertThrows(ServiceException.class, () -> validator.validate(vars, Map.of("VAS", 11), true));
        assertThrows(ServiceException.class, () -> validator.validate(vars, Map.of("VAS", "abc"), true));
        assertThrows(ServiceException.class, () -> validator.validate(vars, Map.of("VAS", 5, "SLEEP", "很重"), true));
        assertThrows(ServiceException.class, () -> validator.validate(vars, Map.of("VAS", 5, "SYM", List.of("itch")), true));
        validator.validate(vars, Map.of("VAS", "7.5", "SLEEP", "重度", "SYM", List.of("numb", "pain")), true);
    }

    @Test
    void conditionEvaluatorIsSafeAndSupportsVariables() {
        ConditionEvaluator evaluator = new ConditionEvaluator(null, null, null);
        Map<String, Object> vars = new HashMap<>();
        vars.put("age", 65);
        vars.put("diseaseCourse", "重度");
        vars.put("vars", Map.of("VAS", new BigDecimal("8")));
        assertTrue(evaluator.test(null, vars));
        assertTrue(evaluator.test("#age >= 60", vars));
        assertFalse(evaluator.test("#age < 60", vars));
        assertTrue(evaluator.test("#vars['VAS'] != null && #vars['VAS'] >= 7", vars));
        assertTrue(evaluator.test("#age < 18 or #diseaseCourse == '重度'", vars));
        // 禁止类型引用与方法调用，表达式错误按不满足处理
        assertFalse(evaluator.test("T(java.lang.Runtime).getRuntime().exec('id') != null", vars));
        assertFalse(evaluator.test("#age >=", vars));
        assertNotNull(evaluator.validate("#age >="));
        assertNull(evaluator.validate("#age >= 1"));
    }

    @Test
    void taskDisplayStatus() {
        LocalDateTime now = LocalDateTime.now();
        assertEquals(FollowupConstants.DISPLAY_DONE, FuFollowupTaskServiceImpl.displayStatus(FollowupConstants.TASK_DONE, now.minusDays(3)));
        assertEquals(FollowupConstants.DISPLAY_OVERDUE, FuFollowupTaskServiceImpl.displayStatus(FollowupConstants.TASK_PENDING, now.minusDays(1)));
        // 当天未执行仍为未完成
        assertEquals(FollowupConstants.DISPLAY_TODO, FuFollowupTaskServiceImpl.displayStatus(FollowupConstants.TASK_PENDING, now.withHour(0)));
        assertEquals(FollowupConstants.DISPLAY_TODO, FuFollowupTaskServiceImpl.displayStatus(FollowupConstants.TASK_PENDING, now.plusDays(2)));
    }

    @Test
    void alertRuleMatching() throws Exception {
        Method hit = Class.forName("org.dromara.followup.listener.AlertRuleListener")
            .getDeclaredMethod("hit", FuAlertRule.class, FuFormRecordValue.class);
        hit.setAccessible(true);
        FuAlertRule rule = new FuAlertRule();
        rule.setOperator("ge");
        rule.setThreshold("7");
        FuFormRecordValue v = new FuFormRecordValue();
        v.setValueNum(new BigDecimal("7.0"));
        assertTrue((Boolean) hit.invoke(null, rule, v));
        v.setValueNum(new BigDecimal("6.9"));
        assertFalse((Boolean) hit.invoke(null, rule, v));
        rule.setOperator("eq");
        rule.setThreshold("重度");
        v.setValueNum(null);
        v.setValueText("重度");
        assertTrue((Boolean) hit.invoke(null, rule, v));
    }

    @Test
    void doctorQrCodeSignature() {
        FollowupProperties props = new FollowupProperties();
        props.getQrcode().setSecret("unit-test");
        DoctorQrCode qr = new DoctorQrCode(props);
        String scene = qr.encode(1761100000000000001L, 2129506037643395073L);
        assertTrue(scene.length() <= 32, scene);
        DoctorQrCode.Scene s = qr.decode(scene);
        assertEquals(1761100000000000001L, s.doctorUserId());
        assertEquals(2129506037643395073L, s.projectId());
        assertNull(qr.decode(qr.encode(5L, null)).projectId());
        String tampered = Long.toString(2L, 36) + scene.substring(scene.indexOf('-'));
        assertThrows(ServiceException.class, () -> qr.decode(tampered));
    }

    @Test
    void formLogicComputesFormulaAndSkipsHiddenFields() {
        FormValidator validator = new FormValidator();
        FuFormVariable h = var("h", "number", "0");
        FuFormVariable w = var("w", "number", "0");
        FuFormVariable bmi = var("bmi", "number", "0");
        bmi.setFormula("#w / ((#h / 100) ^ 2)");
        bmi.setMaxValue(new BigDecimal("100"));
        FuFormVariable sym = var("sym", "radio", "1");
        sym.setOptions("[\"无\",\"有\"]");
        FuFormVariable detail = var("detail", "text", "1");
        detail.setShowIf("#sym == '有'");
        List<FuFormVariable> vars = List.of(h, w, bmi, sym, detail);

        Map<String, Object> data = new HashMap<>(Map.of("h", "170", "w", 65, "sym", "无", "detail", "残留值"));
        validator.validate(vars, data, true);
        assertEquals(new BigDecimal("22.49"), data.get("bmi"));
        assertFalse(data.containsKey("detail"), "隐藏字段的值应被清除");

        Map<String, Object> shown = new HashMap<>(Map.of("h", 170, "w", 65, "sym", "有"));
        assertThrows(ServiceException.class, () -> validator.validate(vars, shown, true), "显示后必填生效");

        Map<String, Object> missing = new HashMap<>(Map.of("sym", "无"));
        validator.validate(vars, missing, true);
        assertFalse(missing.containsKey("bmi"), "变量缺失时公式不出值");
    }
}
