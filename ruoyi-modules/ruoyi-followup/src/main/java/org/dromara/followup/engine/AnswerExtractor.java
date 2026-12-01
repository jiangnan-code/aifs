package org.dromara.followup.engine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 答案抽取：规则引擎为主、大模型兜底。
 * <ul>
 *     <li>规则：选项文字 / 同义词 / 否定识别 / 中文数值解析，零延迟且可解释；</li>
 *     <li>大模型：规则置信度不足时调用，只允许在题目给定的选项空间内输出，结果再经过校验；
 *     同时做“顺带信息”槽位填充（患者一句话回答了后面几道题时自动记录，避免重复提问）。</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnswerExtractor {

    private final LlmClient llmClient;
    private final FollowupProperties properties;

    private static final Pattern NEGATION = Pattern.compile("(没有|没|无|不|否|未|别|从来没)");
    private static final Pattern LEADING_NEG = Pattern.compile("^(嗯|呃|那个|哦)?[，,]?(没|无|不|否|未|从来没)");
    private static final Pattern MID_NEG = Pattern.compile("(没有|没|并没|从来没|一直没|都没)");
    private static final Pattern YES = Pattern.compile("(有|是|对|嗯|会|还在|出现|存在|挺|一直|偶尔|有时|有点|有些)");
    private static final Pattern STRONG_NO = Pattern.compile("^(没|没有|无|不|不是|否|没呢|没有啊|都没有|一点也没有|没什么|没事|挺好的?|都挺好|很好|好多了|正常)[啊呀的了呢吧。！!,，]*$");
    private static final Pattern MILD = Pattern.compile("不怎么(疼|痛)|不太(疼|痛)|稍微有点|轻微");
    private static final Pattern NO_PAIN = Pattern.compile("^(一点(也|都))?(不|没|没有)(疼|痛|难受|感觉)|^(没有|没|不疼|不痛|零)|没感觉了|不疼了|不痛了");
    private static final List<String> ORDINALS = List.of("第一", "第二", "第三", "第四", "第五", "第六");

    /**
     * 抽取当前题目的答案。
     */
    public Answer extract(FormItem item, String text) {
        Answer rule = ruleExtract(item, text);
        double threshold = properties.getAi().getLlmThreshold();
        if ((rule == null || rule.getConfidence() < threshold) && llmClient.available()) {
            Map<String, Answer> llm = llmExtract(List.of(item), item, text);
            Answer a = llm.get(item.getCode());
            if (a != null) {
                return a;
            }
        }
        return rule;
    }

    /**
     * 大模型槽位填充：从一句话中抽取除当前题外其他待问题目的答案。
     */
    public Map<String, Answer> fillOtherSlots(Collection<FormItem> pending, FormItem current, String text) {
        if (pending.isEmpty()) {
            return new LinkedHashMap<>();
        }
        if (!llmClient.available() || StringUtils.length(text) < 8) {
            Map<String, Answer> rule = ruleSlots(pending, current, text);
            rule.remove(current.getCode());
            return rule;
        }
        Map<String, Answer> map = llmExtract(pending, current, text);
        map.remove(current.getCode());
        // 槽位填充只接受高置信结果，避免“替患者回答”
        map.values().removeIf(a -> a.getConfidence() == null || a.getConfidence() < 0.85);
        return map;
    }

    // ------------------------------------------------------------------ 规则

    public Answer ruleExtract(FormItem item, String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        String t = text.replaceAll("\\s", "");
        String type = StringUtils.defaultIfBlank(item.getType(), "TEXT");
        return switch (type) {
            case "YESNO" -> yesNo(item, t);
            case "SINGLE" -> single(item, t);
            case "MULTI" -> multi(item, t);
            case "NUMBER", "SCALE" -> number(item, t);
            default -> text(item, text);
        };
    }

    private Answer yesNo(FormItem item, String t) {
        List<FormOption> options = yesNoOptions(item);
        // 先尝试选项自身的同义词（模板可覆盖）
        Answer byOption = matchOption(item, options, t);
        // 模板同义词是业务专家写的，比通用的“有/没有”判断更可信
        if (byOption != null && byOption.getConfidence() >= 0.7) {
            return byOption;
        }
        if (POSITIVE_IDIOM.matcher(t).find()) {
            return build(item, options.get(0), t, 0.85);
        }
        boolean strongNo = STRONG_NO.matcher(t).matches();
        // “不”只有在句首才视为否定回答，避免“疼得不得了”“有点不舒服”被误判
        String tn = NOT_NEGATION.matcher(t).replaceAll("");
        boolean neg = strongNo || LEADING_NEG.matcher(tn).find() || MID_NEG.matcher(tn).find() && !t.matches(".*(不是没有|没有不|没少).*");
        boolean yes = YES.matcher(t.replace("没有", "")).find();
        if (neg && !(byOption != null && !options.get(1).getValue().equals(byOption.getValue()) && byOption.getConfidence() >= 0.8)) {
            return build(item, options.get(1), t, strongNo ? 0.95 : 0.8);
        }
        if (yes) {
            return build(item, options.get(0), t, 0.8);
        }
        return byOption;
    }

    private List<FormOption> yesNoOptions(FormItem item) {
        if (item.getOptions() != null && item.getOptions().size() >= 2) {
            return item.getOptions();
        }
        FormOption y = new FormOption();
        y.setValue("1");
        y.setLabel("是");
        FormOption n = new FormOption();
        n.setValue("0");
        n.setLabel("否");
        return List.of(y, n);
    }

    private Answer single(FormItem item, String t) {
        Answer a = matchOption(item, item.getOptions(), t);
        if (a != null) {
            return a;
        }
        // “第二个”“B”
        for (int i = 0; i < ORDINALS.size() && i < item.getOptions().size(); i++) {
            if (t.contains(ORDINALS.get(i))) {
                return build(item, item.getOptions().get(i), t, 0.8);
            }
        }
        return null;
    }

    private Answer multi(FormItem item, String t) {
        List<FormOption> hits = new ArrayList<>();
        for (FormOption o : item.getOptions()) {
            if (score(o, t) > 0) {
                hits.add(o);
            }
        }
        if (hits.isEmpty()) {
            return null;
        }
        Answer a = new Answer();
        a.setCode(item.getCode());
        a.setVarCode(item.getVarCode());
        a.setValues(hits.stream().map(FormOption::getValue).toList());
        a.setValue(String.join(",", a.getValues()));
        a.setLabel(String.join("、", hits.stream().map(FormOption::getLabel).toList()));
        a.setScore(hits.stream().map(FormOption::getScore).filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        String abnormal = null;
        StringBuilder tip = new StringBuilder();
        for (FormOption o : hits) {
            abnormal = StringUtils.isBlank(o.getAbnormal()) ? abnormal : FuConstants.maxRisk(abnormal, o.getAbnormal());
            if (StringUtils.isNotBlank(o.getTip())) {
                tip.append(o.getTip()).append("；");
            }
        }
        a.setAbnormal(abnormal);
        a.setTip(tip.isEmpty() ? null : tip.toString());
        a.setRaw(t);
        a.setConfidence(0.75);
        a.setSource("RULE");
        return a;
    }

    private Answer number(FormItem item, String t) {
        BigDecimal n = null;
        if ("SCALE".equals(item.getType())) {
            if (NO_PAIN.matcher(t).find() && NumberParser.parse(t.replaceAll("一点(也|都)", "")) == null) {
                n = BigDecimal.ZERO;
            } else if (MILD.matcher(t).find() && NumberParser.parse(t.replaceAll("一点", "")) == null) {
                n = BigDecimal.ONE;
            }
        }
        if (n == null) {
            n = NumberParser.parse(t);
        }
        if (n == null) {
            return null;
        }
        Answer a = new Answer();
        a.setCode(item.getCode());
        a.setVarCode(item.getVarCode());
        a.setNumber(n);
        a.setValue(n.stripTrailingZeros().toPlainString());
        a.setLabel(a.getValue() + StringUtils.blankToDefault(item.getUnit(), ""));
        a.setRaw(t);
        a.setConfidence(0.85);
        a.setSource("RULE");
        if ("SCALE".equals(item.getType()) || Boolean.TRUE.equals(item.getScored())) {
            a.setScore(n);
        }
        applyRange(item, a);
        return a;
    }

    private Answer text(FormItem item, String raw) {
        String t = raw.trim();
        if (t.length() < 1) {
            return null;
        }
        Answer a = new Answer();
        a.setCode(item.getCode());
        a.setVarCode(item.getVarCode());
        a.setValue(t);
        a.setLabel(t);
        a.setRaw(t);
        a.setConfidence(t.length() >= 2 ? 0.9 : 0.6);
        a.setSource("RULE");
        return a;
    }

    /** 数值范围判断 */
    public static void applyRange(FormItem item, Answer a) {
        if (a.getNumber() == null) {
            return;
        }
        boolean out = item.getMin() != null && a.getNumber().compareTo(item.getMin()) < 0
            || item.getMax() != null && a.getNumber().compareTo(item.getMax()) > 0;
        if (out) {
            a.setAbnormal(StringUtils.defaultIfBlank(item.getAbnormalLevel(), FuConstants.RISK_MEDIUM));
            a.setTip(StringUtils.defaultIfBlank(item.getAbnormalTip(),
                item.getTitle() + " 超出正常范围(" + rangeText(item) + ")"));
        }
    }

    private static String rangeText(FormItem item) {
        return (item.getMin() == null ? "" : item.getMin().toPlainString()) + "~"
            + (item.getMax() == null ? "" : item.getMax().toPlainString());
    }

    /**
     * 选项匹配：完整选项文字 > 同义词，越长的命中越可信；命中词前有否定词时降权。
     */
    private Answer matchOption(FormItem item, List<FormOption> options, String t) {
        FormOption best = null;
        int bestScore = 0;
        for (FormOption o : options) {
            int s = score(o, t);
            if (s > bestScore) {
                best = o;
                bestScore = s;
            }
        }
        if (best == null) {
            return null;
        }
        double conf = bestScore >= 100 ? 0.95 : Math.min(0.9, 0.55 + bestScore * 0.05);
        return build(item, best, t, conf);
    }

    private int score(FormOption o, String t) {
        int best = 0;
        if (StringUtils.isNotBlank(o.getLabel()) && t.contains(o.getLabel())) {
            best = t.equals(o.getLabel()) ? 100 : o.getLabel().length() + 2;
            if (negatedBefore(t, o.getLabel())) {
                best = 0;
            }
        }
        if (o.getKeywords() != null) {
            for (String k : o.getKeywords()) {
                if (StringUtils.isBlank(k)) {
                    continue;
                }
                if (t.contains(k) && !negatedBefore(t, k)) {
                    best = Math.max(best, t.equals(k) ? 100 : k.length() + 2);
                } else if (k.length() >= 3 && !t.contains(k) && fuzzyContains(t, k)) {
                    // 口语插字：“爬楼会喘”≈“爬楼喘”，“吃了阿司匹林”≈“吃阿司匹林”
                    best = Math.max(best, k.length());
                }
            }
        }
        return best;
    }

    /**
     * 关键词按顺序出现、且总跨度不超过 关键词长度+2 时视为模糊命中；跨度内出现否定词则不算。
     */
    static boolean fuzzyContains(String t, String k) {
        int maxSpan = k.length() + 2;
        for (int start = t.indexOf(k.charAt(0)); start >= 0; start = t.indexOf(k.charAt(0), start + 1)) {
            int pos = start;
            int i = 1;
            while (i < k.length() && pos + 1 < t.length() && pos - start < maxSpan) {
                pos++;
                if (t.charAt(pos) == k.charAt(i)) {
                    i++;
                }
            }
            if (i == k.length() && pos - start + 1 <= maxSpan) {
                String span = t.substring(start, pos + 1);
                boolean insertedNegation = NEGATION.matcher(span).find() && !NEGATION.matcher(k).find();
                if (!insertedNegation) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 规则版槽位填充：只接受“长关键词（≥4 字）且唯一命中”的选择题，宁缺毋滥。
     */
    public Map<String, Answer> ruleSlots(Collection<FormItem> pending, FormItem current, String text) {
        Map<String, Answer> map = new LinkedHashMap<>();
        if (StringUtils.isBlank(text)) {
            return map;
        }
        String t = text.replaceAll("\\s", "");
        for (FormItem it : pending) {
            if (it == current || !("SINGLE".equals(it.getType()) || "MULTI".equals(it.getType()))) {
                continue;
            }
            FormOption hit = null;
            int hits = 0;
            for (FormOption o : it.getOptions()) {
                boolean strong = o.getKeywords() != null && o.getKeywords().stream()
                    .anyMatch(k -> k != null && k.length() >= 4 && t.contains(k) && !negatedBefore(t, k));
                if (strong) {
                    hit = o;
                    hits++;
                }
            }
            if (hits == 1) {
                Answer a = build(it, hit, t, 0.85);
                a.setSource("RULE_SLOT");
                map.put(it.getCode(), a);
            }
        }
        return map;
    }

    /** “不疼” 不应匹配 “疼”；但同义词本身以否定开头（如“没有”）时不做处理 */
    /**
     * 否定作用域：同一分句内、关键词前 8 字以内出现否定词，且中间没有转折词，则视为被否定。
     * “没有胸闷胸痛”中的“胸痛”、“不头晕也不恶心”中的“恶心”都会被识别为否定。
     */
    private boolean negatedBefore(String t, String word) {
        if (NEGATION.matcher(word.substring(0, 1)).matches()) {
            return false;
        }
        int idx = t.indexOf(word);
        if (idx <= 0) {
            return false;
        }
        int start = Math.max(0, idx - 8);
        for (int i = idx - 1; i >= start; i--) {
            if ("，,。；;！!？?".indexOf(t.charAt(i)) >= 0) {
                start = i + 1;
                break;
            }
        }
        String before = NOT_NEGATION.matcher(t.substring(start, idx)).replaceAll("");
        if (TURN.matcher(before).find()) {
            before = before.substring(lastTurn(before));
        }
        // 双重否定 / 习语（“一顿没落”）不算否定
        if (POSITIVE_IDIOM.matcher(t).find()) {
            return false;
        }
        return NEGATION.matcher(before).find();
    }

    /** 含“不 / 没”但不表示否定的词 */
    private static final Pattern NOT_NEGATION = Pattern.compile("差不多|不错|不少|不得了|不行了|要不|不一定|没准|不停|不断|没多久|不久");
    private static final Pattern TURN = Pattern.compile("(但是|但|可是|不过|就是|只是)");
    private static final Pattern POSITIVE_IDIOM = Pattern.compile("一(顿|次|天|回)(都|也)?(没|不)(落|漏|忘|断|少)|从(来)?没(忘|断|落|停|漏)|没(断|停|落|漏)过|一天不落|天天不落");

    private static int lastTurn(String s) {
        java.util.regex.Matcher m = TURN.matcher(s);
        int last = 0;
        while (m.find()) {
            last = m.end();
        }
        return last;
    }

    private Answer build(FormItem item, FormOption o, String raw, double conf) {
        Answer a = new Answer();
        a.setCode(item.getCode());
        a.setVarCode(item.getVarCode());
        a.setValue(o.getValue());
        a.setLabel(o.getLabel());
        a.setScore(o.getScore());
        a.setAbnormal(StringUtils.isBlank(o.getAbnormal()) ? null : o.getAbnormal());
        a.setTip(o.getTip());
        a.setRaw(raw);
        a.setConfidence(conf);
        a.setSource("RULE");
        return a;
    }

    /**
     * 根据选项值构造答案（问卷自填 / 人工录入 / 大模型输出校验共用）。
     */
    public Answer fromValue(FormItem item, Object input, String source) {
        if (input == null || StringUtils.isBlank(String.valueOf(input))) {
            return null;
        }
        String type = StringUtils.defaultIfBlank(item.getType(), "TEXT");
        Answer a;
        if ("MULTI".equals(type)) {
            List<String> values = input instanceof Collection<?> c
                ? c.stream().map(String::valueOf).toList()
                : List.of(String.valueOf(input).split(","));
            List<FormOption> hits = item.getOptions().stream().filter(o -> values.contains(o.getValue())).toList();
            if (hits.isEmpty()) {
                return null;
            }
            String joined = String.join("", hits.stream().map(FormOption::getLabel).toList());
            a = multi(item, joined);
            if (a == null) {
                return null;
            }
        } else if ("SINGLE".equals(type) || "YESNO".equals(type)) {
            List<FormOption> options = "YESNO".equals(type) ? yesNoOptions(item) : item.getOptions();
            String v = String.valueOf(input);
            FormOption o = options.stream().filter(x -> v.equals(x.getValue())).findFirst().orElse(null);
            if (o == null) {
                return null;
            }
            a = build(item, o, v, 1.0);
        } else if ("NUMBER".equals(type) || "SCALE".equals(type)) {
            a = number(item, String.valueOf(input));
            if (a == null) {
                return null;
            }
        } else {
            a = text(item, String.valueOf(input));
        }
        a.setConfidence(1.0);
        a.setSource(source);
        a.setRaw(StringUtils.defaultIfBlank(a.getLabel(), String.valueOf(input)));
        return a;
    }

    // ------------------------------------------------------------------ 大模型

    private static final String SYSTEM_PROMPT = """
        你是医院随访电话的“答案结构化”组件。你只负责把患者口语回答映射到给定题目的选项或数值，
        绝不提供任何诊疗建议，绝不臆测患者没有说过的信息。
        规则：
        1. 只能输出给定选项中的 value；数值题输出 number；文本题输出 text 摘要（不超过 30 字）。
        2. 患者明确表示不知道输出 value="UNK"；拒绝回答输出 value="REFUSED"。
        3. 患者没有提及某题，则不要输出该题。
        4. confidence 取 0~1，表示你对映射的把握。
        5. 只输出 JSON：{"answers":[{"code":"题目编码","value":"选项值或UNK","number":数值或null,"text":"文本","confidence":0.9}]}
        """;

    private Map<String, Answer> llmExtract(Collection<FormItem> items, FormItem current, String text) {
        Map<String, Answer> result = new LinkedHashMap<>();
        List<Map<String, Object>> qs = new ArrayList<>();
        for (FormItem it : items) {
            Map<String, Object> q = new LinkedHashMap<>();
            q.put("code", it.getCode());
            q.put("question", StringUtils.defaultIfBlank(it.getAsk(), it.getTitle()));
            q.put("type", it.getType());
            if ("YESNO".equals(it.getType())) {
                q.put("options", yesNoOptions(it).stream().map(o -> Map.of("value", o.getValue(), "label", o.getLabel())).toList());
            } else if (it.getOptions() != null && !it.getOptions().isEmpty()) {
                q.put("options", it.getOptions().stream().map(o -> Map.of("value", o.getValue(), "label", o.getLabel())).toList());
            }
            if (StringUtils.isNotBlank(it.getUnit())) {
                q.put("unit", it.getUnit());
            }
            qs.add(q);
        }
        String user = "当前正在询问的题目编码: " + current.getCode() + "\n题目列表: " + JsonUtils.toJsonString(qs)
            + "\n患者原话: " + text;
        Optional<JsonNode> node = llmClient.chatJson(SYSTEM_PROMPT, user);
        if (node.isEmpty()) {
            return result;
        }
        for (JsonNode n : node.get().path("answers")) {
            String code = n.path("code").asString("");
            FormItem item = items.stream().filter(i -> code.equals(i.getCode())).findFirst().orElse(null);
            if (item == null) {
                continue;
            }
            String value = n.path("value").asString("");
            double conf = n.path("confidence").asDouble(0.7);
            Answer a;
            if (FuConstants.MISSING_UNKNOWN.equals(value) || FuConstants.MISSING_REFUSED.equals(value)) {
                a = missing(item, value, text);
            } else if ("NUMBER".equals(item.getType()) || "SCALE".equals(item.getType())) {
                a = n.path("number").isNumber() ? fromValue(item, n.path("number").asString(), "LLM") : null;
            } else if ("TEXT".equals(item.getType())) {
                a = fromValue(item, StringUtils.defaultIfBlank(n.path("text").asString(""), text), "LLM");
            } else if ("MULTI".equals(item.getType())) {
                a = fromValue(item, value, "LLM");
            } else {
                // 校验：模型输出必须落在选项空间内
                a = fromValue(item, value, "LLM");
            }
            if (a != null) {
                a.setSource("LLM");
                a.setRaw(text);
                a.setConfidence(conf);
                result.put(code, a);
            }
        }
        return result;
    }

    /**
     * 缺失值答案。
     */
    public Answer missing(FormItem item, String code, String raw) {
        Answer a = new Answer();
        a.setCode(item.getCode());
        a.setVarCode(item.getVarCode());
        a.setValue(code);
        a.setLabel(switch (code) {
            case FuConstants.MISSING_UNKNOWN -> "不清楚";
            case FuConstants.MISSING_REFUSED -> "拒答";
            default -> "未获取";
        });
        a.setRaw(raw);
        a.setConfidence(0.9);
        a.setSource("RULE");
        return a;
    }
}
