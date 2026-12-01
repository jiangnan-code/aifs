package org.dromara.followup.engine;

import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuRiskModel;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 风险模型计算与量表总分分级。
 */
class RiskEngineTest {

    private final RiskEngine engine = new RiskEngine(null, null, null, null, null, null, null, null, null) {
        @Override
        public java.util.List<org.dromara.followup.domain.dto.RiskVariable> variables(FuRiskModel m) {
            try {
                JsonMapper jm = JsonMapper.builder().build();
                return jm.readValue(m.getVariables(), jm.getTypeFactory().constructCollectionType(java.util.List.class,
                    org.dromara.followup.domain.dto.RiskVariable.class));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    };

    private FuRiskModel model() {
        FuRiskModel m = new FuRiskModel();
        m.setIntercept(new BigDecimal("-3"));
        m.setCutMedium(new BigDecimal("0.3"));
        m.setCutHigh(new BigDecimal("0.6"));
        m.setVariables("""
            [{"label":"PHQ","source":"FORM_SCORE","formId":1,"coef":0.2},
             {"label":"独居","source":"ANSWER","varCode":"alone","transform":"EQUALS","param":"1","coef":1.0},
             {"label":"睡眠差","source":"ANSWER","varCode":"sleep","transform":"GTE","param":"3","coef":0.5}]
            """);
        return m;
    }

    @Test
    void logisticAndLevels() {
        Map<String, BigDecimal> v = new HashMap<>();
        v.put("FORM:1", new BigDecimal("10"));
        v.put("VAR:alone", BigDecimal.ONE);
        v.put("VAR:sleep", new BigDecimal("4"));
        // lp = -3 + 2 + 1 + 0.5 = 0.5 → p = 0.6225
        RiskEngine.Result r = engine.compute(model(), v);
        assertEquals(0.5, r.linearPredictor().doubleValue(), 1e-6);
        assertEquals(0.6225, r.probability().doubleValue(), 1e-4);
        assertEquals("HIGH", r.level());
        v.put("VAR:alone", BigDecimal.ZERO);
        assertEquals("MEDIUM", engine.compute(model(), v).level());
        v.put("FORM:1", BigDecimal.ZERO);
        assertEquals("LOW", engine.compute(model(), v).level());
    }

    @Test
    void missingTreatedAsZeroAndReported() {
        RiskEngine.Result r = engine.compute(model(), Map.of("FORM:1", new BigDecimal("5")));
        assertTrue(r.missing().contains("独居") && r.missing().contains("睡眠差"));
        assertEquals(-2.0, r.linearPredictor().doubleValue(), 1e-6);
    }

    @Test
    void scoreRules() {
        FuForm f = new FuForm();
        f.setScoreRules("""
            [{"min":0,"max":4,"label":"无"},{"min":5,"max":9,"label":"轻度"},{"min":10,"max":14,"label":"中度","level":"MEDIUM"},
             {"min":15,"max":27,"label":"重度","level":"HIGH"}]""");
        // matchScoreRule 依赖 JsonUtils（Spring Bean），此处只验证边界逻辑：无规则 / 空总分返回 null
        assertNull(DialogueEngine.matchScoreRule(f, null));
        assertNull(DialogueEngine.matchScoreRule(new FuForm(), BigDecimal.TEN));
    }
}
