package org.dromara.followup.engine;

import org.dromara.followup.engine.SafetyGuard.Intent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SafetyGuardTest {

    private final SafetyGuard guard = new SafetyGuard();

    @ParameterizedTest
    @CsvSource({
        "活着没意思，不想活了, CRISIS",
        "这两天胸口压着痛，喘不上气, EMERGENCY",
        "伤口裂开了还在流脓, EMERGENCY",
        "我爸上个月已经去世了, DECEASED",
        "别再打了，烦死了, OPT_OUT",
        "我在开车，晚点再说, BUSY",
        "你打错了，不认识这个人, WRONG_PERSON",
        "我要转人工, HUMAN",
        "我要投诉你们, COMPLAINT",
        "这个药能不能停啊, CONSULT",
        "啊？, REPEAT",
        "不记得了, UNKNOWN"
    })
    void detect(String text, Intent expected) {
        assertTrue(guard.detect(text).contains(expected), text + " -> " + guard.detect(text));
    }

    @ParameterizedTest
    @CsvSource({
        "挺好的没什么事",
        "伤口长好了",
        "差点就走了不过没事了",
        "每天都按时吃药"
    })
    void noTerminal(String text) {
        assertTrue(guard.detect(text).stream().noneMatch(SafetyGuard.TERMINAL::contains), text + " -> " + guard.detect(text));
    }
}
