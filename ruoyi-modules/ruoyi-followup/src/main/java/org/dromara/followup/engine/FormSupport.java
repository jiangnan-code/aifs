package org.dromara.followup.engine;

import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.dromara.followup.domain.dto.PlanNode;
import org.dromara.followup.domain.dto.Turn;
import tools.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 表单 JSON 序列化与流程导航工具。
 */
public final class FormSupport {

    private FormSupport() {
    }

    public static List<FormItem> items(String json) {
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        }
        List<FormItem> list = JsonUtils.parseArray(json, FormItem.class);
        return list == null ? new ArrayList<>() : list;
    }

    public static List<PlanNode> nodes(String json) {
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        }
        List<PlanNode> list = JsonUtils.parseArray(json, PlanNode.class);
        return list == null ? new ArrayList<>() : list;
    }

    public static Map<String, Answer> answers(String json) {
        if (StringUtils.isBlank(json)) {
            return new LinkedHashMap<>();
        }
        Map<String, Answer> map = JsonUtils.parseObject(json, new TypeReference<LinkedHashMap<String, Answer>>() {
        });
        return map == null ? new LinkedHashMap<>() : map;
    }

    public static List<Turn> transcript(String json) {
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        }
        List<Turn> list = JsonUtils.parseArray(json, Turn.class);
        return list == null ? new ArrayList<>() : list;
    }

    public static FormItem find(List<FormItem> items, String code) {
        return items.stream().filter(i -> Objects.equals(i.getCode(), code)).findFirst().orElse(null);
    }

    /**
     * 题目前置条件是否满足。
     */
    public static boolean applicable(FormItem item, Map<String, Answer> answers) {
        if (StringUtils.isBlank(item.getDependsOn())) {
            return true;
        }
        Answer dep = answers.get(item.getDependsOn());
        if (dep == null || item.getDependsValues() == null || item.getDependsValues().isEmpty()) {
            return dep != null;
        }
        if (dep.getValues() != null) {
            return dep.getValues().stream().anyMatch(item.getDependsValues()::contains);
        }
        return item.getDependsValues().contains(dep.getValue());
    }

    /**
     * 计算下一题：选项跳转 > 题目默认跳转 > 顺序；跳过已回答（槽位已填）与前置条件不满足的题目。
     *
     * @return 下一题编码，null 表示结束
     */
    public static String next(List<FormItem> items, String currentCode, Map<String, Answer> answers) {
        String target = null;
        int startIdx = 0;
        if (currentCode != null && !FuConstants.ITEM_IDENTITY.equals(currentCode)) {
            FormItem cur = find(items, currentCode);
            Answer a = answers.get(currentCode);
            if (cur != null && a != null && cur.getOptions() != null) {
                for (FormOption o : cur.getOptions()) {
                    if (StringUtils.isNotBlank(o.getJump()) && Objects.equals(o.getValue(), a.getValue())) {
                        target = o.getJump();
                    }
                }
            }
            if (target == null && cur != null && StringUtils.isNotBlank(cur.getNext())) {
                target = cur.getNext();
            }
            if ("END".equalsIgnoreCase(target)) {
                return null;
            }
            startIdx = items.indexOf(cur) + 1;
            if (target != null) {
                FormItem t = find(items, target);
                if (t != null) {
                    startIdx = items.indexOf(t);
                }
            }
        }
        for (int i = startIdx; i < items.size(); i++) {
            FormItem it = items.get(i);
            if (!answers.containsKey(it.getCode()) && applicable(it, answers)) {
                return it.getCode();
            }
        }
        return null;
    }
}
