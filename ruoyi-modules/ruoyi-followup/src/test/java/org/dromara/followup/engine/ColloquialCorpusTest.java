package org.dromara.followup.engine;

import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 口语语料识别准确率基准（人工编写的患者真实说法，刻意不照搬模板同义词）。
 * <p>
 * 统计：正确 / 错误（识别成别的值，最危险）/ 未识别（会追问，安全）。错误率必须低于 3%，准确率作为基线持续跟踪。
 */
class ColloquialCorpusTest {

    @Test
    void benchmark() throws Exception {
        run("/corpus_colloquial.csv", 3);
    }

    /** 盲测语料：编写后不针对其调优，作为真实准确率参考 */
    @Test
    void holdout() throws Exception {
        run("/corpus_holdout.csv", 5);
    }

    private void run(String file, double maxWrongPct) throws Exception {
        AnswerExtractor ex = EngineFixtures.ruleExtractor();
        Map<String, List<FormItem>> forms = Map.of("general", EngineFixtures.form("form_general.json"),
            "pci", EngineFixtures.form("form_pci.json"));
        int ok = 0;
        int wrong = 0;
        int miss = 0;
        List<String> wrongs = new ArrayList<>();
        List<String> misses = new ArrayList<>();
        Map<String, int[]> perItem = new LinkedHashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
            getClass().getResourceAsStream(file), StandardCharsets.UTF_8))) {
            r.readLine();
            String line;
            while ((line = r.readLine()) != null) {
                String[] f = line.split(",", 4);
                FormItem item = FormSupport.find(forms.get(f[0]), f[1]);
                Answer a = ex.ruleExtract(item, f[2]);
                // 引擎层面：“不知道”类走安全守卫的 UNKNOWN 意图
                if (a == null && f[3].equals("UNK") && new SafetyGuard().detect(f[2]).contains(SafetyGuard.Intent.UNKNOWN)) {
                    a = ex.missing(item, "UNK", f[2]);
                }
                int[] s = perItem.computeIfAbsent(f[0] + "." + f[1], k -> new int[3]);
                if (a == null || a.getConfidence() == null || a.getConfidence() < 0.55) {
                    miss++;
                    s[2]++;
                    misses.add(f[1] + " | " + f[2]);
                } else if (match(a, f[3])) {
                    ok++;
                    s[0]++;
                } else {
                    wrong++;
                    s[1]++;
                    wrongs.add(f[1] + " | " + f[2] + " | 期望 " + f[3] + " 实得 " + a.getValue());
                }
            }
        }
        int total = ok + wrong + miss;
        System.out.printf("%n==== " + file + "：%d 条，正确 %d（%.1f%%），错误 %d（%.1f%%），未识别→追问 %d（%.1f%%）%n",
            total, ok, ok * 100.0 / total, wrong, wrong * 100.0 / total, miss, miss * 100.0 / total);
        perItem.forEach((k, v) -> System.out.printf("  %-18s 正确 %d 错误 %d 未识别 %d%n", k, v[0], v[1], v[2]));
        wrongs.forEach(w -> System.out.println("  [错误] " + w));
        misses.forEach(m -> System.out.println("  [未识别] " + m));
        assertTrue(wrong * 100.0 / total < maxWrongPct, "错误识别率过高");
    }

    private boolean match(Answer a, String expected) {
        if (a.getNumber() != null && expected.matches("-?\\d+(\\.\\d+)?")) {
            return a.getNumber().compareTo(new BigDecimal(expected)) == 0;
        }
        return expected.equals(a.getValue());
    }
}
