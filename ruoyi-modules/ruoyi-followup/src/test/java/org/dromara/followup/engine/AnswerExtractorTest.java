package org.dromara.followup.engine;

import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnswerExtractorTest {

    private final AnswerExtractor extractor = EngineFixtures.ruleExtractor();
    private final List<FormItem> general = EngineFixtures.form("form_general.json");
    private final List<FormItem> pci = EngineFixtures.form("form_pci.json");

    private Answer run(List<FormItem> form, String code, String text) {
        Answer a = extractor.ruleExtract(FormSupport.find(form, code), text);
        assertNotNull(a, code + " 未识别: " + text);
        assertTrue(a.getConfidence() >= 0.55, "置信度过低: " + text + " " + a.getConfidence());
        return a;
    }

    /** 期望值、期望异常级别（- 表示正常） */
    @ParameterizedTest
    @CsvSource({
        "recovery, 挺好的，基本都好了, 5, -",
        "recovery, 还行吧, 4, -",
        "recovery, 感觉越来越差了, 1, MEDIUM",
        "fever, 没有发烧, 0, -",
        "fever, 没有, 0, -",
        "fever, 前天烧了一次, 1, MEDIUM",
        "fever_max, 三十八度九, 38.9, MEDIUM",
        "fever_max, 三十七度五, 37.5, -",
        "pain, 大概三分吧, 3, -",
        "pain, 疼得厉害有八分, 8, MEDIUM",
        "pain, 不疼了, 0, -",
        "wound, 伤口长好了, 1, -",
        "wound, 有点红肿, 2, LOW",
        "wound, 还在流脓, 3, HIGH",
        "wound, 伤口不红也不肿，挺好, 1, -",
        "med, 每天都按时吃, 1, -",
        "med, 药吃完了没地方买, 0, MEDIUM",
        "med, 有时候忘了吃, 0, MEDIUM",
        "revisit, 记得，下周三复查, 1, -",
        "satisfaction, 很满意，护士特别好, 5, -",
        "satisfaction, 不太满意, 2, LOW"
    })
    void general(String code, String text, String value, String abnormal) {
        Answer a = run(general, code, text);
        assertEquals(value, a.getValue(), text);
        assertEquals("-".equals(abnormal) ? null : abnormal, a.getAbnormal(), text);
    }

    @ParameterizedTest
    @CsvSource({
        "chest_pain, 没有再疼过, 0, -",
        "chest_pain, 有时候胸闷, 1, HIGH",
        "dapt, 两个都在吃, 1, -",
        "dapt, 替格瑞洛太贵了只吃阿司匹林, 2, HIGH",
        "sbp, 一百三左右, 130, -",
        "sbp, 高压一百六, 160, MEDIUM",
        "hr, 七十多下, 70, -",
        "smoking, 早就戒了, 1, -",
        "smoking, 还在抽，少抽点了, 2, LOW",
        "phq2, 几乎每天都这样, 3, MEDIUM",
        "dyspnea, 爬楼喘一点，平地没事, 2, -",
        "dyspnea, 爬楼会喘一点，平地没事, 2, -"
    })
    void pci(String code, String text, String value, String abnormal) {
        Answer a = run(pci, code, text);
        assertEquals(value, a.getValue(), text);
        assertEquals("-".equals(abnormal) ? null : abnormal, a.getAbnormal(), text);
    }

    @org.junit.jupiter.api.Test
    void ruleSlotFilling() {
        FormItem current = FormSupport.find(pci, "dyspnea");
        var slots = extractor.fillOtherSlots(pci, current, "替格瑞洛太贵了，现在只吃阿司匹林");
        assertEquals("2", slots.get("dapt").getValue());
        assertEquals("HIGH", slots.get("dapt").getAbnormal());
        // 短词 / 整句精确匹配不允许跨题填充，避免“没有”被填到其它题
        assertTrue(extractor.fillOtherSlots(pci, FormSupport.find(pci, "chest_pain"), "没有").isEmpty());
    }

    @org.junit.jupiter.api.Test
    void fuzzyRejectsInsertedNegation() {
        assertTrue(AnswerExtractor.fuzzyContains("爬楼会喘", "爬楼喘"));
        org.junit.jupiter.api.Assertions.assertFalse(AnswerExtractor.fuzzyContains("爬楼不喘", "爬楼喘"));
    }
}
