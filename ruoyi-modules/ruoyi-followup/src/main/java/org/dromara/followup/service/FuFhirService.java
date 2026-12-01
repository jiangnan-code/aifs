package org.dromara.followup.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.domain.FuForm;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuRecord;
import org.dromara.followup.domain.FuTask;
import org.dromara.followup.domain.dto.Answer;
import org.dromara.followup.domain.dto.FormItem;
import org.dromara.followup.domain.dto.FormOption;
import org.dromara.followup.engine.FormSupport;
import org.dromara.followup.engine.FuConstants;
import org.dromara.followup.mapper.FuFormMapper;
import org.dromara.followup.mapper.FuPatientMapper;
import org.dromara.followup.mapper.FuRecordMapper;
import org.dromara.followup.mapper.FuTaskMapper;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HL7 FHIR R4 输出：表单 → Questionnaire，随访记录 → QuestionnaireResponse。
 * <p>
 * 供院内专病库 / CDR / 科研平台按标准拉取随访数据；患者标识使用假名 ID，可按需替换为院内主索引。
 */
@Service
@RequiredArgsConstructor
public class FuFhirService {

    private static final String SYS = "urn:followup";
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final FuFormMapper formMapper;
    private final FuRecordMapper recordMapper;
    private final FuTaskMapper taskMapper;
    private final FuPatientMapper patientMapper;
    private final FuResearchService researchService;
    private final FollowupProperties properties;

    public Map<String, Object> questionnaire(Long formId) {
        FuForm f = formMapper.selectById(formId);
        if (f == null) {
            throw new ServiceException("表单不存在");
        }
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("resourceType", "Questionnaire");
        q.put("id", "fu-form-" + f.getId());
        q.put("url", SYS + ":questionnaire:" + f.getId());
        q.put("version", String.valueOf(f.getVersion()));
        q.put("title", f.getFormName());
        q.put("status", "0".equals(f.getStatus()) ? "active" : "retired");
        List<Map<String, Object>> items = new ArrayList<>();
        for (FormItem it : FormSupport.items(f.getItems())) {
            Map<String, Object> i = new LinkedHashMap<>();
            i.put("linkId", it.getCode());
            i.put("text", it.getTitle());
            i.put("type", switch (StringUtils.defaultString(it.getType())) {
                case "SINGLE", "MULTI", "YESNO" -> "choice";
                case "NUMBER" -> "decimal";
                case "SCALE" -> "integer";
                default -> "string";
            });
            i.put("required", !Boolean.FALSE.equals(it.getRequired()));
            if ("MULTI".equals(it.getType())) {
                i.put("repeats", true);
            }
            if (StringUtils.isNotBlank(it.getTermCode())) {
                i.put("code", List.of(Map.of("system", termSystem(it.getTermCode()), "code", termCode(it.getTermCode()))));
            }
            if (it.getOptions() != null && !it.getOptions().isEmpty()) {
                List<Map<String, Object>> opts = new ArrayList<>();
                for (FormOption o : it.getOptions()) {
                    opts.add(Map.of("valueCoding", coding(f.getId(), it.getCode(), o.getValue(), o.getLabel())));
                }
                i.put("answerOption", opts);
            }
            if (StringUtils.isNotBlank(it.getDependsOn()) && it.getDependsValues() != null) {
                List<Map<String, Object>> enable = new ArrayList<>();
                for (String v : it.getDependsValues()) {
                    enable.add(Map.of("question", it.getDependsOn(), "operator", "=",
                        "answerCoding", Map.of("system", SYS + ":form:" + f.getId() + ":" + it.getDependsOn(), "code", v)));
                }
                i.put("enableWhen", enable);
                i.put("enableBehavior", "any");
            }
            items.add(i);
        }
        q.put("item", items);
        return q;
    }

    public Map<String, Object> questionnaireResponse(Long recordId) {
        FuRecord r = recordMapper.selectById(recordId);
        if (r == null) {
            throw new ServiceException("随访记录不存在");
        }
        return toResponse(r, formMapper.selectById(r.getFormId()));
    }

    /**
     * 计划内全部已完成随访（collection Bundle，默认仅科研知情同意者）。
     */
    public Map<String, Object> bundle(Long planId, boolean includeAll) {
        List<FuTask> tasks = taskMapper.selectList(Wrappers.<FuTask>lambdaQuery().eq(FuTask::getPlanId, planId)
            .in(FuTask::getStatus, FuConstants.TASK_COMPLETED, FuConstants.TASK_ESCALATED).isNotNull(FuTask::getRecordId));
        Map<Long, FuForm> forms = new LinkedHashMap<>();
        List<Map<String, Object>> entries = new ArrayList<>();
        boolean consentOnly = !includeAll && properties.getResearch().isConsentOnly();
        for (FuTask t : tasks) {
            if (consentOnly) {
                FuPatient p = patientMapper.selectById(t.getPatientId());
                if (p == null || !"1".equals(p.getResearchConsent())) {
                    continue;
                }
            }
            FuRecord r = recordMapper.selectById(t.getRecordId());
            if (r == null) {
                continue;
            }
            FuForm f = forms.computeIfAbsent(r.getFormId(), formMapper::selectById);
            Map<String, Object> res = toResponse(r, f);
            entries.add(Map.of("fullUrl", SYS + ":QuestionnaireResponse:" + r.getId(), "resource", res));
        }
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("resourceType", "Bundle");
        b.put("type", "collection");
        b.put("total", entries.size());
        b.put("entry", entries);
        return b;
    }

