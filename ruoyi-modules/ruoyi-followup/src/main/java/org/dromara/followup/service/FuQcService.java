package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.FuAnswer;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuQc;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.vo.FuQcVo;
import org.dromara.followup.engine.AlertRecorder;
import org.dromara.followup.engine.AnswerExtractor;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuAnswerMapper;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuQcMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 随访质控抽检：随机抽取 AI 随访记录，由质控护士逐题复核 AI 识别结果。
 * <p>
 * 产出三类价值：AI 识别准确率（验收 KPI）、漏报异常发现并补发工单、“易错题目 + 患者原话”反哺话术同义词。
 */
@Service
@RequiredArgsConstructor
public class FuQcService {

    private final FuQcMapper qcMapper;
    private final FuRecordMapper recordMapper;
    private final FuTaskMapper taskMapper;
    private final FuFormMapper formMapper;
    private final FuAnswerMapper answerMapper;
    private final AnswerExtractor extractor;
    private final AlertRecorder alertRecorder;

    /** 逐题复核结论 */
    @Data
    public static class ItemReview {
        private String code;
        private Boolean correct;
        /** AI 识别错误时质控给出的正确取值 */
        private Object correctedValue;
    }

    @Data
    public static class ReviewReq {
        private List<ItemReview> items;
        private Boolean missedAbnormal;
        private String comment;
    }

    /**
     * 随机抽样。
     *
     * @param size 抽检数量
     * @param days 最近 N 天
     */
    @Transactional(rollbackFor = Exception.class)
    public int sample(int size, int days) {
        Set<Long> done = qcMapper.selectList(Wrappers.<FuQc>lambdaQuery().select(FuQc::getId, FuQc::getRecordId))
            .stream().map(FuQc::getRecordId).collect(Collectors.toSet());
        List<FuRecord> pool = new ArrayList<>(recordMapper.selectPage(new Page<>(1, 2000, false), Wrappers.<FuRecord>lambdaQuery()
                .select(FuRecord::getId, FuRecord::getTaskId, FuRecord::getChannel, FuRecord::getAnswers)
                .in(FuRecord::getState, FuConstants.REC_FINISHED, FuConstants.REC_ESCALATED)
                .eq(FuRecord::getChannel, FuConstants.CH_AI_CALL)
                .ge(FuRecord::getStartTime, LocalDateTime.now().minusDays(days)))
            .getRecords().stream().filter(r -> !done.contains(r.getId())).toList());
        Collections.shuffle(pool);
        String batch = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        int n = 0;
        for (FuRecord r : pool.subList(0, Math.min(size, pool.size()))) {
            FuTask t = r.getTaskId() == null ? null : taskMapper.selectById(r.getTaskId());
            FuQc qc = new FuQc();
            qc.setRecordId(r.getId());
            qc.setTaskId(r.getTaskId());
            qc.setPatientName(t == null ? null : t.getPatientName());
            qc.setChannel(r.getChannel());
            qc.setBatchNo(batch);
            qc.setStatus("PENDING");
            qc.setItemTotal(FormSupport.answers(r.getAnswers()).size());
            qcMapper.insert(qc);
            n++;
        }
        return n;
    }

