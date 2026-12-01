package org.dromara.followup.engine;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.followup.domain.FuEducation;
import org.dromara.followup.mapper.FuEducationMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 知识库检索（RAG 的 R）：宣教内容按段落切块，中文字符二元组 TF-IDF 余弦相似度，
 * 叠加手术类型 / 围术期阶段过滤与加权。零外部依赖、可离线运行；数据量大时可替换为向量库。
 */
@Component
@RequiredArgsConstructor
public class KnowledgeRetriever {

    private final FuEducationMapper educationMapper;

    /** 知识块（vector=标题+正文，titleVector=仅标题，用于问句与问答型标题的匹配） */
    public record Chunk(Long educationId, String title, String text, String pmtDimension, String surgeryTypes,
                        String phase, String contentType, Map<String, Double> vector, Map<String, Double> titleVector) {
    }

    /** 口语同义词归一（患者说法 → 知识库用语），检索前对问句和知识同时处理 */
    private static final String[][] SYNONYMS = {
        {"上瘾", "成瘾"}, {"疼", "痛"}, {"止疼", "止痛"}, {"止痛泵", "镇痛泵"}, {"自控泵", "镇痛泵"},
        {"刀口", "伤口"}, {"切口", "伤口"}, {"下地", "下床"}, {"走路", "行走"}, {"睡不着", "失眠"}, {"睡不好", "失眠"},
        {"想吐", "恶心"}, {"拉不出", "便秘"}, {"大便干", "便秘"}, {"害怕", "担心"}, {"紧张", "焦虑"},
        {"吃药", "用药"}, {"止痛片", "止痛药"}, {"冰敷", "冷敷"}, {"冰袋", "冷敷"}, {"没大便", "便秘"}, {"解不出", "便秘"}, {"按多", "过量"}, {"多按", "过量"}, {"忍着", "硬扛"}, {"扛着", "硬扛"}
    };