    private Map<String, Object> toResponse(FuRecord r, FuForm f) {
        Map<String, Object> qr = new LinkedHashMap<>();
        qr.put("resourceType", "QuestionnaireResponse");
        qr.put("id", "fu-record-" + r.getId());
        qr.put("questionnaire", SYS + ":questionnaire:" + r.getFormId() + "|" + r.getFormVersion());
        qr.put("status", FuConstants.REC_FINISHED.equals(r.getState()) ? "completed"
            : FuConstants.REC_ACTIVE.equals(r.getState()) ? "in-progress" : "stopped");
        if (r.getPatientId() != null) {
            qr.put("subject", Map.of("identifier", Map.of("system", SYS + ":pseudonym", "value", researchService.pseudonym(r.getPatientId()))));
        }
        if (r.getEndTime() != null) {
            qr.put("authored", r.getEndTime().atZone(ZoneId.systemDefault()).format(ISO));
        }
        qr.put("source", Map.of("display", switch (StringUtils.defaultString(r.getChannel())) {
            case FuConstants.CH_AI_CALL -> "AI 电话随访";
            case FuConstants.CH_SMS_FORM -> "患者自填";
            case FuConstants.CH_MANUAL -> "人工随访";
            default -> r.getChannel();
        }));
        Map<String, Answer> answers = FormSupport.answers(r.getAnswers());
        List<FormItem> items = f == null ? List.of() : FormSupport.items(f.getItems());
        List<Map<String, Object>> out = new ArrayList<>();
        for (FormItem it : items) {
            Answer a = answers.get(it.getCode());
            if (a == null) {
                continue;
            }
            Map<String, Object> i = new LinkedHashMap<>();
            i.put("linkId", it.getCode());
            i.put("text", it.getTitle());
            List<Map<String, Object>> vals = new ArrayList<>();
            if (java.util.Arrays.asList(FuConstants.MISSING_UNKNOWN, FuConstants.MISSING_REFUSED, FuConstants.MISSING_NOT_ASKED).contains(a.getValue())) {
                // FHIR 缺失原因：data-absent-reason
                vals.add(Map.of("valueCoding", Map.of("system", "http://terminology.hl7.org/CodeSystem/data-absent-reason",
                    "code", switch (a.getValue()) {
                        case FuConstants.MISSING_UNKNOWN -> "asked-unknown";
                        case FuConstants.MISSING_REFUSED -> "asked-declined";
                        default -> "not-asked";
                    })));
            } else if (a.getValues() != null) {
                for (String v : a.getValues()) {
                    String label = it.getOptions().stream().filter(o -> v.equals(o.getValue())).map(FormOption::getLabel).findFirst().orElse(v);
                    vals.add(Map.of("valueCoding", coding(r.getFormId(), it.getCode(), v, label)));
                }
            } else if (a.getNumber() != null) {
                vals.add("SCALE".equals(it.getType()) ? Map.of("valueInteger", a.getNumber().intValue())
                    : Map.of("valueDecimal", a.getNumber()));
            } else if ("TEXT".equals(it.getType())) {
                vals.add(Map.of("valueString", StringUtils.defaultString(a.getValue())));
            } else {
                vals.add(Map.of("valueCoding", coding(r.getFormId(), it.getCode(), a.getValue(), a.getLabel())));
            }
            i.put("answer", vals);
            out.add(i);
        }
        qr.put("item", out);
        return qr;
    }

    private Map<String, Object> coding(Long formId, String code, String value, String label) {
        return Map.of("system", SYS + ":form:" + formId + ":" + code, "code", StringUtils.defaultString(value),
            "display", StringUtils.defaultString(label));
    }

    private String termSystem(String term) {
        String t = term.toLowerCase();
        if (t.startsWith("loinc:")) {
            return "http://loinc.org";
        }
        if (t.startsWith("snomed:")) {
            return "http://snomed.info/sct";
        }
        return SYS + ":cde";
    }

    private String termCode(String term) {
        int i = term.indexOf(':');
        return i > 0 ? term.substring(i + 1) : term;
    }
}
