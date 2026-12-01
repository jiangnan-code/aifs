package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuAlert;
import org.dromara.followup.domain.FuChatLog;
import org.dromara.followup.domain.FuCheckin;
import org.dromara.followup.domain.FuEducation;
import org.dromara.followup.domain.FuEducationRecord;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.engine.KnowledgeRetriever;
import org.dromara.followup.engine.KnowledgeRetriever.Hit;
import org.dromara.followup.engine.LlmClient;
import org.dromara.followup.engine.SafetyGuard;
import org.dromara.followup.mapper.FuAlertMapper;
import org.dromara.followup.mapper.FuChatLogMapper;
import org.dromara.followup.mapper.FuCheckinMapper;
import org.dromara.followup.mapper.FuEducationMapper;
import org.dromara.followup.mapper.FuEducationRecordMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 患者端健康教育智能体（围术期疼痛 PMT 研究等场景）。
 * <ul>
 *     <li>智能问答：知识库检索（RAG）+ 大模型按保护动机理论组织回答，答后推荐 3 个延伸问题；无大模型时直接返回知识原文；</li>
 *     <li>个性化推送：按手术类型、术后天数、PMT 维度覆盖度推荐今日学习内容；</li>
 *     <li>行为促进：疼痛 NRS 自评、用药与功能锻炼打卡，给出基于 PMT 的即时反馈；</li>
 *     <li>心理支持：情绪自评与焦虑相关提问时给予支持性回应和心理支持内容；</li>
 *     <li>安全：危机 / 急症表述立即给出就医指引并生成工单；对照组患者不开放，避免研究污染。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FuPatientAgentService {

    public static final List<String> PMT = List.of("SEVERITY", "VULNERABILITY", "RESPONSE_EFFICACY", "SELF_EFFICACY", "RESPONSE_COST");
    private static final Map<String, String> PMT_LABEL = Map.of("SEVERITY", "严重性", "VULNERABILITY", "易感性",
        "RESPONSE_EFFICACY", "反应效能", "SELF_EFFICACY", "自我效能", "RESPONSE_COST", "反应成本");

    private final FuPatientMapper patientMapper;
    private final FuEducationMapper educationMapper;
    private final FuEducationRecordMapper educationRecordMapper;
    private final FuCheckinMapper checkinMapper;
    private final FuChatLogMapper chatLogMapper;
    private final FuAlertMapper alertMapper;
    private final KnowledgeRetriever retriever;
    private final LlmClient llmClient;
    private final SafetyGuard guard;
    private final FollowupProperties properties;

    // ------------------------------------------------------------------ 首页

    public Map<String, Object> home(String token) {
        FuPatient p = patient(token);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("hospital", properties.getHospitalName());
        m.put("name", mask(p.getPatientName()));
        m.put("surgeryType", p.getSurgeryType());
        m.put("operationName", p.getOperationName());
        Integer hours = hoursAfter(p);
        m.put("hoursAfterSurgery", hours);
        m.put("stage", stage(hours));
        m.put("recommend", recommend(p, 3));
        LocalDateTime today = LocalDate.now().atStartOfDay();
        List<FuCheckin> todays = checkinMapper.selectList(Wrappers.<FuCheckin>lambdaQuery()
            .eq(FuCheckin::getPatientId, p.getId()).ge(FuCheckin::getCheckinTime, today));
        Map<String, Object> done = new LinkedHashMap<>();
        for (String t : List.of("PAIN", "MED", "EXERCISE", "MOOD")) {
            done.put(t, todays.stream().anyMatch(c -> t.equals(c.getCheckinType())));
        }
        m.put("todayDone", done);
        m.put("painTrend", checkinMapper.selectPage(new Page<>(1, 14, false), Wrappers.<FuCheckin>lambdaQuery()
                .eq(FuCheckin::getPatientId, p.getId()).eq(FuCheckin::getCheckinType, "PAIN")
                .orderByDesc(FuCheckin::getCheckinTime)).getRecords()
            .stream().sorted(Comparator.comparing(FuCheckin::getCheckinTime))
            .map(c -> Map.of("time", c.getCheckinTime().toString().replace('T', ' ').substring(5, 16), "score", c.getScore()))
            .toList());
        m.put("suggestions", suggestions(p, Set.of(), 4));
        return m;
    }

    // ------------------------------------------------------------------ 智能问答

    public Map<String, Object> ask(String token, String question) {
        FuPatient p = patient(token);
        String q = StringUtils.trimToEmpty(question);
        if (q.isEmpty() || q.length() > 300) {
            throw new ServiceException("请输入 1-300 字的问题");
        }
        Integer hours = hoursAfter(p);
        Map<String, Object> r = new LinkedHashMap<>();
        Set<SafetyGuard.Intent> intents = guard.detect(q);
        if (intents.contains(SafetyGuard.Intent.CRISIS) || intents.contains(SafetyGuard.Intent.EMERGENCY)) {
            boolean crisis = intents.contains(SafetyGuard.Intent.CRISIS);
            String answer = crisis
                ? "听到您这么说我很担心您。您并不孤单，我已经通知医护人员尽快联系您。如果您有危险，请立即拨打 120 或心理援助热线 12356。"
                : "您描述的情况可能比较紧急。住院期间请立即按床头呼叫铃找护士；已出院请立即拨打 120 或到最近医院急诊。我已同步通知医护人员。";
            raise(p, crisis ? "SAFETY" : "SYMPTOM", crisis ? "患者在智能体中表达自伤/轻生念头" : "患者在智能体中描述急危症状", q);
            r.put("answer", answer);
            r.put("urgent", true);
            r.put("followups", List.of());
            r.put("sources", List.of());
            r.put("mode", "SAFETY");
            r.put("logId", log(p, q, answer, List.of(), Set.of(), List.of(), "SAFETY", hours));
            return r;
        }
        Integer postDay = hours == null ? null : Math.floorDiv(hours, 24);
        List<Hit> hits = retriever.search(q, p.getSurgeryType(), postDay, 4);
        List<Map<String, Object>> sources = new ArrayList<>();
        Set<String> dims = new LinkedHashSet<>();
        Set<Long> seen = new LinkedHashSet<>();
        for (Hit h : hits) {
            if (seen.add(h.chunk().educationId())) {
                sources.add(Map.of("id", String.valueOf(h.chunk().educationId()), "title", h.chunk().title()));
            }
            if (h.chunk().pmtDimension() != null) {
                dims.add(h.chunk().pmtDimension());
            }
        }
        String answer;
        List<String> followups = new ArrayList<>();
        String mode;
        Optional<JsonNode> llm = hits.isEmpty() ? Optional.empty() : llmAnswer(p, q, hits);
        if (llm.isPresent() && StringUtils.isNotBlank(llm.get().path("answer").asString(""))) {
            answer = llm.get().path("answer").asString("");
            for (JsonNode f : llm.get().path("followups")) {
                if (followups.size() < 3 && StringUtils.isNotBlank(f.asString(""))) {
                    followups.add(f.asString(""));
                }
            }
            mode = "LLM";
        } else if (!hits.isEmpty() && hits.get(0).score() >= 0.08) {
            // 无大模型：直接返回最相关的知识原文（可溯源、零幻觉）
            answer = hits.get(0).chunk().text();
            if (hits.size() > 1 && !hits.get(1).chunk().educationId().equals(hits.get(0).chunk().educationId())
                && hits.get(1).score() > hits.get(0).score() * 0.7) {
                answer += "\n\n另外：" + hits.get(1).chunk().text();
            }
            mode = "RETRIEVAL";
        } else {
            answer = "这个问题我的知识库里暂时没有准确的答案，建议您咨询主管医生或责任护士。您也可以看看下面这些常见问题。";
            mode = "RETRIEVAL";
        }
        if (intents.contains(SafetyGuard.Intent.NEGATIVE)) {
            answer += "\n\n疼痛和担心是手术后很常见的感受，您已经在主动了解和应对，这本身就很好。需要的话随时可以找护士聊一聊。";
        }
        if (followups.size() < 3) {
            followups.addAll(suggestions(p, seen, 3 - followups.size()));
        }
        r.put("answer", answer);
        r.put("urgent", false);
        r.put("sources", sources);
        r.put("dimensions", dims.stream().map(d -> PMT_LABEL.getOrDefault(d, d)).toList());
        r.put("followups", followups);
        r.put("mode", mode);
        r.put("logId", log(p, q, answer, sources, dims, followups, mode, hours));
        return r;
    }

    public void feedback(String token, Long logId, boolean helpful) {
        FuPatient p = patient(token);
        FuChatLog log = chatLogMapper.selectById(logId);
        if (log == null || !p.getId().equals(log.getPatientId())) {
            throw new ServiceException("记录不存在");
        }
        log.setHelpful(helpful ? "1" : "0");
        chatLogMapper.updateById(log);
    }

    private Optional<JsonNode> llmAnswer(FuPatient p, String q, List<Hit> hits) {
        if (!llmClient.available()) {
            return Optional.empty();
        }
        StringBuilder kb = new StringBuilder();
        int i = 1;
        for (Hit h : hits) {
            kb.append("[").append(i++).append("]《").append(h.chunk().title()).append("》(")
                .append(PMT_LABEL.getOrDefault(StringUtils.defaultString(h.chunk().pmtDimension()), "通用")).append(") ")
                .append(h.chunk().text()).append("\n");
        }
        String system = """
            你是医院的围术期疼痛健康教育助手，面向手术患者。请基于保护动机理论（PMT）组织回答：
            1) 实事求是说明疼痛未控制好的影响与风险（严重性、易感性），不夸大、不制造恐慌；
            2) 重点说明有效的应对方法及其效果（反应效能）；
            3) 给出患者自己能做到的具体步骤，增强信心（自我效能）；
            4) 说明如何降低执行中的顾虑和障碍（反应成本），如对止痛药成瘾的误解。
            硬性规则：只能依据【知识库】内容回答，知识库没有的内容回答“建议咨询您的主管医生或护士”；
            不给出具体药物名称和剂量的调整建议；口语化、温和，150 字以内；
            最后给出 3 个患者接下来可能想问的问题（每个 20 字以内）。
            只输出 JSON：{"answer":"...","followups":["...","...","..."]}
            """;
        String user = "患者情况：" + StringUtils.defaultIfBlank(p.getSurgeryType(), "手术") + "患者，"
            + stage(hoursAfter(p)) + "。\n【知识库】\n" + kb + "\n患者提问：" + q;
        return llmClient.chatJson(system, user);
    }

    /** 推荐延伸问题：优先问答型知识的标题 */
    private List<String> suggestions(FuPatient p, Set<Long> exclude, int n) {
        List<FuEducation> docs = educationMapper.selectList(Wrappers.<FuEducation>lambdaQuery()
            .select(FuEducation::getId, FuEducation::getTitle, FuEducation::getContentType, FuEducation::getSurgeryTypes,
                FuEducation::getPhase, FuEducation::getDayFrom, FuEducation::getDayTo, FuEducation::getPmtDimension)
            .eq(FuEducation::getStatus, "0").eq(FuEducation::getContentType, "QA"));
        Integer hours = hoursAfter(p);
        Integer day = hours == null ? null : Math.floorDiv(hours, 24);
        return docs.stream().filter(d -> !exclude.contains(d.getId()))
            .filter(d -> fits(d, p.getSurgeryType(), day))
            .map(FuEducation::getTitle).distinct().limit(n).toList();
    }

    // ------------------------------------------------------------------ 个性化推送

    /**
     * 今日推荐：按 手术类型 + 术后天数窗口 过滤，未读优先、PMT 维度覆盖最少者优先。
     */
    public List<Map<String, Object>> recommend(FuPatient p, int n) {
        Integer hours = hoursAfter(p);
        Integer day = hours == null ? null : Math.floorDiv(hours, 24);
        List<FuEducation> docs = educationMapper.selectList(Wrappers.<FuEducation>lambdaQuery()
            .select(FuEducation::getId, FuEducation::getTitle, FuEducation::getSummary, FuEducation::getCategory,
                FuEducation::getPmtDimension, FuEducation::getSurgeryTypes, FuEducation::getPhase, FuEducation::getDayFrom,
                FuEducation::getDayTo, FuEducation::getContentType)
            .eq(FuEducation::getStatus, "0").ne(FuEducation::getContentType, "QA").isNotNull(FuEducation::getPmtDimension));
        List<FuEducationRecord> read = educationRecordMapper.selectList(Wrappers.<FuEducationRecord>lambdaQuery()
            .eq(FuEducationRecord::getPatientId, p.getId()).isNotNull(FuEducationRecord::getReadTime));
        Set<Long> readIds = read.stream().map(FuEducationRecord::getEducationId).collect(Collectors.toSet());
        Map<String, Long> dimRead = new LinkedHashMap<>();
        PMT.forEach(d -> dimRead.put(d, 0L));
        docs.stream().filter(d -> readIds.contains(d.getId()) && d.getPmtDimension() != null)
            .forEach(d -> dimRead.merge(d.getPmtDimension(), 1L, Long::sum));
        return docs.stream()
            .filter(d -> !readIds.contains(d.getId()))
            .filter(d -> fits(d, p.getSurgeryType(), day))
            .sorted(Comparator.<FuEducation>comparingLong(d -> dimRead.getOrDefault(d.getPmtDimension(), 0L))
                .thenComparing(d -> StringUtils.isBlank(d.getSurgeryTypes()) ? 1 : 0))
            .limit(n)
            .map(d -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", String.valueOf(d.getId()));
                m.put("title", d.getTitle());
                m.put("summary", d.getSummary());
                m.put("contentType", d.getContentType());
                m.put("dimension", PMT_LABEL.getOrDefault(d.getPmtDimension(), ""));
                return m;
            }).toList();
    }

    private boolean fits(FuEducation d, String surgeryType, Integer day) {
        if (StringUtils.isNotBlank(d.getSurgeryTypes()) && (surgeryType == null || !d.getSurgeryTypes().contains(surgeryType))) {
            return false;
        }
        if (day == null) {
            return true;
        }
        if (d.getDayFrom() != null && day < d.getDayFrom()) {
            return false;
        }
        return d.getDayTo() == null || day <= d.getDayTo();
    }

    /**
     * 打开文章：记录阅读（宣教阅读率与 PMT 维度覆盖用于干预依从性分析）。
     */
    public Map<String, Object> article(String token, Long educationId) {
        FuPatient p = patient(token);
        FuEducation e = educationMapper.selectById(educationId);
        if (e == null || !"0".equals(e.getStatus())) {
            throw new ServiceException("内容不存在");
        }
        FuEducationRecord r = educationRecordMapper.selectOne(Wrappers.<FuEducationRecord>lambdaQuery()
            .eq(FuEducationRecord::getPatientId, p.getId()).eq(FuEducationRecord::getEducationId, educationId)
            .orderByDesc(FuEducationRecord::getId), false);
        if (r == null) {
            r = new FuEducationRecord();
            r.setEducationId(educationId);
            r.setTitle(e.getTitle());
            r.setPatientId(p.getId());
            r.setPatientName(p.getPatientName());
            r.setSource("AGENT");
            r.setReason("智能体推荐 / 主动阅读");
            r.setAccessToken(UUID.randomUUID().toString().replace("-", ""));
            r.setSendTime(LocalDateTime.now());
            r.setReadCount(0);
            educationRecordMapper.insert(r);
        }
        if (r.getReadTime() == null) {
            r.setReadTime(LocalDateTime.now());
        }
        r.setReadCount((r.getReadCount() == null ? 0 : r.getReadCount()) + 1);
        educationRecordMapper.updateById(r);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("title", e.getTitle());
        m.put("category", e.getCategory());
        m.put("dimension", PMT_LABEL.getOrDefault(StringUtils.defaultString(e.getPmtDimension()), ""));
        m.put("contentType", e.getContentType());
        m.put("mediaUrl", e.getMediaUrl());
        m.put("content", e.getContent());
        return m;
    }

    // ------------------------------------------------------------------ 行为促进 / 心理支持

    /**
     * 打卡并返回基于 PMT 的即时反馈。
     */
    public Map<String, Object> checkin(String token, String type, BigDecimal score, Boolean done, String note) {
        FuPatient p = patient(token);
        if (!List.of("PAIN", "MED", "EXERCISE", "MOOD").contains(type)) {
            throw new ServiceException("打卡类型不正确");
        }
        if ("PAIN".equals(type) && (score == null || score.intValue() < 0 || score.intValue() > 10)) {
            throw new ServiceException("疼痛评分应为 0-10");
        }
        if ("MOOD".equals(type) && (score == null || score.intValue() < 1 || score.intValue() > 5)) {
            throw new ServiceException("情绪评分应为 1-5");
        }
        FuCheckin prev = "PAIN".equals(type) ? checkinMapper.selectPage(new Page<>(1, 1, false), Wrappers.<FuCheckin>lambdaQuery()
            .eq(FuCheckin::getPatientId, p.getId()).eq(FuCheckin::getCheckinType, "PAIN")
            .orderByDesc(FuCheckin::getCheckinTime)).getRecords().stream().findFirst().orElse(null) : null;
        FuCheckin c = new FuCheckin();
        c.setPatientId(p.getId());
        c.setCheckinType(type);
        c.setScore(score);
        c.setDone(done == null ? null : done ? "1" : "0");
        c.setNote(StringUtils.substring(note, 0, 200));
        c.setHoursAfterSurgery(hoursAfter(p));
        c.setCheckinTime(LocalDateTime.now());
        checkinMapper.insert(c);

        String fb;
        List<Map<String, Object>> support = List.of();
        switch (type) {
            case "PAIN" -> {
                int s = score.intValue();
                if (s >= 7) {
                    raise(p, "SYMPTOM", "患者自评重度疼痛 NRS=" + s, note);
                    fb = "您现在疼得比较厉害（" + s + " 分），已经通知护士来评估。疼痛是可以被有效控制的，及时告诉医护人员本身就是很重要的一步。";
                } else if (prev != null && prev.getScore() != null && score.compareTo(prev.getScore()) < 0) {
                    fb = "比上次（" + prev.getScore().stripTrailingZeros().toPlainString() + " 分）下降了，说明您的应对方法在起作用，继续保持！";
                } else if (s <= 3) {
                    fb = "疼痛控制得不错（" + s + " 分）。可以在这个状态下按计划做功能锻炼，有助于更快恢复。";
                } else {
                    fb = "已记录（" + s + " 分）。可以试试深呼吸、调整体位等方法；如果影响休息或活动，请告诉护士，按需使用止痛药是安全的。";
                }
            }
            case "MED" -> fb = Boolean.TRUE.equals(done) ? "已记录按时用药。按时规律使用止痛药，比疼到受不了再用效果更好。"
                : "已记录。如果是担心副作用或成瘾而没有用药，可以看看下面的说明，或直接问护士。";
            case "EXERCISE" -> fb = Boolean.TRUE.equals(done) ? "今天的功能锻炼完成了，很棒！循序渐进，每天进步一点点。"
                : "没关系，今天先休息。疼痛控制好之后再练，效果会更好；有困难可以请护士指导。";
            default -> {
                int s = score.intValue();
                if (s <= 2) {
                    fb = "谢谢您愿意告诉我。手术前后紧张、担心都很常见，下面有一些放松的小方法；如果持续情绪低落，护士可以帮您联系心理支持。";
                    support = recommendByCategory("心理支持", 3);
                    if (s == 1) {
                        raise(p, "EMOTION", "患者情绪自评很差（1/5）", note);
                    }
                } else {
                    fb = "已记录今天的心情。保持规律作息和适度活动，对疼痛和情绪都有帮助。";
                }
            }
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("feedback", fb);
        r.put("support", support);
        return r;
    }

    private List<Map<String, Object>> recommendByCategory(String category, int n) {
        return educationMapper.selectList(Wrappers.<FuEducation>lambdaQuery()
                .select(FuEducation::getId, FuEducation::getTitle, FuEducation::getSummary)
                .eq(FuEducation::getStatus, "0").eq(FuEducation::getCategory, category))
            .stream().limit(n).map(e -> Map.<String, Object>of("id", String.valueOf(e.getId()), "title", e.getTitle(),
                "summary", StringUtils.defaultString(e.getSummary()))).toList();
    }

    public List<Map<String, Object>> supportContents(String token) {
        patient(token);
        return recommendByCategory("心理支持", 10);
    }

    // ------------------------------------------------------------------ 工具

    private FuPatient patient(String token) {
        if (StringUtils.length(token) < 16) {
            throw new ServiceException("链接无效");
        }
        FuPatient p = patientMapper.selectOne(Wrappers.<FuPatient>lambdaQuery().eq(FuPatient::getAppToken, token), false);
        if (p == null) {
            throw new ServiceException("链接无效");
        }
        if ("CONTROL".equals(p.getStudyGroup())) {
            // 研究对照组不开放智能体，避免干预污染
            throw new ServiceException("您当前接受常规宣教服务，如有疑问请咨询责任护士");
        }
        return p;
    }

    private Integer hoursAfter(FuPatient p) {
        return p.getSurgeryTime() == null ? null : (int) Duration.between(p.getSurgeryTime(), LocalDateTime.now()).toHours();
    }

    private String stage(Integer hours) {
        if (hours == null) {
            return "围术期";
        }
        if (hours < 0) {
            return "术前（距手术约 " + (-hours / 24 >= 1 ? (-hours / 24) + " 天" : (-hours) + " 小时") + "）";
        }
        return hours < 48 ? "术后 " + hours + " 小时" : "术后第 " + (hours / 24) + " 天";
    }

    private Long log(FuPatient p, String q, String answer, List<Map<String, Object>> sources, Set<String> dims,
                     List<String> followups, String mode, Integer hours) {
        FuChatLog l = new FuChatLog();
        l.setPatientId(p.getId());
        l.setQuestion(q);
        l.setAnswer(StringUtils.substring(answer, 0, 2000));
        l.setSourceIds(sources.stream().map(s -> String.valueOf(s.get("id"))).collect(Collectors.joining(",")));
        l.setPmtDimensions(String.join(",", dims));
        l.setFollowups(JsonUtils.toJsonString(followups));
        l.setMode(mode);
        l.setHoursAfterSurgery(hours);
        chatLogMapper.insert(l);
        return l.getId();
    }

    private void raise(FuPatient p, String type, String content, String evidence) {
        FuAlert a = new FuAlert();
        a.setPatientId(p.getId());
        a.setPatientName(p.getPatientName());
        a.setOrgName(p.getOrgName());
        a.setDeptName(p.getDeptName());
        String level = "EMOTION".equals(type) ? FuConstants.RISK_LOW
            : content.startsWith("患者自评重度疼痛") ? FuConstants.RISK_MEDIUM : FuConstants.RISK_HIGH;
        a.setAlertLevel(level);
        a.setAlertType(type);
        a.setContent(content);
        a.setEvidence(StringUtils.substring(evidence, 0, 500));
        a.setSuggestion(FuConstants.RISK_HIGH.equals(level) ? "立即电话/床旁评估" : "护士评估疼痛并按镇痛方案处理");
        a.setStatus(FuConstants.ALERT_OPEN);
        a.setDueTime(LocalDateTime.now().plusHours(FuConstants.RISK_HIGH.equals(level) ? 2 : FuConstants.RISK_MEDIUM.equals(level) ? 4 : 72));
        alertMapper.insert(a);
    }

    private static String mask(String name) {
        return StringUtils.isBlank(name) ? "" : name.charAt(0) + "*".repeat(Math.max(1, name.length() - 1));
    }
}