    public static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String t = s;
        for (String[] p : SYNONYMS) {
            t = t.replace(p[0], p[1]);
        }
        return t;
    }

    /** 检索结果 */
    public record Hit(Chunk chunk, double score) {
    }

    private volatile List<Chunk> chunks = List.of();
    private volatile Map<String, Double> idf = Map.of();
    private volatile LocalDateTime builtAt;
    private volatile long fingerprint = -1;

    /**
     * 检索 topK 知识块。
     *
     * @param surgeryType 患者手术类型（可空），匹配的知识块加权，不匹配的专科知识块降权
     * @param postDay     术后天数（术前为负，可空）
     */
    public List<Hit> search(String query, String surgeryType, Integer postDay, int topK) {
        ensureIndex();
        String nq = normalize(query);
        Map<String, Double> q = vectorize(nq, idf);
        if (q.isEmpty()) {
            return List.of();
        }
        List<Hit> hits = new ArrayList<>();
        for (Chunk c : chunks) {
            double body = cosine(q, c.vector());
            double title = cosine(q, c.titleVector());
            // 问答型知识以“问题”为标题，问句与标题相似时直接命中
            double s = "QA".equals(c.contentType()) ? 0.45 * body + 0.55 * title : 0.55 * body + 0.45 * title;
            if (s <= 0) {
                continue;
            }
            if (StringUtils.isNotBlank(c.surgeryTypes())) {
                s *= surgeryType != null && c.surgeryTypes().contains(surgeryType) ? 1.3 : 0.6;
            }
            if (postDay != null && StringUtils.isNotBlank(c.phase())) {
                boolean pre = postDay < 0;
                if ("PRE".equals(c.phase()) && !pre || "POST".equals(c.phase()) && pre) {
                    s *= 0.8;
                }
            }
            hits.add(new Hit(c, s));
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed());
        // 同一文档最多取 2 块，保证来源多样
        List<Hit> out = new ArrayList<>();
        Map<Long, Integer> perDoc = new HashMap<>();
        for (Hit h : hits) {
            if (perDoc.merge(h.chunk().educationId(), 1, Integer::sum) <= 2) {
                out.add(h);
            }
            if (out.size() >= topK) {
                break;
            }
        }
        return out;
    }

    /** 宣教内容变化后强制重建 */
    public void invalidate() {
        fingerprint = -1;
    }

    private synchronized void ensureIndex() {
        // 每 5 分钟检查一次内容是否变化（条数 + 最近更新时间）
        if (builtAt != null && builtAt.isAfter(LocalDateTime.now().minusMinutes(5)) && fingerprint != -1) {
            return;
        }
        List<FuEducation> docs = educationMapper.selectList(Wrappers.<FuEducation>lambdaQuery().eq(FuEducation::getStatus, "0"));
        long fp = docs.size() * 31L + docs.stream().map(d -> d.getUpdateTime() == null ? d.getCreateTime() : d.getUpdateTime())
            .filter(Objects::nonNull).mapToLong(t -> t.hashCode()).sum();
        if (fp == fingerprint) {
            builtAt = LocalDateTime.now();
            return;
        }
        List<String[]> raw = new ArrayList<>();
        List<FuEducation> owners = new ArrayList<>();
        for (FuEducation d : docs) {
            for (String part : split(plain(d.getContent()))) {
                raw.add(new String[]{d.getTitle(), part});
                owners.add(d);
            }

        }
        // IDF
        Map<String, Integer> df = new HashMap<>();
        for (String[] r : raw) {
            for (String g : grams(normalize(r[0] + " " + r[1])).keySet()) {
                df.merge(g, 1, Integer::sum);
            }
        }
        int n = Math.max(1, raw.size());
        Map<String, Double> newIdf = new HashMap<>();
        df.forEach((g, c) -> newIdf.put(g, Math.log(1.0 + n / (double) c)));
        List<Chunk> list = new ArrayList<>();
        for (int i = 0; i < raw.size(); i++) {
            FuEducation d = owners.get(i);
            // 标题重复一次以提高标题权重
            Map<String, Double> v = vectorize(normalize(raw.get(i)[0] + " " + raw.get(i)[1]), newIdf);
            Map<String, Double> tv = vectorize(normalize(raw.get(i)[0]), newIdf);
            list.add(new Chunk(d.getId(), d.getTitle(), raw.get(i)[1], d.getPmtDimension(), d.getSurgeryTypes(),
                d.getPhase(), d.getContentType(), v, tv));
        }
        idf = newIdf;
        chunks = list;
        fingerprint = fp;
        builtAt = LocalDateTime.now();
    }

    /** 去 HTML 标签 */
    public static String plain(String html) {
        if (html == null) {
            return "";
        }
        return html.replaceAll("(?i)<br\\s*/?>|</p>|</li>|</h\\d>", "\n").replaceAll("<[^>]+>", "")
            .replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&").trim();
    }

    private static List<String> split(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String line : text.split("\n")) {
            String l = line.trim();
            if (l.isEmpty()) {
                continue;
            }
            if (cur.length() + l.length() > 220 && !cur.isEmpty()) {
                out.add(cur.toString());
                cur.setLength(0);
            }
            cur.append(l).append(' ');
        }
        if (!cur.isEmpty()) {
            out.add(cur.toString().trim());
        }
        return out;
    }

    /** 疑问 / 虚词二元组，对检索无区分度 */
    private static final java.util.Set<String> STOP = java.util.Set.of("会不", "不会", "怎么", "么办", "什么", "可以", "能不",
        "不能", "是不", "不是", "有没", "没有", "一下", "了会", "我的", "我们", "你们", "这个", "那个", "现在", "时候", "的时",
        "要不", "不要", "需要", "应该", "如果", "还是", "就是", "一个", "多久", "吗啊", "了吗", "会出", "出事");

    private static Map<String, Integer> grams(String s) {
        Map<String, Integer> m = new HashMap<>();
        String t = s.replaceAll("[\\p{Punct}\\s，。、？！：；“”‘’（）《》【】…·]+", " ");
        for (String seg : t.split(" ")) {
            for (int i = 0; i < seg.length(); i++) {
                char c = seg.charAt(i);
                if (Character.isLetterOrDigit(c) && i + 1 < seg.length()) {
                    String g = seg.substring(i, i + 2);
                    if (!STOP.contains(g)) {
                        m.merge(g, 1, Integer::sum);
                    }
                }
            }
        }
        return m;
    }

    private static Map<String, Double> vectorize(String s, Map<String, Double> idf) {
        Map<String, Double> v = new HashMap<>();
        grams(s).forEach((g, tf) -> {
            Double w = idf.get(g);
            if (w != null) {
                v.put(g, (1 + Math.log(tf)) * w);
            }
        });
        return v;
    }

    private static double cosine(Map<String, Double> a, Map<String, Double> b) {
        double dot = 0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            Double y = b.get(e.getKey());
            if (y != null) {
                dot += e.getValue() * y;
            }
        }
        if (dot == 0) {
            return 0;
        }
        return dot / (norm(a) * norm(b));
    }

    private static double norm(Map<String, Double> v) {
        double s = 0;
        for (double x : v.values()) {
            s += x * x;
        }
        return Math.sqrt(s);
    }

}
