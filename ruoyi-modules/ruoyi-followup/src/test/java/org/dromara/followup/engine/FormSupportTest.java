package org.dromara.followup.engine;

import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FormSupportTest {

    private final List<FormItem> form = EngineFixtures.form("form_general.json");

    private Answer ans(String code, String value) {
        Answer a = new Answer();
        a.setCode(code);
        a.setValue(value);
        return a;
    }

    @Test
    void firstQuestion() {
        assertEquals("recovery", FormSupport.next(form, null, new LinkedHashMap<>()));
    }

    @Test
    void noFeverSkipsMaxTemperature() {
        Map<String, Answer> answers = new LinkedHashMap<>();
        answers.put("recovery", ans("recovery", "5"));
        answers.put("fever", ans("fever", "0"));
        assertEquals("pain", FormSupport.next(form, "fever", answers));
    }

    @Test
    void feverAsksMaxTemperature() {
        Map<String, Answer> answers = new LinkedHashMap<>();
        answers.put("fever", ans("fever", "1"));
        assertEquals("fever_max", FormSupport.next(form, "fever", answers));
    }

    @Test
    void slotFilledQuestionsAreSkipped() {
        Map<String, Answer> answers = new LinkedHashMap<>();
        answers.put("recovery", ans("recovery", "5"));
        answers.put("fever", ans("fever", "0"));
        answers.put("pain", ans("pain", "0"));
        answers.put("wound", ans("wound", "1"));
        assertEquals("med", FormSupport.next(form, "fever", answers));
    }

    @Test
    void endOfForm() {
        Map<String, Answer> answers = new LinkedHashMap<>();
        form.forEach(i -> answers.put(i.getCode(), ans(i.getCode(), "1")));
        assertNull(FormSupport.next(form, "other", answers));
    }
}
