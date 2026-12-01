package org.dromara.followup.engine;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.dromara.followup.domain.dto.Turn;
import org.dromara.followup.domain.dto.TurnResult;
import org.dromara.followup.engine.SafetyGuard.Intent;
import org.dromara.followup.domain.FuAnswer;
import org.dromara.followup.domain.FuPlan;
import org.dromara.followup.domain.dto.PlanNode;
import org.dromara.followup.mapper.FuAnswerMapper;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPlanMapper;
import org.dromara.followup.service.IFuEducationService;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * AI 随访对话引擎。
 * <p>
 * 设计原则：“模板主流程 + 大模型理解”。流程（问什么、按什么顺序、何时结束）由表单严格驱动，可审计可复现；
 * 大模型只用于理解患者口语（结构化抽取、槽位填充）和生成小结，绝不生成诊疗建议。
 * 同一引擎同时服务三类入口：Web 话术调试台、语音呼叫平台回调（ASR 文本进 / TTS 文本出）、患者自填问卷。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DialogueEngine {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String[] ACKS = {"好的。", "明白了。", "嗯，记下了。", "好的，谢谢您。"};
    /** 规则 / 模型抽取答案的最低可接受置信度 */
    private static final double ACCEPT = 0.55;
    private static final int MAX_CLARIFY = 2;

    private final FuTaskMapper taskMapper;
    private final FuPatientMapper patientMapper;
    private final FuFormMapper formMapper;
    private final FuRecordMapper recordMapper;
    private final AlertRecorder alertRecorder;
    private final SafetyGuard guard;
    private final AnswerExtractor extractor;
    private final LlmClient llmClient;
    private final FollowupProperties properties;
    private final FuAnswerMapper answerMapper;
    private final FuPlanMapper planMapper;
    private final IFuEducationService educationService;
    private final RiskEngine riskEngine;

    /** 单次会话上下文 */
    private static final class Ctx {
        FuRecord record;
        FuTask task;
        FuPatient patient;
        FuForm form;
        List<FormItem> items;
        Map<String, Answer> answers;
        List<Turn> transcript;
        TurnResult result = new TurnResult();
        boolean live;
    }

    // ================================================================== 会话入口

    /**
     * 针对随访任务开启一次对话（AI 外呼接通时调用）。
     */
    @Transactional(rollbackFor = Exception.class)
    public TurnResult start(Long taskId, String channel) {
        FuTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("随访任务不存在");
        }
        if (!FuConstants.TASK_OPEN.contains(task.getStatus())) {
            throw new ServiceException("任务当前状态不可执行：" + task.getStatus());
        }
        FuPatient patient = patientMapper.selectById(task.getPatientId());
        if (patient == null) {
            throw new ServiceException("患者不存在");
        }
        if ("1".equals(patient.getOptOut())) {
            throw new ServiceException("患者已拒绝随访");
        }
        FuForm form = requireForm(task.getFormId());
        // 关闭该任务尚未结束的旧会话
        recordMapper.update(null, Wrappers.<FuRecord>lambdaUpdate()
            .set(FuRecord::getState, FuConstants.REC_ABORTED)
            .eq(FuRecord::getTaskId, taskId)
            .eq(FuRecord::getState, FuConstants.REC_ACTIVE));

        Ctx ctx = newCtx(form, patient, task, StringUtils.defaultIfBlank(channel, FuConstants.CH_AI_CALL));
        if (ctx.live) {
            task.setStatus(FuConstants.TASK_CALLING);
            task.setAttempts(defaultInt(task.getAttempts()) + 1);
            task.setRecordId(ctx.record.getId());
            taskMapper.updateById(task);
        }
        return opening(ctx);
    }

    /**
     * 话术调试：不绑定真实任务，结果不计入统计、不生成工单。
     */
    @Transactional(rollbackFor = Exception.class)
    public TurnResult simulate(Long formId, String patientName, String deptName) {
        FuForm form = requireForm(formId);
        FuPatient p = new FuPatient();
        p.setPatientName(StringUtils.defaultIfBlank(patientName, "张三"));
        p.setDeptName(StringUtils.defaultIfBlank(deptName, "心内科"));
        p.setDischargeDate(java.time.LocalDate.now().minusDays(7));
        Ctx ctx = newCtx(form, p, null, FuConstants.CH_SIMULATION);
        return opening(ctx);
    }

    /**
     * 处理患者一句话，返回 AI 的下一句。
     */
    @Transactional(rollbackFor = Exception.class)
    public TurnResult reply(Long recordId, String text) {
        Ctx ctx = load(recordId);
        TurnResult r = ctx.result;
        if (!FuConstants.REC_ACTIVE.equals(ctx.record.getState())) {
            r.setReply("本次随访已结束，感谢您的配合。");
            r.setHangup(true);
            return fill(ctx);
        }
        String said = StringUtils.trimToEmpty(text);
        ctx.transcript.add(turn("PATIENT", said, ctx.record.getCursor()));
        Set<Intent> intents = guard.detect(said);
        r.getTrace().add("意图识别: " + intents);
        trackSentiment(ctx, intents, said);

        if (handleTerminal(ctx, intents, said)) {
            return persist(ctx);
        }
        if (intents.contains(Intent.COMPLAINT)) {
            raise(ctx, FuConstants.RISK_MEDIUM, "COMPLAINT", null, "患者表达不满/投诉意向", said, "请医患关系办或科室护士长 24 小时内回访");
        }

        if (FuConstants.ITEM_IDENTITY.equals(ctx.record.getCursor())) {
            identityStep(ctx, intents, said);
            return persist(ctx);
        }

        FormItem item = FormSupport.find(ctx.items, ctx.record.getCursor());
        if (item == null) {
            finish(ctx, "");
            return persist(ctx);
        }
        Answer captured = null;
        if (intents.contains(Intent.REFUSE_ITEM)) {
            captured = extractor.missing(item, FuConstants.MISSING_REFUSED, said);
        } else {
            Answer a = extractor.extract(item, said);
            if (a != null && a.getConfidence() != null && a.getConfidence() >= ACCEPT) {
                captured = a;
            } else if (intents.contains(Intent.UNKNOWN)) {
                captured = extractor.missing(item, FuConstants.MISSING_UNKNOWN, said);
            }
        }

        // 槽位填充：患者一句话回答了后面的问题时先记下来，避免机械重复提问
        StringBuilder prefix = new StringBuilder();
        List<FormItem> pending = ctx.items.stream()
            .filter(i -> i != item && !ctx.answers.containsKey(i.getCode()) && FormSupport.applicable(i, ctx.answers))
            .toList();
        Map<String, Answer> extra = extractor.fillOtherSlots(pending, item, said);
        for (Answer a : extra.values()) {
            FormItem other = FormSupport.find(ctx.items, a.getCode());
            if (other != null) {
                accept(ctx, other, a, prefix);
                r.getTrace().add("槽位填充: " + other.getCode() + "=" + a.getLabel() + " (" + a.getSource() + ")");
            }
        }

        if (intents.contains(Intent.CONSULT)) {
            raise(ctx, FuConstants.RISK_LOW, "CONSULT", item.getCode(), "患者咨询：" + said, said, "请主管医生或责任护士回电解答");
            if (captured == null) {
                say(ctx, prefix + "您的这个问题需要医生结合您的具体情况来判断，我已经记录下来，会请医生给您回复。我们先继续，" + ask(ctx, item));
                return persist(ctx);
            }
        }
        if (captured == null && !extra.isEmpty()) {
            // 当前题没答但顺带回答了别的题：记下后重问当前题，不计入追问次数
            say(ctx, (prefix.isEmpty() ? "好的，这个情况我记下了。" : prefix.toString()) + "那再确认一下，" + ask(ctx, item));
            return persist(ctx);
        }
        if (captured == null) {
            int retry = defaultInt(ctx.record.getRetryCount()) + 1;
            ctx.record.setRetryCount(retry);
            if (intents.contains(Intent.REPEAT) && retry <= MAX_CLARIFY + 1) {
                say(ctx, "我再说一遍，" + ask(ctx, item));
                return persist(ctx);
            }
            if (retry <= MAX_CLARIFY) {
                say(ctx, "不好意思，我没太听明白。" + clarify(item));
                return persist(ctx);
            }
            captured = extractor.missing(item, FuConstants.MISSING_NOT_ASKED, said);
            r.getTrace().add("连续 " + retry + " 次未识别，记为未获取，由人工补访");
        }
        ctx.record.setRetryCount(0);
        accept(ctx, item, captured, prefix);

        String next = FormSupport.next(ctx.items, item.getCode(), ctx.answers);
        if (next == null) {
            finish(ctx, prefix.toString());
        } else {
            ctx.record.setCursor(next);
            say(ctx, (prefix.isEmpty() ? ack(ctx) : prefix.toString()) + ask(ctx, FormSupport.find(ctx.items, next)));
        }
        return persist(ctx);
    }

    /**
     * 结构化提交（患者自填问卷 / 人工回访录入）。
     *
     * @param values 题目编码 -> 选项值 / 数值 / 文本 / 多选数组
     */
    @Transactional(rollbackFor = Exception.class)
    public TurnResult submit(Long taskId, Map<String, Object> values, String channel, String operatorName) {
        FuTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("随访任务不存在");
        }
        if (FuConstants.TASK_COMPLETED.equals(task.getStatus()) && FuConstants.CH_SMS_FORM.equals(channel)) {
            throw new ServiceException("问卷已提交，感谢您的配合");
        }
        FuPatient patient = patientMapper.selectById(task.getPatientId());
        FuForm form = requireForm(task.getFormId());
        Ctx ctx = newCtx(form, patient, task, channel);
        ctx.record.setOperatorName(operatorName);
        for (FormItem item : ctx.items) {
            if (!FormSupport.applicable(item, ctx.answers)) {
                continue;
            }
            Object v = values == null ? null : values.get(item.getCode());
            Answer a = extractor.fromValue(item, v, FuConstants.CH_MANUAL.equals(channel) ? "MANUAL" : "FORM");
            if (a == null) {
                if (Boolean.TRUE.equals(item.getRequired()) && FuConstants.CH_SMS_FORM.equals(channel)) {
                    throw new ServiceException("请回答：" + item.getTitle());
                }
                continue;
            }
            accept(ctx, item, a, new StringBuilder());
        }
        ctx.transcript.add(turn("SYSTEM", FuConstants.CH_MANUAL.equals(channel) ? "人工回访录入" : "患者自填问卷提交", null));
        task.setRecordId(ctx.record.getId());
        finish(ctx, "");
        return persist(ctx);
    }

    // ================================================================== 流程

    private TurnResult opening(Ctx ctx) {
        String opening = StringUtils.defaultIfBlank(ctx.form.getOpeningText(),
            "您好，这里是{hospital}{dept}随访中心，我是智能随访助手。为保证服务质量，本次通话将被录音。");
        ctx.record.setCursor(FuConstants.ITEM_IDENTITY);
        say(ctx, render(ctx, opening) + render(ctx, "请问您是{name}本人或者家属吗？"));
        return persist(ctx);
    }

    private void identityStep(Ctx ctx, Set<Intent> intents, String said) {
        FormItem id = new FormItem();
        id.setCode(FuConstants.ITEM_IDENTITY);
        id.setType("YESNO");
        FormOption y = new FormOption();
        y.setValue("1");
        y.setLabel("是");
        y.setKeywords(List.of("本人", "家属", "我是", "是我", "我就是", "我是他", "我是她", "儿子", "女儿", "老伴", "爱人", "对", "嗯", "在", "你说"));
        FormOption n = new FormOption();
        n.setValue("0");
        n.setLabel("否");
        id.setOptions(List.of(y, n));
        Answer a = extractor.ruleExtract(id, said);
        if (a != null && "0".equals(a.getValue())) {
            say(ctx, "抱歉打扰了，请问方便转告" + render(ctx, "{name}") + "或其家属吗？我们稍后会再联系，再见。");
            abort(ctx, "非本人接听");
            ctx.result.setHangup(true);
            return;
        }
        if (a == null && intents.contains(Intent.REPEAT) && defaultInt(ctx.record.getRetryCount()) < MAX_CLARIFY) {
            ctx.record.setRetryCount(defaultInt(ctx.record.getRetryCount()) + 1);
            say(ctx, render(ctx, "您好，这里是{hospital}随访中心，请问您是{name}本人或者家属吗？"));
            return;
        }
        ctx.record.setRetryCount(0);
        String first = FormSupport.next(ctx.items, null, ctx.answers);
        if (first == null) {
            finish(ctx, "");
            return;
        }
        ctx.record.setCursor(first);
        say(ctx, "好的，接下来耽误您两三分钟，了解一下您出院后的恢复情况。" + ask(ctx, FormSupport.find(ctx.items, first)));
    }

    /**
     * 终止类意图处理。
     *
     * @return true 表示会话已结束
     */
    private boolean handleTerminal(Ctx ctx, Set<Intent> intents, String said) {
        TurnResult r = ctx.result;
        if (intents.contains(Intent.CRISIS)) {
            raise(ctx, FuConstants.RISK_HIGH, "SAFETY", ctx.record.getCursor(), "患者表达自伤/轻生念头", said,
                "立即人工回电评估风险，必要时联系家属与精神心理科；心理援助热线 12356");
            say(ctx, "听到您这么说我很担心您。您并不孤单，我现在就请医护人员马上联系您。如果您有危险，请立即拨打 120，或拨打心理援助热线 12356。");
            escalate(ctx);
            return true;
        }
        if (intents.contains(Intent.EMERGENCY)) {
            raise(ctx, FuConstants.RISK_HIGH, "SYMPTOM", ctx.record.getCursor(), "患者描述急危重症状", said,
                "2 小时内电话评估，必要时指导急诊就诊");
            say(ctx, "您描述的情况可能比较紧急，请立即拨打 120 或尽快到最近医院急诊就诊。我已经同步通知您的主管医生，医护人员会尽快联系您。");
            escalate(ctx);
            return true;
        }
        if (intents.contains(Intent.DECEASED)) {
            raise(ctx, FuConstants.RISK_LOW, "OUTCOME", null, "家属告知患者已死亡", said, "核实死亡日期与原因，补录结局信息");
            say(ctx, "非常抱歉听到这个消息，请您和家人节哀保重。打扰您了，再见。");
            if (ctx.live) {
                ctx.patient.setStatus("3");
                patientMapper.updateById(ctx.patient);
                cancelOpenTasks(ctx.patient.getId(), ctx.task.getId(), "患者死亡");
            }
            abort(ctx, "患者死亡");
            r.setHangup(true);
            return true;
        }
        if (intents.contains(Intent.WRONG_PERSON)) {
            raise(ctx, FuConstants.RISK_LOW, "NO_CONTACT", null, "号码有误或非患者本人", said, "核对并更新患者联系方式");
            say(ctx, "抱歉打扰您了，再见。");
            abort(ctx, "号码有误");
            r.setHangup(true);
            return true;
        }
        if (intents.contains(Intent.OPT_OUT)) {
            say(ctx, "好的，尊重您的意愿，之后不再打扰您。祝您早日康复，再见。");
            if (ctx.live) {
                ctx.patient.setOptOut("1");
                patientMapper.updateById(ctx.patient);
                cancelOpenTasks(ctx.patient.getId(), ctx.task.getId(), "患者拒绝随访");
            }
            abort(ctx, "患者拒绝随访");
            r.setHangup(true);
            return true;
        }
        if (intents.contains(Intent.HUMAN)) {
            raise(ctx, FuConstants.RISK_LOW, "CONSULT", ctx.record.getCursor(), "患者要求人工服务", said, "随访护士回电");
            say(ctx, "好的，我帮您转接随访护士，如暂时无人接听，护士会尽快给您回电。");
            escalate(ctx);
            return true;
        }
        if (intents.contains(Intent.BUSY)) {
            say(ctx, "好的，不打扰您了，我们稍后再联系您，再见。");
            if (ctx.live) {
                ctx.task.setStatus(FuConstants.TASK_NO_ANSWER);
                ctx.task.setNextRetryTime(LocalDateTime.now().plusMinutes(properties.getScheduler().getRetryMinutes()));
                ctx.task.setRemark("患者忙碌，约定稍后联系");
                taskMapper.updateById(ctx.task);
            }
            ctx.record.setState(FuConstants.REC_ABORTED);
            ctx.record.setEndTime(LocalDateTime.now());
            r.setHangup(true);
            return true;
        }
        return false;
    }

    /**
     * 接受答案并处理异常。
     */
    private void accept(Ctx ctx, FormItem item, Answer a, StringBuilder prefix) {
        a.setVarCode(item.getVarCode());
        ctx.answers.put(item.getCode(), a);
        ctx.result.getCaptured().add(a);
        if (StringUtils.isNotBlank(a.getAbnormal())) {
            String content = item.getTitle() + "：" + a.getLabel();
            raise(ctx, a.getAbnormal(), "SYMPTOM", item.getCode(), content, a.getRaw(),
                StringUtils.defaultIfBlank(a.getTip(), "请责任护士回访评估"));
            if (prefix.isEmpty()) {
                prefix.append(FuConstants.RISK_HIGH.equals(a.getAbnormal())
                    ? "这个情况需要重视，我已经马上通知您的主管医生，医护人员会尽快联系您。"
                    : "这个情况我记下了，会请医生关注。");
            }
        }
    }

    private void finish(Ctx ctx, String prefix) {
        FuRecord rec = ctx.record;
        rec.setState(FuConstants.REC_FINISHED);
        rec.setEndTime(LocalDateTime.now());
        rec.setCursor(null);
        String risk = FuConstants.RISK_NONE;
        BigDecimal total = null;
        // 有题目显式“计入总分”时只累加这些题；否则累加 0-10 评分题
        boolean explicit = ctx.items.stream().anyMatch(i -> Boolean.TRUE.equals(i.getScored()));
        for (FormItem item : ctx.items) {
            Answer a = ctx.answers.get(item.getCode());
            if (a == null) {
                continue;
            }
            risk = FuConstants.maxRisk(risk, a.getAbnormal());
            boolean counts = explicit ? Boolean.TRUE.equals(item.getScored()) : "SCALE".equals(item.getType());
            if (a.getScore() != null && counts) {
                total = total == null ? a.getScore() : total.add(a.getScore());
            }
        }
        rec.setTotalScore(total);
        // 量表总分分级（如 PHQ-9 ≥10 中度及以上）
        org.dromara.followup.domain.dto.ScoreRule rule = matchScoreRule(ctx.form, total);
        if (rule != null && StringUtils.isNotBlank(rule.getLevel())) {
            risk = FuConstants.maxRisk(risk, rule.getLevel());
            raise(ctx, rule.getLevel(), "SYMPTOM", "__score", ctx.form.getFormName() + " 总分 "
                    + total.stripTrailingZeros().toPlainString() + "（" + rule.getLabel() + "）",
                null, StringUtils.defaultIfBlank(rule.getTip(), "请专科评估"));
        }
        rec.setRiskLevel(risk);
        rec.setSummary((rule == null ? "" : "总分 " + total.stripTrailingZeros().toPlainString() + "（" + rule.getLabel() + "）；")
            + summarize(ctx));
        String closing = StringUtils.defaultIfBlank(ctx.form.getClosingText(), "本次随访就到这里，感谢您的配合，祝您早日康复，再见！");
        if (FuConstants.riskRank(risk) >= 2 && !FuConstants.CH_SMS_FORM.equals(rec.getChannel())) {
            closing = "您反馈的情况我们已经转给医生，请保持电话畅通。" + closing;
        }
        if (!FuConstants.CH_SMS_FORM.equals(rec.getChannel()) && !FuConstants.CH_MANUAL.equals(rec.getChannel())) {
            say(ctx, prefix + render(ctx, closing));
        }
        ctx.result.setHangup(true);
        if (ctx.live) {
            ctx.task.setStatus(FuConstants.TASK_COMPLETED);
            ctx.task.setCompleteTime(LocalDateTime.now());
            ctx.task.setRiskLevel(risk);
            ctx.task.setRecordId(rec.getId());
            taskMapper.updateById(ctx.task);
            ctx.patient.setRiskLevel(risk);
            patientMapper.updateById(ctx.patient);
            postProcess(ctx);
        }
    }

    /**
     * 随访结束后处理：答案明细落表（一题一行）、按答案与计划节点推送宣教。
     */
    private void postProcess(Ctx ctx) {
        FuRecord rec = ctx.record;
        // 先持久化记录，保证 recordId 可用
        answerMapper.delete(Wrappers.<FuAnswer>lambdaQuery().eq(FuAnswer::getRecordId, rec.getId()));
        List<FuAnswer> rows = new ArrayList<>();
        List<Long> eduIds = new ArrayList<>();
        List<String> reasons = new ArrayList<>();
        for (FormItem item : ctx.items) {
            Answer a = ctx.answers.get(item.getCode());
            if (a == null) {
                continue;
            }
            FuAnswer row = new FuAnswer();
            row.setRecordId(rec.getId());
            row.setTaskId(ctx.task.getId());
            row.setPatientId(ctx.patient.getId());
            row.setFormId(rec.getFormId());
            row.setFormVersion(rec.getFormVersion());
            row.setTimepoint(ctx.task.getTimepoint());
            row.setItemCode(item.getCode());
            row.setVarCode(StringUtils.defaultIfBlank(item.getVarCode(), item.getCode()));
            row.setAnswerValue(StringUtils.substring(a.getValue(), 0, 500));
            row.setAnswerLabel(StringUtils.substring(a.getLabel(), 0, 500));
            row.setAnswerNumber(a.getNumber());
            row.setScore(a.getScore());
            row.setAbnormal(a.getAbnormal());
            row.setSource(a.getSource());
            row.setConfidence(a.getConfidence() == null ? null : BigDecimal.valueOf(a.getConfidence()));
            row.setRaw(StringUtils.substring(a.getRaw(), 0, 500));
            rows.add(row);
            if (item.getOptions() != null) {
                List<String> chosen = a.getValues() != null ? a.getValues() : List.of(StringUtils.defaultString(a.getValue()));
                for (FormOption o : item.getOptions()) {
                    if (chosen.contains(o.getValue()) && o.getEducationIds() != null && !o.getEducationIds().isEmpty()) {
                        eduIds.addAll(o.getEducationIds());
                        reasons.add(item.getTitle() + "=" + o.getLabel());
                    }
                }
            }
        }
        if (!rows.isEmpty()) {
            answerMapper.insertBatch(rows);
        }
        try {
            if (!eduIds.isEmpty()) {
                educationService.push(ctx.patient, ctx.task.getId(), eduIds, "OPTION", String.join("；", reasons));
            }
            if (ctx.task.getPlanId() != null) {
                FuPlan plan = planMapper.selectById(ctx.task.getPlanId());
                PlanNode node = plan == null ? null : FormSupport.nodes(plan.getNodes()).stream()
                    .filter(n -> Objects.equals(n.getTimepoint(), ctx.task.getTimepoint())).findFirst().orElse(null);
                if (node != null && node.getEducationIds() != null && !node.getEducationIds().isEmpty()) {
                    educationService.push(ctx.patient, ctx.task.getId(), node.getEducationIds(), "PLAN", node.getName());
                }
            }
        } catch (Exception e) {
            log.warn("宣教推送失败 task={}: {}", ctx.task.getId(), e.getMessage());
        }
        // 风险预测模型：先落库本次记录，保证模型能取到本次总分与答案
        if (FuConstants.REC_FINISHED.equals(rec.getState())) {
            rec.setAnswers(JsonUtils.toJsonString(ctx.answers));
            recordMapper.updateById(rec);
            for (org.dromara.followup.domain.FuRiskAssessment a : riskEngine.onRecordFinished(ctx.patient, rec)) {
                ctx.result.getTrace().add("风险模型 " + a.getModelName() + "：" + a.getProbability() + " → " + a.getRiskLevel()
                    + (StringUtils.isBlank(a.getActionTaken()) ? "" : "，" + a.getActionTaken()));
                if ("HIGH".equals(a.getRiskLevel()) && a.getActionTaken() != null && !a.getActionTaken().startsWith("变量不全")) {
                    alertRecorder.raise(ctx.task, rec.getId(), FuConstants.RISK_HIGH, "RISK", null,
                        "风险模型评估为高风险：" + a.getModelName() + "（" + a.getProbability() + "）", null,
                        "按转诊规范启动上转（绿色通道）");
                }
            }
        }
    }

    /**
     * 匹配量表总分分级规则。
     */
    public static org.dromara.followup.domain.dto.ScoreRule matchScoreRule(FuForm form, BigDecimal total) {
        if (total == null || form == null || StringUtils.isBlank(form.getScoreRules())) {
            return null;
        }
        List<org.dromara.followup.domain.dto.ScoreRule> rules = JsonUtils.parseArray(form.getScoreRules(),
            org.dromara.followup.domain.dto.ScoreRule.class);
        if (rules == null) {
            return null;
        }
        for (org.dromara.followup.domain.dto.ScoreRule r : rules) {
            boolean geMin = r.getMin() == null || total.compareTo(r.getMin()) >= 0;
            boolean leMax = r.getMax() == null || total.compareTo(r.getMax()) <= 0;
            if (geMin && leMax) {
                return r;
            }
        }
        return null;
    }

    private void escalate(Ctx ctx) {
        ctx.record.setState(FuConstants.REC_ESCALATED);
        ctx.record.setEndTime(LocalDateTime.now());
        ctx.record.setRiskLevel(FuConstants.maxRisk(ctx.record.getRiskLevel(), FuConstants.RISK_MEDIUM));
        ctx.record.setSummary(summarize(ctx));
        ctx.result.setTransferToHuman(true);
        ctx.result.setHangup(true);
        if (ctx.live) {
            ctx.task.setStatus(FuConstants.TASK_ESCALATED);
            ctx.task.setRiskLevel(ctx.record.getRiskLevel());
            taskMapper.updateById(ctx.task);
            ctx.patient.setRiskLevel(FuConstants.maxRisk(ctx.patient.getRiskLevel(), ctx.record.getRiskLevel()));
            patientMapper.updateById(ctx.patient);
            postProcess(ctx);
        }
    }

    private void abort(Ctx ctx, String reason) {
        ctx.record.setState(FuConstants.REC_ABORTED);
        ctx.record.setEndTime(LocalDateTime.now());
        ctx.record.setSummary(reason);
        if (ctx.live && FuConstants.TASK_OPEN.contains(ctx.task.getStatus())) {
            ctx.task.setStatus("患者拒绝随访".equals(reason) || "患者死亡".equals(reason)
                ? FuConstants.TASK_CANCELLED : FuConstants.TASK_NO_ANSWER);
            ctx.task.setRemark(reason);
            taskMapper.updateById(ctx.task);
        }
    }

    private void cancelOpenTasks(Long patientId, Long exceptTaskId, String reason) {
        taskMapper.update(null, Wrappers.<FuTask>lambdaUpdate()
            .set(FuTask::getStatus, FuConstants.TASK_CANCELLED)
            .set(FuTask::getRemark, reason)
            .eq(FuTask::getPatientId, patientId)
            .ne(exceptTaskId != null, FuTask::getId, exceptTaskId)
            .in(FuTask::getStatus, FuConstants.TASK_OPEN));
    }

    private void trackSentiment(Ctx ctx, Set<Intent> intents, String said) {
        String s = ctx.record.getSentiment();
        if (intents.contains(Intent.COMPLAINT)) {
            ctx.record.setSentiment("ANGRY");
        } else if (intents.contains(Intent.CRISIS)) {
            ctx.record.setSentiment("DISTRESSED");
        } else if (intents.contains(Intent.NEGATIVE)) {
            if ("NEGATIVE".equals(s)) {
                raise(ctx, FuConstants.RISK_LOW, "EMOTION", null, "通话中多次表达负面情绪", said, "关注心理状态，必要时心理评估");
            }
            if (!"ANGRY".equals(s) && !"DISTRESSED".equals(s)) {
                ctx.record.setSentiment("NEGATIVE");
            }
        } else if (s == null) {
            ctx.record.setSentiment("NEUTRAL");
        }
    }

    // ================================================================== 话术

    private String ask(Ctx ctx, FormItem item) {
        String q = StringUtils.defaultIfBlank(item.getAsk(), item.getTitle());
        if (StringUtils.isBlank(item.getAsk()) && "SINGLE".equals(item.getType())
            && item.getOptions() != null && !item.getOptions().isEmpty() && item.getOptions().size() <= 5) {
            q += "（" + String.join("、", item.getOptions().stream().map(FormOption::getLabel).toList()) + "）";
        }
        if ("SCALE".equals(item.getType()) && StringUtils.isBlank(item.getAsk())) {
            q += "请用 0 到 10 分来说，0 分是完全没有，10 分是最严重。";
        }
        return render(ctx, q);
    }

    private String clarify(FormItem item) {
        String q = StringUtils.defaultIfBlank(item.getAsk(), item.getTitle());
        return switch (StringUtils.defaultString(item.getType())) {
            case "YESNO" -> q + "您直接回答“有”或者“没有”就可以。";
            case "SINGLE", "MULTI" -> q + "您可以说：" + String.join("、", item.getOptions().stream().map(FormOption::getLabel).toList()) + "。";
            case "NUMBER" -> q + "您说个大概的数字就行" + (StringUtils.isBlank(item.getUnit()) ? "。" : "，单位是" + item.getUnit() + "。");
            case "SCALE" -> q + "从 0 到 10 分，您给几分？";
            default -> q;
        };
    }

    private String ack(Ctx ctx) {
        return ACKS[ctx.transcript.size() % ACKS.length];
    }

    private String render(Ctx ctx, String tpl) {
        if (tpl == null) {
            return "";
        }
        FuPatient p = ctx.patient;
        String name = p == null ? "" : StringUtils.defaultString(p.getPatientName());
        return tpl.replace("{name}", name)
            .replace("{dept}", p == null ? "" : StringUtils.defaultString(p.getDeptName()))
            .replace("{hospital}", properties.getHospitalName())
            .replace("{dischargeDate}", p == null || p.getDischargeDate() == null ? "" : p.getDischargeDate().toString())
            .replace("{diag}", p == null ? "" : StringUtils.defaultString(p.getDiagName()));
    }

    private String summarize(Ctx ctx) {
        List<String> abnormal = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        for (FormItem item : ctx.items) {
            Answer a = ctx.answers.get(item.getCode());
            if (a == null) {
                continue;
            }
            lines.add(item.getTitle() + "：" + a.getLabel());
            if (StringUtils.isNotBlank(a.getAbnormal())) {
                abnormal.add(item.getTitle() + "（" + a.getLabel() + "）");
            }
        }
        String template = "完成 " + ctx.answers.size() + "/" + ctx.items.size() + " 项；"
            + (abnormal.isEmpty() ? "未发现异常。" : "异常 " + abnormal.size() + " 项：" + String.join("；", abnormal) + "。");
        if (!llmClient.available() || lines.isEmpty() || !ctx.live) {
            return template;
        }
        String patientWords = String.join(" / ", ctx.transcript.stream()
            .filter(t -> "PATIENT".equals(t.getRole())).map(Turn::getText).toList());
        return llmClient.chat("你是随访护士助手。根据结构化随访结果与患者原话，写一段不超过 100 字的随访小结，"
                + "包含：总体恢复情况、异常点、患者主诉与诉求。只陈述事实，不提供任何诊疗建议。",
                "结构化结果：" + String.join("；", lines) + "\n患者原话：" + patientWords, false)
            .map(s -> template + " " + s.trim())
            .orElse(template);
    }

    // ================================================================== 持久化

    private Ctx newCtx(FuForm form, FuPatient patient, FuTask task, String channel) {
        Ctx ctx = new Ctx();
        ctx.form = form;
        ctx.patient = patient;
        ctx.task = task;
        ctx.items = FormSupport.items(form.getItems());
        ctx.answers = new LinkedHashMap<>();
        ctx.transcript = new ArrayList<>();
        ctx.live = task != null && !FuConstants.CH_SIMULATION.equals(channel);
        FuRecord rec = new FuRecord();
        rec.setTaskId(task == null ? null : task.getId());
        rec.setPatientId(patient == null ? null : patient.getId());
        rec.setFormId(form.getId());
        rec.setFormVersion(form.getVersion());
        rec.setChannel(channel);
        rec.setState(FuConstants.REC_ACTIVE);
        rec.setRetryCount(0);
        rec.setRiskLevel(FuConstants.RISK_NONE);
        rec.setStartTime(LocalDateTime.now());
        rec.setTranscript("[]");
        rec.setAnswers("{}");
        recordMapper.insert(rec);
        ctx.record = rec;
        return ctx;
    }

    private Ctx load(Long recordId) {
        FuRecord rec = recordMapper.selectById(recordId);
        if (rec == null) {
            throw new ServiceException("会话不存在");
        }
        Ctx ctx = new Ctx();
        ctx.record = rec;
        ctx.form = requireForm(rec.getFormId());
        ctx.items = FormSupport.items(ctx.form.getItems());
        ctx.answers = FormSupport.answers(rec.getAnswers());
        ctx.transcript = FormSupport.transcript(rec.getTranscript());
        if (rec.getTaskId() != null) {
            ctx.task = taskMapper.selectById(rec.getTaskId());
        }
        if (rec.getPatientId() != null) {
            ctx.patient = patientMapper.selectById(rec.getPatientId());
        }
        if (ctx.patient == null) {
            ctx.patient = new FuPatient();
            ctx.patient.setPatientName("张三");
            ctx.patient.setDeptName("心内科");
        }
        ctx.live = ctx.task != null && !FuConstants.CH_SIMULATION.equals(rec.getChannel());
        return ctx;
    }

    private TurnResult persist(Ctx ctx) {
        FuRecord rec = ctx.record;
        rec.setAnswers(JsonUtils.toJsonString(ctx.answers));
        rec.setTranscript(JsonUtils.toJsonString(ctx.transcript));
        if (rec.getEndTime() == null && !FuConstants.REC_ACTIVE.equals(rec.getState())) {
            rec.setEndTime(LocalDateTime.now());
        }
        // 风险等级随答案实时更新
        String risk = rec.getRiskLevel();
        for (Answer a : ctx.answers.values()) {
            risk = FuConstants.maxRisk(risk, a.getAbnormal());
        }
        rec.setRiskLevel(risk);
        recordMapper.updateById(rec);
        return fill(ctx);
    }

    private TurnResult fill(Ctx ctx) {
        TurnResult r = ctx.result;
        r.setRecordId(ctx.record.getId());
        r.setState(ctx.record.getState());
        r.setCursor(ctx.record.getCursor());
        r.setAnswers(ctx.answers);
        if (!FuConstants.REC_ACTIVE.equals(ctx.record.getState())) {
            r.setHangup(true);
        }
        return r;
    }

    private void say(Ctx ctx, String text) {
        ctx.transcript.add(turn("AI", text, ctx.record.getCursor()));
        ctx.result.setReply(text);
    }

    private void raise(Ctx ctx, String level, String type, String itemCode, String content, String evidence, String suggestion) {
        ctx.result.getAlerts().add("[" + level + "] " + content);
        ctx.record.setRiskLevel(FuConstants.maxRisk(ctx.record.getRiskLevel(),
            "CONSULT".equals(type) || "OUTCOME".equals(type) || "NO_CONTACT".equals(type) ? FuConstants.RISK_NONE : level));
        if (ctx.live) {
            String code = FuConstants.ITEM_IDENTITY.equals(itemCode) ? null : itemCode;
            alertRecorder.raise(ctx.task, ctx.record.getId(), level, type, code, content, evidence, suggestion);
        }
    }

    private Turn turn(String role, String text, String itemCode) {
        return new Turn(role, text, LocalDateTime.now().format(TS), itemCode);
    }

    private FuForm requireForm(Long formId) {
        FuForm form = formId == null ? null : formMapper.selectById(formId);
        if (form == null) {
            throw new ServiceException("随访表单不存在");
        }
        return form;
    }

    private static int defaultInt(Integer v) {
        return Objects.requireNonNullElse(v, 0);
    }
}
