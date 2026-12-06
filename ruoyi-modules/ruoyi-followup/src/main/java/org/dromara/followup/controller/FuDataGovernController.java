package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.fesod.sheet.FesodSheet;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.service.IFuDataGovernService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据治理：历史数据导入、科研数据导出、随访摘要
 *
 * @author followup
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/govern")
public class FuDataGovernController extends BaseController {

    private final IFuDataGovernService governService;

    /**
     * 导入历史临床研究数据到表单
     */
    @SaCheckPermission("followup:govern:import")
    @Log(title = "历史数据导入", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Map<String, Object>> importRecords(@RequestParam Long formId, @RequestParam(required = false) Long projectId,
                                                @RequestPart("file") MultipartFile file) throws IOException {
        return R.ok(governService.importRecords(formId, projectId, file.getInputStream()));
    }

    /**
     * 科研数据导出（表单宽表 Excel）
     */
    @SuppressWarnings("unchecked")
    @SaCheckPermission("followup:govern:export")
    @Log(title = "科研数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@RequestParam Long formId, @RequestParam(required = false) Long projectId, HttpServletResponse response) throws IOException {
        Map<String, Object> wide = governService.exportWide(formId, projectId);
        List<List<String>> head = new ArrayList<>();
        for (String h : (List<String>) wide.get("head")) {
            head.add(List.of(h));
        }
        String fileName = URLEncoder.encode(wide.get("formName") + "_科研数据.xlsx", StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName);
        FesodSheet.write(response.getOutputStream()).head(head).sheet("数据").doWrite((List<List<Object>>) wide.get("rows"));
    }

    /**
     * 患者随访摘要（数值指标趋势）
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/summary/{patientId}")
    public R<Map<String, Object>> summary(@PathVariable("patientId") Long patientId) {
        return R.ok(governService.patientSummary(patientId));
    }
}
