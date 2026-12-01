package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.followup.service.FuFhirService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * FHIR R4 接口（application/fhir+json），供专病库 / CDR / 科研平台对接。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/followup/fhir", produces = {"application/fhir+json", MediaType.APPLICATION_JSON_VALUE})
public class FuFhirController {

    private final FuFhirService fhirService;

    @SaCheckPermission("followup:research:view")
    @GetMapping("/Questionnaire/{formId}")
    public Map<String, Object> questionnaire(@PathVariable Long formId) {
        return fhirService.questionnaire(formId);
    }

    @SaCheckPermission("followup:research:view")
    @GetMapping("/QuestionnaireResponse/{recordId}")
    public Map<String, Object> response(@PathVariable Long recordId) {
        return fhirService.questionnaireResponse(recordId);
    }

    @SaCheckPermission("followup:research:export")
    @Log(title = "FHIR 数据导出", businessType = BusinessType.EXPORT)
    @GetMapping("/Bundle")
    public Map<String, Object> bundle(@RequestParam Long planId, @RequestParam(defaultValue = "false") boolean includeAll) {
        return fhirService.bundle(planId, includeAll);
    }
}
