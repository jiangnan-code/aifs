package org.dromara.followup.engine;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 口语数值解析：支持阿拉伯数字与中文数字（“三十七度五”“一百四十五”“一百二”“两斤半”“七点八”）。
 */
public final class NumberParser {

    private NumberParser() {
    }

    private static final Pattern ARABIC = Pattern.compile("-?\\d+(\\.\\d+)?");
    private static final Pattern CHINESE = Pattern.compile("[零〇一二两三四五六七八九十百千]+([点度][零〇一二两三四五六七八九]+|[斤个块岁]?半)?");

    /** 量词短语里的“一”不是答案数值：“一分钟九十多”“一点都不疼”“一天两次” */
    private static final Pattern QUALIFIER = Pattern.compile("(?<![零〇一二两三四五六七八九十百])(一分钟|每分钟|一天|每天|一次|一会儿?|一下|一点(?![零〇一二两三四五六七八九])|一直|一般|一样|一共|一年|一个月|一周|一礼拜|一阵|一顿|一回)");
    /** 相邻数字表示的约数区间：“八九分”“七八十”“三四天”取下限 */
    private static final Pattern RANGE = Pattern.compile("([一二三四五六七八])([两二三四五六七八九])(?=[十百千]?)");
    private static final Pattern ARABIC_DEGREE = Pattern.compile("(\\d{2})度(\\d)");

    public static BigDecimal parse(String text) {
        if (text == null) {
            return null;
        }
        String t = text;
        // “38度5”= 38.5
        Matcher dm = ARABIC_DEGREE.matcher(t);
        if (dm.find()) {
            return new BigDecimal(dm.group(1) + "." + dm.group(2));
        }
        Matcher m = ARABIC.matcher(t);
        if (m.find()) {
            return new BigDecimal(m.group());
        }
        t = QUALIFIER.matcher(t).replaceAll(" ");
        Matcher rm = RANGE.matcher(t);
        StringBuilder sb = new StringBuilder();
        while (rm.find()) {
            int a = digit(rm.group(1).charAt(0));
            int b = digit(rm.group(2).charAt(0));
            rm.appendReplacement(sb, b == a + 1 ? rm.group(1) : rm.group());
        }
        rm.appendTail(sb);
        t = sb.toString();
        Matcher c = CHINESE.matcher(t);
        while (c.find()) {
            String g = c.group();
            // “一下”“一点点”等非数值短语的粗过滤
            if (g.equals("一") && t.contains("一下")) {
                continue;
            }
            BigDecimal v = parseChinese(g);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    static BigDecimal parseChinese(String s) {
        String intPart = s;
        String frac = null;
        boolean half = false;
        int idx = indexOfAny(s, '点', '度');
        if (idx >= 0) {
            intPart = s.substring(0, idx);
            frac = s.substring(idx + 1);
        } else if (s.endsWith("半")) {
            intPart = s.substring(0, s.length() - 1).replaceAll("[斤个块岁]$", "");
            half = true;
        }
        Long iv = parseChineseInt(intPart);
        if (iv == null) {
            return null;
        }
        BigDecimal result = BigDecimal.valueOf(iv);
        if (frac != null && !frac.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (char ch : frac.toCharArray()) {
                int d = digit(ch);
                if (d < 0) {
                    break;
                }
                sb.append(d);
            }
            if (!sb.isEmpty()) {
                result = new BigDecimal(iv + "." + sb);
            }
        } else if (half) {
            result = result.add(new BigDecimal("0.5"));
        }
        return result;
    }

    private static int indexOfAny(String s, char a, char b) {
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == a || s.charAt(i) == b) {
                return i;
            }
        }
        return -1;
    }

    static Long parseChineseInt(String s) {
        if (s.isEmpty()) {
            return null;
        }
        // 纯数字串：如“一三八”
        boolean allDigits = s.chars().allMatch(ch -> digit((char) ch) >= 0);
        if (allDigits && s.length() > 1) {
            StringBuilder sb = new StringBuilder();
            s.chars().forEach(ch -> sb.append(digit((char) ch)));
            return Long.parseLong(sb.toString());
        }
        long total = 0;
        long current = 0;
        int lastUnit = 1;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            int d = digit(ch);
            if (d >= 0) {
                current = d;
                continue;
            }
            int unit = switch (ch) {
                case '十' -> 10;
                case '百' -> 100;
                case '千' -> 1000;
                default -> -1;
            };
            if (unit < 0) {
                return null;
            }
            if (current == 0 && unit == 10) {
                current = 1;
            }
            total += current * unit;
            current = 0;
            lastUnit = unit;
        }
        if (current > 0) {
            // “一百二” = 120，“三千五” = 3500
            boolean abbreviated = lastUnit >= 100 && s.length() >= 2 && digit(s.charAt(s.length() - 2)) < 0;
            total += abbreviated ? current * (lastUnit / 10) : current;
        }
        return total;
    }

    static int digit(char ch) {
        return switch (ch) {
            case '零', '〇' -> 0;
            case '一' -> 1;
            case '二', '两' -> 2;
            case '三' -> 3;
            case '四' -> 4;
            case '五' -> 5;
            case '六' -> 6;
            case '七' -> 7;
            case '八' -> 8;
            case '九' -> 9;
            default -> -1;
        };
    }
}
