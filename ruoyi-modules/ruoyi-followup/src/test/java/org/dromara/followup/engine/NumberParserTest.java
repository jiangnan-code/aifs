package org.dromara.followup.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NumberParserTest {

    @ParameterizedTest
    @CsvSource({
        "三十七度五, 37.5",
        "大概三十八度, 38",
        "一百四十五, 145",
        "一百二左右, 120",
        "一百零五, 105",
        "高压一百四低压九十, 140",
        "两斤半, 2.5",
        "七点八, 7.8",
        "心跳 72 下, 72",
        "38.6度, 38.6",
        "十, 10",
        "十五, 15",
        "三千五, 3500"
    })
    void parse(String text, String expected) {
        assertEquals(0, new BigDecimal(expected).compareTo(NumberParser.parse(text)), text);
    }

    @Test
    void noNumber() {
        assertNull(NumberParser.parse("不知道"));
    }
}
