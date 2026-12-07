package org.dromara.followup.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.FesodSheet;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.engine.FormValidator;
import org.dromara.followup.engine.RecordValueWriter;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.IFuDataGovernService;
import org.dromara.followup.service.IFuPatientService;
import org.dromara.followup.support.FollowupContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.*;

/**
 * 数据治理服务
 *
 * @author followup
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FuDataGovernServiceImpl implements IFuDataGovernService {

    /** 导出宽表变量列表头：变量名称(变量编码) */
    private static final Pattern EXPORT_HEAD = Pattern.compile("^(.*)\\(([^()]+)\\)$");

    private static final int MAX_ROWS = 10000;

    private final FuFormMapper formMapper;
    private final FuFormVariableMapper variableMapper;
    private final FuFormRecordMapper recordMapper;
    private final FuFormRecordValueMapper valueMapper;
    private final FuPatientMapper patientMapper;
    private final IFuPatientService patientService;
    private final RecordValueWriter recordValueWriter;
    private final FormValidator formValidator;
    private final FollowupContext context;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importRecords(Long formId, Long projectId, InputStream in) {
        FuForm form = formMapper.selectById(formId);
        if (form == null || !FollowupConstants.FORM_PUBLISHED.equals(form.getStatus())) {
            throw new ServiceException("请选择已发布的表单");
        }
        List<FuFormVariable> variables = variableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
            .eq(FuFormVariable::getFormId, formId).build());
        Map<String, FuFormVariable> byKey = new HashMap<>();
        for (FuFormVariable v : variables) {
            byKey.put(v.getVarCode(), v);
            byKey.putIfAbsent(v.getVarName(), v);
        }
        List<Map<Integer, String>> rows = FesodSheet.read(in).headRowNumber(0).sheet().doReadSync();
        if (rows.size() < 2) {
            throw new ServiceException("Excel 没有数据");
        }
        if (rows.size() > MAX_ROWS + 1) {
            throw new ServiceException("单次最多导入 " + MAX_ROWS + " 行");
        }
        Map<Integer, String> header = rows.get(0);
        Map<Integer, FuFormVariable> varCols = new HashMap<>();
        Map<String, Integer> baseCols = new HashMap<>();
        header.forEach((i, h) -> {
            String name = StringUtils.trim(h);
            if ("提交时间".equals(name)) {
                // 兼容科研导出宽表回导
                name = "填写日期";
            }
            if (List.of("姓名", "手机号", "身份证号", "性别", "出生日期", "填写日期").contains(name)) {
                baseCols.put(name, i);
            } else if (name != null) {
                // 支持“变量编码”“变量名称”以及导出宽表的“变量名称(变量编码)”三种表头
                Matcher m = EXPORT_HEAD.matcher(name);
                FuFormVariable v = m.matches() && byKey.containsKey(m.group(2)) ? byKey.get(m.group(2)) : byKey.get(name);
                if (v != null) {
                    varCols.put(i, v);
                }
            }
        });
        if (!baseCols.containsKey("姓名") || !baseCols.containsKey("手机号")) {
            throw new ServiceException("表头必须包含【姓名】【手机号】列");
        }
        if (varCols.isEmpty()) {
            throw new ServiceException("表头没有匹配到任何表单变量（变量编码或变量名称）");
        }
        int success = 0;
        int newPatient = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        for (int r = 1; r < rows.size(); r++) {
            Map<Integer, String> row = rows.get(r);
            int line = r + 1;
            String name = cell(row, baseCols.get("姓名"));
            String phone = cell(row, baseCols.get("手机号"));
            if (StringUtils.isAnyBlank(name, phone)) {
                errors.add("第" + line + "行：姓名、手机号不能为空");
                continue;
            }
            Map<String, Object> data = new LinkedHashMap<>();
            varCols.forEach((i, v) -> {
                String val = cell(row, i);
                if (StringUtils.isNotBlank(val)) {
                    data.put(v.getVarCode(), "checkbox".equals(v.getVarType()) ? List.of(val.split("[|｜,，]")) : val);
                }
            });
            try {
                formValidator.validate(variables, data, false);
            } catch (ServiceException e) {
                errors.add("第" + line + "行：" + e.getMessage());
                continue;
            }
            String idCard = cell(row, baseCols.get("身份证号"));
            FuPatient patient = patientService.findExisting(idCard, name, phone);
            if (patient == null) {
                patient = new FuPatient();
                patient.setName(name);
                patient.setPhone(phone);
                patient.setIdCard(StringUtils.isBlank(idCard) ? null : idCard);
                String gender = cell(row, baseCols.get("性别"));
                patient.setGender("男".equals(gender) ? "0" : "女".equals(gender) ? "1" : "2");
                LocalDateTime birth = RecordValueWriter.parseDate(StringUtils.defaultString(cell(row, baseCols.get("出生日期"))));
                patient.setBirthDate(birth == null ? null : birth.toLocalDate());
                patient.setSource(FollowupConstants.SOURCE_IMPORT);
                patientMapper.insert(patient);
                newPatient++;
            }
            LocalDateTime fillTime = RecordValueWriter.parseDate(StringUtils.defaultString(cell(row, baseCols.get("填写日期"))));
            String json = JsonUtils.toJsonString(data);
            // 重复导入去重：同一患者、同一表单，填写时间相同（无填写时间时数据完全相同）视为重复
            if (recordMapper.exists(QueryBuilder.lambda(FuFormRecord.class)
                .eq(FuFormRecord::getFormId, formId)
                .eq(FuFormRecord::getPatientId, patient.getId())
                .eq(fillTime != null, FuFormRecord::getSubmitTime, fillTime)
                .eq(fillTime == null, FuFormRecord::getData, json)
                .build())) {
                skipped++;
                continue;
            }
            FuFormRecord record = new FuFormRecord();
            record.setFormId(formId);
            record.setFormVersion(form.getVersion());
            record.setPatientId(patient.getId());
            record.setProjectId(projectId != null ? projectId : form.getProjectId());
            record.setFillBy(FollowupConstants.FILL_DOCTOR);
            record.setFillerId(LoginHelper.getUserId());
            record.setStatus(FollowupConstants.RECORD_SUBMITTED);
            record.setValid(FollowupConstants.YES);
            record.setSource(FollowupConstants.YES);
            record.setSubmitTime(fillTime == null ? LocalDateTime.now() : fillTime);
            record.setData(json);
            recordMapper.insert(record);
            recordValueWriter.write(record, variables, data);
            success++;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("newPatient", newPatient);
        result.put("skipped", skipped);
        result.put("errors", errors);
        return result;
    }

    private static String cell(Map<Integer, String> row, Integer col) {
        return col == null ? null : StringUtils.trim(row.get(col));
    }

    @Override
    public Map<String, Object> exportWide(Long formId, Long projectId) {
        FuForm form = formMapper.selectById(formId);
        if (form == null) {
            throw new ServiceException("表单不存在");
        }
        List<FuFormVariable> variables = variableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
            .eq(FuFormVariable::getFormId, formId)
            .orderByAsc(FuFormVariable::getOrderNum, FuFormVariable::getId).build());
        String scope = context.patientScopeSql();
        List<FuFormRecord> records = recordMapper.selectList(QueryBuilder.lambda(FuFormRecord.class)
            .eq(FuFormRecord::getFormId, formId)
            .eqIfPresent(FuFormRecord::getProjectId, projectId)
            .eq(FuFormRecord::getStatus, FollowupConstants.RECORD_SUBMITTED)
            .inSql(scope != null, FuFormRecord::getPatientId, scope)
            .orderByAsc(FuFormRecord::getPatientId, FuFormRecord::getSubmitTime)
            .build());
        Map<Long, FuPatient> patients = records.isEmpty() ? Map.of()
            : StreamUtils.toIdentityMap(patientMapper.selectByIds(StreamUtils.toSet(records, FuFormRecord::getPatientId)), FuPatient::getId);
        List<String> head = new ArrayList<>(List.of("记录ID", "患者ID", "姓名", "手机号", "表单版本", "填写人", "提交时间"));
        variables.forEach(v -> head.add(v.getVarName() + "(" + v.getVarCode() + ")"));
        List<List<Object>> data = new ArrayList<>();
        for (FuFormRecord rec : records) {
            Map<String, Object> values = StringUtils.isBlank(rec.getData()) ? Map.of() : JsonUtils.parseMap(rec.getData());
            List<Object> line = new ArrayList<>();
            line.add(String.valueOf(rec.getId()));
            line.add(String.valueOf(rec.getPatientId()));
            FuPatient p = patients.get(rec.getPatientId());
            line.add(p == null ? "" : p.getName());
            line.add(p == null ? "" : p.getPhone());
            line.add(rec.getFormVersion());
            line.add(FollowupConstants.FILL_PATIENT.equals(rec.getFillBy()) ? "患者" : "医生");
            line.add(rec.getSubmitTime() == null ? "" : LocalDateTimeUtil.formatNormal(rec.getSubmitTime()));
            for (FuFormVariable v : variables) {
                Object val = values.get(v.getVarCode());
                line.add(val instanceof Collection<?> c ? String.join("|", StreamUtils.toList(new ArrayList<>(c), String::valueOf)) : val);
            }
            data.add(line);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("formName", form.getFormName());
        result.put("head", head);
        result.put("rows", data);
        return result;
    }

    @Override
    public Map<String, Object> patientSummary(Long patientId) {
        context.checkPatientAccess(patientId);
        FuPatient patient = patientMapper.selectById(patientId);
        if (patient == null) {
            throw new ServiceException("患者不存在");
        }
        List<FuFormRecordValue> values = valueMapper.selectList(QueryBuilder.lambda(FuFormRecordValue.class)
            .eq(FuFormRecordValue::getPatientId, patientId)
            .isNotNull(FuFormRecordValue::getValueNum)
            .orderByAsc(FuFormRecordValue::getRecordId)
            .build());
        Map<String, List<FuFormRecordValue>> byVar = StreamUtils.groupByKey(values, FuFormRecordValue::getVarCode);
        Map<String, String> names = new HashMap<>();
        if (!byVar.isEmpty()) {
            variableMapper.selectList(QueryBuilder.lambda(FuFormVariable.class)
                .in(FuFormVariable::getVarCode, byVar.keySet()).build()).forEach(v -> names.putIfAbsent(v.getVarCode(), v.getVarName()));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        List<String> sentences = new ArrayList<>();
        byVar.forEach((code, list) -> {
            BigDecimal first = list.get(0).getValueNum();
            BigDecimal last = list.get(list.size() - 1).getValueNum();
            BigDecimal diff = last.subtract(first);
            String trend = diff.signum() > 0 ? "上升" : diff.signum() < 0 ? "下降" : "持平";
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("varCode", code);
            m.put("varName", names.getOrDefault(code, code));
            m.put("count", list.size());
            m.put("first", first);
            m.put("latest", last);
            m.put("change", diff);
            m.put("changeRate", first.signum() == 0 ? null : diff.multiply(BigDecimal.valueOf(100)).divide(first.abs(), 1, RoundingMode.HALF_UP));
            m.put("trend", trend);
            m.put("series", StreamUtils.toList(list, FuFormRecordValue::getValueNum));
            items.add(m);
            if (list.size() > 1) {
                sentences.add(names.getOrDefault(code, code) + "共记录" + list.size() + "次，由" + plain(first) + "变为" + plain(last) + "，" + trend);
            }
        });
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("patientName", patient.getName());
        result.put("items", items);
        result.put("summary", sentences.isEmpty() ? "暂无足够的随访数据生成趋势摘要" : String.join("；", sentences) + "。");
        return result;
    }

    private static String plain(BigDecimal d) {
        return d.stripTrailingZeros().toPlainString();
    }
}
