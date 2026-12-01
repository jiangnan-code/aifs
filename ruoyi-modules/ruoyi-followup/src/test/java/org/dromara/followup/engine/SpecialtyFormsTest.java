package org.dromara.followup.engine;

import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 专病话术口语识别回归（脑卒中 / 糖尿病 / 高血压 / 心衰 / 慢阻肺 / 关节置换 / 产后 / 化疗 / 儿科）。
 */
class SpecialtyFormsTest {

    private final AnswerExtractor extractor = EngineFixtures.ruleExtractor();

    @ParameterizedTest(name = "{0}.{1}: {2}")
    @CsvSource({
        "104, weakness, 比出院时好多了, 1, -",
        "104, weakness, 感觉右手更没力气了, 3, HIGH",
        "104, new_symptom, 昨天开始说话不清楚, 1, HIGH",
        "104, swallow, 喝水老是呛, 1, MEDIUM",
        "104, sbp, 一百五十八, 158, MEDIUM",
        "105, fbg, 六点八, 6.8, -",
        "105, fbg, 早上测了十一点二, 11.2, MEDIUM",
        "105, hypo, 前几天手抖出冷汗, 1, MEDIUM",
        "105, foot, 脚趾头破了一直不好, 3, HIGH",
        "106, home_bp, 家里没有血压计, 0, LOW",
        "106, salt, 我口味重爱吃咸菜, 3, LOW",
        "107, weight, 这三天涨了三斤, 3, HIGH",
        "107, dyspnea, 晚上躺不下去要坐着睡, 4, HIGH",
        "107, edema, 腿肿得厉害按下去一个坑, 3, MEDIUM",
        "108, cough, 黄痰比之前多了, 3, MEDIUM",
        "108, oxygen, 每天吸十五个小时, 15, -",
        "109, calf, 左边小腿肿得发紧, 1, HIGH",
        "109, rom, 大概能弯七十度, 70, LOW",
        "110, lochia, 量还挺多有血块, 2, MEDIUM",
        "110, breast, 右边有硬块还发烧, 4, MEDIUM",
        "110, mood1, 几乎每天都想哭, 3, MEDIUM",
        "111, fever, 烧到三十八度五, 1, HIGH",
        "111, diarrhea, 一天拉七八次, 3, HIGH",
        "111, nausea, 喝水都吐, 3, HIGH",
        "112, eat, 孩子一直睡叫不醒, 3, HIGH",
        "112, cough, 不咳了, 1, -"
    })
    void recognize(int form, String code, String text, String value, String abnormal) {
        List<FormItem> items = EngineFixtures.form("form_" + form + ".json");
        FormItem item = FormSupport.find(items, code);
        assertNotNull(item, code);
        Answer a = extractor.ruleExtract(item, text);
        assertNotNull(a, "未识别: " + text);
        assertEquals(value, a.getValue(), text);
        assertEquals("-".equals(abnormal) ? null : abnormal, a.getAbnormal(), text);
    }
}
