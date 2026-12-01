package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;
import org.dromara.followup.domain.vo.FuRecordVo;
import org.dromara.followup.service.IFuPatientService;
import org.dromara.followup.service.IFuTaskService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 随访患者
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/patient")
public class FuPatientController extends BaseController {

    private final IFuPatientService patientService;
    private final IFuTaskService taskService;
    private final org.dromara.followup.config.FollowupProperties properties;

    @SaCheckPermission("followup:patient:list")
    @GetMapping("/list")
    public R<PageResult<FuPatientVo>> list(FuPatientBo bo, PageQuery pageQuery) {
        return R.ok(patientService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}")
    public R<FuPatientVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(patientService.queryById(id));
    }

    /**
     * 患者随访时间轴（全部随访记录）
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}/records")
    public R<List<FuRecordVo>> records(@PathVariable Long id) {
        return R.ok(taskService.patientRecords(id));
    }

    /**
     * 新增患者
     *
     * @param autoEnroll 是否按诊断 / 科室自动入组随访计划
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "随访患者", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FuPatientBo bo,
                       @RequestParam(defaultValue = "true") boolean autoEnroll) {
        return toAjax(patientService.insertByBo(bo, autoEnroll));
    }

    @SaCheckPermission("followup:patient:edit")
    @Log(title = "随访患者", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FuPatientBo bo) {
        return toAjax(patientService.updateByBo(bo));
    }

    @SaCheckPermission("followup:patient:remove")
    @Log(title = "随访患者", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(patientService.deleteWithValidByIds(List.of(ids)));
    }

    /**
     * 入组随访计划
     */
    @SaCheckPermission("followup:patient:edit")
    @Log(title = "随访入组", businessType = BusinessType.INSERT)
    @PostMapping("/{id}/enroll/{planId}")
    public R<Integer> enroll(@PathVariable Long id, @PathVariable Long planId) {
        int n = patientService.enroll(id, planId);
        return R.ok("已生成 " + n + " 个随访任务", n);
    }

    /**
     * 患者端智能体链接（护士发给患者或生成二维码，患者在微信中打开）
     */
    @SaCheckPermission("followup:patient:query")
    @GetMapping("/{id}/appLink")
    public R<String> appLink(@PathVariable Long id) {
        FuPatientVo p = patientService.queryById(id);
        if (p == null || p.getAppToken() == null) {
            return R.fail("患者不存在或未生成令牌");
        }
        return R.ok("ok", properties.getPublicAppUrl() + p.getAppToken());
    }

    /**
     * 下载导入模板
     */
    @SaCheckPermission("followup:patient:add")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        org.dromara.common.excel.utils.ExcelBuilder.of(new java.util.ArrayList<>(),
            org.dromara.followup.domain.vo.FuPatientImportVo.class).sheetName("出院患者").toResponse(response);
    }

    /**
     * Excel 导入出院患者（按 住院号+出院日期 去重，自动入组）
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "出院患者导入", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Map<String, Object>> importData(@RequestPart("file") org.springframework.web.multipart.MultipartFile file) throws Exception {
        var rows = org.dromara.common.excel.utils.ExcelBuilder.read(file.getInputStream(),
            org.dromara.followup.domain.vo.FuPatientImportVo.class).doRead().getList();
        java.util.List<String> errors = new java.util.ArrayList<>();
        java.util.List<FuPatientBo> list = new java.util.ArrayList<>();
        int line = 1;
        for (var r : rows) {
            line++;
            try {
                list.add(toBo(r));
            } catch (Exception e) {
                errors.add("第 " + line + " 行：" + e.getMessage());
            }
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>(patientService.sync(list));
        result.put("errors", errors);
        return R.ok(result);
    }

    private FuPatientBo toBo(org.dromara.followup.domain.vo.FuPatientImportVo r) {
        if (org.dromara.common.core.utils.StringUtils.isBlank(r.getPatientName())) {
            throw new IllegalArgumentException("姓名为空");
        }
        FuPatientBo bo = new FuPatientBo();
        bo.setPatientNo(trim(r.getPatientNo()));
        bo.setPatientName(trim(r.getPatientName()));
        bo.setGender("男".equals(trim(r.getGender())) ? "0" : "女".equals(trim(r.getGender())) ? "1" : "2");
        bo.setBirthDate(date(r.getBirthDate()));
        bo.setPhone(trim(r.getPhone()));
        bo.setContactPhone(trim(r.getContactPhone()));
        bo.setOrgName(trim(r.getOrgName()));
        bo.setDeptName(trim(r.getDeptName()));
        bo.setDiagCode(trim(r.getDiagCode()));
        bo.setDiagName(trim(r.getDiagName()));
        bo.setOperationName(trim(r.getOperationName()));
        bo.setAdmissionDate(date(r.getAdmissionDate()));
        bo.setDischargeDate(date(r.getDischargeDate()));
        bo.setDoctorName(trim(r.getDoctorName()));
        bo.setResearchConsent("是".equals(trim(r.getResearchConsent())) ? "1" : "0");
        if (bo.getDischargeDate() == null) {
            throw new IllegalArgumentException("出院日期为空或格式错误");
        }
        if (bo.getPhone() == null || !bo.getPhone().matches("^[0-9\\-+]{7,20}$")) {
            throw new IllegalArgumentException("联系电话为空或格式错误");
        }
        return bo;
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static java.time.LocalDate date(String s) {
        String t = trim(s);
        if (t == null) {
            return null;
        }
        t = t.replace("/", "-").replace(".", "-");
        if (t.matches("\\d{8}")) {
            t = t.substring(0, 4) + "-" + t.substring(4, 6) + "-" + t.substring(6);
        }
        if (t.length() > 10) {
            t = t.substring(0, 10);
        }
        String[] p = t.split("-");
        if (p.length != 3) {
            throw new IllegalArgumentException("日期格式错误：" + s);
        }
        return java.time.LocalDate.of(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2].trim()));
    }

    /**
     * 批量同步出院患者（与开放接口同逻辑，供院内信息科手工导入 JSON）
     */
    @SaCheckPermission("followup:patient:add")
    @Log(title = "出院患者同步", businessType = BusinessType.IMPORT)
    @PostMapping("/sync")
    public R<Map<String, Integer>> sync(@RequestBody List<FuPatientBo> list) {
        return R.ok(patientService.sync(list));
    }
}