    public PageResult<FuQcVo> page(String status, PageQuery pageQuery) {
        Page<FuQcVo> page = qcMapper.selectVoPage(pageQuery.build(), Wrappers.<FuQc>lambdaQuery()
            .eq(StringUtils.isNotBlank(status), FuQc::getStatus, status).orderByDesc(FuQc::getId));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    /**
     * 提交复核：计算准确率，纠正答案（答案明细同步），纠正后新出现的异常补发工单。
     */
    @Transactional(rollbackFor = Exception.class)
    public FuQc review(Long id, ReviewReq req, String reviewer) {
        FuQc qc = qcMapper.selectById(id);
        if (qc == null) {
            throw new ServiceException("抽检记录不存在");
        }
        FuRecord rec = recordMapper.selectById(qc.getRecordId());
        FuForm form = rec == null ? null : formMapper.selectById(rec.getFormId());
        if (form == null) {
            throw new ServiceException("随访记录或表单不存在");
        }
        List<FormItem> items = FormSupport.items(form.getItems());
        Map<String, Answer> answers = FormSupport.answers(rec.getAnswers());
        FuTask task = rec.getTaskId() == null ? null : taskMapper.selectById(rec.getTaskId());
        int total = 0;
        int correct = 0;
        List<ItemReview> reviews = req.getItems() == null ? List.of() : req.getItems();
        for (ItemReview ir : reviews) {
            if (ir.getCode() == null || ir.getCorrect() == null) {
                continue;
            }
            total++;
            if (ir.getCorrect()) {
                correct++;
                continue;
            }
            FormItem item = FormSupport.find(items, ir.getCode());
            if (item == null || ir.getCorrectedValue() == null) {
                continue;
            }
            Answer fixed = extractor.fromValue(item, ir.getCorrectedValue(), "QC");
            if (fixed == null) {
                continue;
            }
            Answer old = answers.get(item.getCode());
            fixed.setRaw(old == null ? null : old.getRaw());
            answers.put(item.getCode(), fixed);
            answerMapper.update(null, Wrappers.<FuAnswer>lambdaUpdate()
                .set(FuAnswer::getAnswerValue, fixed.getValue())
                .set(FuAnswer::getAnswerLabel, fixed.getLabel())
                .set(FuAnswer::getAnswerNumber, fixed.getNumber())
                .set(FuAnswer::getScore, fixed.getScore())
                .set(FuAnswer::getAbnormal, fixed.getAbnormal())
                .set(FuAnswer::getSource, "QC")
                .eq(FuAnswer::getRecordId, rec.getId()).eq(FuAnswer::getItemCode, item.getCode()));
            boolean newlyAbnormal = StringUtils.isNotBlank(fixed.getAbnormal()) && (old == null || StringUtils.isBlank(old.getAbnormal()));
            if (newlyAbnormal && task != null) {
                alertRecorder.raise(task, rec.getId(), fixed.getAbnormal(), "SYMPTOM", item.getCode(),
                    "【质控补报】" + item.getTitle() + "：" + fixed.getLabel(), fixed.getRaw(),
                    StringUtils.defaultIfBlank(fixed.getTip(), "质控发现 AI 漏识别异常，请回访评估"));
            }
        }
        if (total < answers.size()) {
            // 未逐题标注的默认视为正确
            correct += answers.size() - total;
            total = answers.size();
        }
        String risk = FuConstants.RISK_NONE;
        for (Answer a : answers.values()) {
            risk = FuConstants.maxRisk(risk, a.getAbnormal());
        }
        rec.setAnswers(JsonUtils.toJsonString(answers));
        rec.setRiskLevel(FuConstants.maxRisk(rec.getRiskLevel(), risk));
        recordMapper.updateById(rec);

        qc.setItemTotal(total);
        qc.setItemCorrect(correct);
        qc.setAccuracy(total == 0 ? null : BigDecimal.valueOf(correct * 100.0 / total).setScale(1, RoundingMode.HALF_UP));
        qc.setMissedAbnormal(Boolean.TRUE.equals(req.getMissedAbnormal()) ? "1" : "0");
        qc.setDetail(JsonUtils.toJsonString(reviews));
        qc.setComment(req.getComment());
        qc.setReviewerName(reviewer);
        qc.setReviewTime(LocalDateTime.now());
        qc.setStatus("DONE");
        qcMapper.updateById(qc);
        return qc;
    }

    /**
     * 质控统计：总体准确率、漏报率、易错题目（含 AI 误识别的患者原话，用于补充同义词）。
     */
    public Map<String, Object> stats() {
        List<FuQc> done = qcMapper.selectList(Wrappers.<FuQc>lambdaQuery().eq(FuQc::getStatus, "DONE"));
        long items = done.stream().mapToLong(q -> q.getItemTotal() == null ? 0 : q.getItemTotal()).sum();
        long correct = done.stream().mapToLong(q -> q.getItemCorrect() == null ? 0 : q.getItemCorrect()).sum();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("reviewed", done.size());
        m.put("pending", qcMapper.selectCount(Wrappers.<FuQc>lambdaQuery().eq(FuQc::getStatus, "PENDING")));
        m.put("accuracy", items == 0 ? null : Math.round(correct * 1000.0 / items) / 10.0);
        m.put("missedAbnormal", done.stream().filter(q -> "1".equals(q.getMissedAbnormal())).count());
        Map<String, List<String>> errors = new LinkedHashMap<>();
        for (FuQc q : done) {
            List<ItemReview> list = StringUtils.isBlank(q.getDetail()) ? List.of() : JsonUtils.parseArray(q.getDetail(), ItemReview.class);
            FuRecord rec = recordMapper.selectById(q.getRecordId());
            Map<String, Answer> answers = rec == null ? Map.of() : FormSupport.answers(rec.getAnswers());
            for (ItemReview ir : list) {
                if (Boolean.FALSE.equals(ir.getCorrect())) {
                    Answer a = answers.get(ir.getCode());
                    errors.computeIfAbsent(ir.getCode(), k -> new ArrayList<>()).add(a == null ? "" : StringUtils.defaultString(a.getRaw()));
                }
            }
        }
        List<Map<String, Object>> weak = new ArrayList<>();
        errors.forEach((code, raws) -> {
            Map<String, Object> w = new LinkedHashMap<>();
            w.put("itemCode", code);
            w.put("errors", raws.size());
            w.put("samples", raws.stream().filter(StringUtils::isNotBlank).distinct().limit(5).toList());
            weak.add(w);
        });
        weak.sort((a, b) -> Integer.compare((Integer) b.get("errors"), (Integer) a.get("errors")));
        m.put("weakItems", weak);
        return m;
    }
}
