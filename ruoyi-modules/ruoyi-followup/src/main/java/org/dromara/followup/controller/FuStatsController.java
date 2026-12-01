package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.file.FileUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.service.FuResearchService;
import org.dromara.followup.service.FuStatsService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 运营看板与科研数据
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup")
public class FuStatsController extends BaseController {

    private final FuStatsService statsService;
    private final FuResearchService researchService;
    private final org.dromara.followup.service.FuReportService reportService;

    @SaCheckPermission("followup:dashboard:view")
    @GetMapping("/stats/dashboard")
    public R<Map<String, Object>> dashboard(@RequestParam(defaultValue = "30") int days,
                                            @RequestParam(required = false) String orgName) {
        return R.ok(statsService.dashboard(Math.max(1, Math.min(days, 365)), orgName));
    }

    /**
     * 月度随访质量报表（CSV，Excel 可直接打开）
     */
    @SaCheckPermission("followup:dashboard:view")
    @Log(title = "月度随访报表", businessType = BusinessType.EXPORT)
    @PostMapping("/stats/report/export")
    public void monthlyReport(@RequestParam String month, HttpServletResponse response) throws IOException {
        java.time.YearMonth ym = java.time.YearMonth.parse(month);
        write(response, "随访月报_" + month + ".csv", FuResearchService.toCsv(statsService.monthlyReport(ym)));
    }

    /**
     * 个人身心评估报告
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/report/patient/{id}")
    public R<Map<String, Object>> patientReport(@PathVariable Long id) {
        return R.ok(reportService.patientReport(id));
    }

    /**
     * 人员工作量统计（绩效考核依据）
     */
    @SaCheckPermission("followup:dashboard:view")
    @GetMapping("/stats/workload")
    public R<List<Map<String, Object>>> workload(@RequestParam(defaultValue = "30") int days) {
        return R.ok(reportService.workload(Math.max(1, Math.min(days, 3650))));
    }

    /**
     * 满意度分析
     */
    @SaCheckPermission("followup:dashboard:view")
    @GetMapping("/stats/satisfaction")
    public R<Map<String, Object>> satisfaction(@RequestParam(defaultValue = "30") int days) {
        return R.ok(statsService.satisfaction(Math.max(1, Math.min(days, 365))));
    }

    /**
     * 队列概览：各时间点保留率 + 指定时间点变量描述统计
     */
    @SaCheckPermission("followup:research:view")
    @GetMapping("/research/overview")
    public R<Map<String, Object>> overview(@RequestParam Long planId, @RequestParam(required = false) String timepoint) {
        return R.ok(researchService.overview(planId, timepoint));
    }

    @SaCheckPermission("followup:research:view")
    @GetMapping("/research/codebook")
    public R<List<Map<String, Object>>> codebook(@RequestParam Long planId) {
        return R.ok(researchService.codebook(planId));
    }

    /**
     * 预览数据集前 N 行
     */
    @SaCheckPermission("followup:research:view")
    @GetMapping("/research/preview")
    public R<List<List<String>>> preview(@RequestParam Long planId, @RequestParam(defaultValue = "long") String format,
                                         @RequestParam(defaultValue = "false") boolean includeAll) {
        List<List<String>> rows = researchService.dataset(planId, format, includeAll);
        return R.ok(rows.subList(0, Math.min(rows.size(), 21)));
    }

    /**
     * 导出去标识化数据集（CSV）
     */
    @SaCheckPermission("followup:research:export")
    @Log(title = "科研数据集导出", businessType = BusinessType.EXPORT)
    @PostMapping("/research/export")
    public void export(@RequestParam Long planId, @RequestParam(defaultValue = "long") String format,
                       @RequestParam(defaultValue = "false") boolean includeAll, HttpServletResponse response) throws IOException {
        write(response, "followup_dataset_" + planId + "_" + format + ".csv",
            FuResearchService.toCsv(researchService.dataset(planId, format, includeAll)));
    }

    /**
     * 导出智能体干预过程数据（CSV）：checkin 打卡 / chat 问答 / reading 宣教阅读
     */
    @SaCheckPermission("followup:research:export")
    @Log(title = "智能体干预数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/research/agent/export")
    public void exportAgent(@RequestParam(defaultValue = "checkin") String kind, @RequestParam(required = false) String cohortTag,
                            @RequestParam(defaultValue = "false") boolean includeAll, HttpServletResponse response) throws IOException {
        write(response, "agent_" + kind + ".csv", FuResearchService.toCsv(researchService.agentData(kind, cohortTag, includeAll)));
    }

    /**
     * 导出变量字典（CSV）
     */
    @SaCheckPermission("followup:research:export")
    @Log(title = "科研变量字典导出", businessType = BusinessType.EXPORT)
    @PostMapping("/research/codebook/export")
    public void exportCodebook(@RequestParam Long planId, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> book = researchService.codebook(planId);
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("variable", "label", "type", "unit", "values", "termCode", "missing"));
        for (Map<String, Object> m : book) {
            rows.add(List.of(s(m.get("variable")), s(m.get("label")), s(m.get("type")), s(m.get("unit")),
                s(m.get("values")), s(m.get("termCode")), s(m.get("missing"))));
        }
        write(response, "followup_codebook_" + planId + ".csv", FuResearchService.toCsv(rows));
    }

    private static String s(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private void write(HttpServletResponse response, String filename, String csv) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        FileUtils.setAttachmentResponseHeader(response, filename);
        response.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
    }
}
