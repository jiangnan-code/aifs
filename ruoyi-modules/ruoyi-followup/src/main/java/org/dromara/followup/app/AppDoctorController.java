package org.dromara.followup.app;

import cn.dev33.satoken.annotation.SaCheckLogin;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.config.FollowupProperties;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.bo.*;
import org.dromara.followup.domain.dto.*;
import org.dromara.followup.domain.vo.*;
import org.dromara.followup.engine.HealthPlanEngine;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.*;
import org.dromara.followup.support.DoctorQrCode;
import org.dromara.followup.support.FollowupContext;
import org.dromara.followup.support.WxApiClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * 医生移动端（小程序）接口
 * <p>
 * 登录：POST /auth/login，grantType=xcx，body 带 accountType=doctor；首次登录后调用 /app/doctor/profile 完善信息入驻平台。
 * 所有接口均以当前登录医生为数据范围。
 *
 * @author followup
 */
@SaCheckLogin
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/doctor")
public class AppDoctorController extends BaseController {

    private final FollowupContext context;
    private final FollowupProperties properties;
    private final DoctorQrCode qrCode;
    private final WxApiClient wxApiClient;
    private final FuDoctorMapper doctorMapper;
    private final FuProjectMapper projectMapper;
    private final FuProjectMemberMapper projectMemberMapper;
    private final FuProjectGroupMapper groupMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuFollowupTaskMapper taskMapper;
    private final FuFormRecordMapper recordMapper;
    private final FuFormMapper formMapper;
    private final FuAlertRecordMapper alertMapper;
    private final IFuPatientService patientService;
    private final IFuPatientArchiveService archiveService;
    private final IFuPatientPlanService patientPlanService;
    private final IFuFollowupTaskService taskService;
    private final IFuFormFillService formFillService;
    private final IFuStatsService statsService;
    private final IFuVisitRecordService visitRecordService;
    private final IFuAlertRecordService alertRecordService;
    private final IFuSchemeService schemeService;
    private final HealthPlanEngine engine;
    private final IFuDataGovernService governService;

    // ------------------------------------------------------------------ 我的

    /**
     * 当前医生信息（未入驻返回 null）
     */
    @GetMapping("/profile")
    public R<FuDoctorVo> profile() {
        FuDoctor doctor = context.currentDoctor();
        return R.ok(doctor == null ? null : MapstructUtils.convert(doctor, FuDoctorVo.class));
    }

    /**
     * 首次填写个人信息入驻平台；入驻后姓名、手机号不可修改
     */
    @Log(title = "医生入驻/修改信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/profile")
    public R<Void> saveProfile(@RequestBody FuDoctorBo bo) {
        FuDoctor doctor = context.currentDoctor();
        if (doctor == null) {
            ValidatorUtils.validate(bo, AddGroup.class);
        }
        FuDoctor entity = MapstructUtils.convert(bo, FuDoctor.class);
        entity.setAvatar(bo.getAvatar());
        if (doctor == null) {
            boolean phoneUsed = doctorMapper.exists(QueryBuilder.lambda(FuDoctor.class).eq(FuDoctor::getPhone, bo.getPhone()).build());
            if (phoneUsed) {
                throw new ServiceException("手机号已被其他医生注册");
            }
            entity.setId(null);
            entity.setUserId(LoginHelper.getUserId());
            entity.setStatus(FollowupConstants.ENABLE);
            doctorMapper.insert(entity);
        } else {
            entity.setId(doctor.getId());
            entity.setUserId(null);
            entity.setName(null);
            entity.setPhone(null);
            entity.setStatus(null);
            doctorMapper.updateById(entity);
        }
        return R.ok();
    }

    // ------------------------------------------------------------------ 项目与二维码

    /**
     * 我参与的已发布项目
     */
    @GetMapping("/projects")
    public R<List<FuProjectVo>> projects() {
        FuDoctor doctor = context.requireDoctor();
        List<FuProjectMember> members = projectMemberMapper.selectList(QueryBuilder.lambda(FuProjectMember.class)
            .eq(FuProjectMember::getUserId, doctor.getUserId())
            .eq(FuProjectMember::getMemberType, FollowupConstants.MEMBER_DOCTOR)
            .eq(FuProjectMember::getJoinStatus, FollowupConstants.NO)
            .build());
        if (members.isEmpty()) {
            return R.ok(List.of());
        }
        return R.ok(projectMapper.selectVoList(QueryBuilder.lambda(FuProject.class)
            .in(FuProject::getId, StreamUtils.toSet(members, FuProjectMember::getProjectId))
            .eq(FuProject::getStatus, FollowupConstants.PROJECT_PUBLISHED)
            .build()));
    }

    /**
     * 项目组别列表
     */
    @GetMapping("/projects/{projectId}/groups")
    public R<List<FuProjectGroupVo>> groups(@PathVariable("projectId") Long projectId) {
        checkMember(projectId);
        return R.ok(groupMapper.selectVoList(QueryBuilder.lambda(FuProjectGroup.class)
            .eq(FuProjectGroup::getProjectId, projectId)
            .orderByAsc(FuProjectGroup::getOrderNum, FuProjectGroup::getId)
            .build()));
    }

    /**
     * 项目组别健康方案（只读）
     */
    @GetMapping("/projects/{projectId}/schemes")
    public R<List<HealthSchemeVo>> schemes(@PathVariable("projectId") Long projectId, @RequestParam(required = false) Long groupId) {
        checkMember(projectId);
        return R.ok(schemeService.healthSchemes(projectId, groupId, true));
    }

    /**
     * 医生二维码信息：scene 带签名的医生与项目信息，用于患者扫码绑定
     */
    @GetMapping("/qrcode")
    public R<Map<String, Object>> qrcode(@RequestParam(required = false) Long projectId) {
        FuDoctor doctor = context.requireDoctor();
        if (projectId != null) {
            checkMember(projectId);
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("scene", qrCode.encode(doctor.getUserId(), projectId));
        m.put("page", properties.getQrcode().getPage());
        m.put("doctor", MapstructUtils.convert(doctor, FuDoctorVo.class));
        m.put("project", projectId == null ? null : projectMapper.selectVoById(projectId));
        return R.ok(m);
    }

    /**
     * 医生二维码图片（患者端小程序的无限量小程序码）
     *
     * @param appid 患者端小程序 appid
     */
    @GetMapping(value = "/qrcode/image", produces = MediaType.IMAGE_PNG_VALUE)
    public void qrcodeImage(@RequestParam String appid, @RequestParam(required = false) Long projectId,
                            HttpServletResponse response) throws IOException {
        FuDoctor doctor = context.requireDoctor();
        if (projectId != null) {
            checkMember(projectId);
        }
        byte[] png = wxApiClient.unlimitedCode(appid, qrCode.encode(doctor.getUserId(), projectId), properties.getQrcode().getPage());
        response.setContentType(MediaType.IMAGE_PNG_VALUE);
        response.getOutputStream().write(png);
    }

    private void checkMember(Long projectId) {
        FuDoctor doctor = context.requireDoctor();
        boolean member = projectMemberMapper.exists(QueryBuilder.lambda(FuProjectMember.class)
            .eq(FuProjectMember::getProjectId, projectId)
            .eq(FuProjectMember::getUserId, doctor.getUserId())
            .eq(FuProjectMember::getMemberType, FollowupConstants.MEMBER_DOCTOR)
            .build());
        if (!member) {
            throw new ServiceException("您不是该项目的医生");
        }
    }

    // ------------------------------------------------------------------ 我的待办与统计

    /**
     * 我的待办：待分配组别的患者、未来一周及之前的待执行任务、待处理预警
     */
    @GetMapping("/todo")
    public R<Map<String, Object>> todo() {
        FuDoctor doctor = context.requireDoctor();
        Map<String, Object> m = new LinkedHashMap<>();
        FuPatientBo pb = new FuPatientBo();
        pb.getParams().put("tab", "unassigned");
        m.put("unassigned", patientService.queryPageList(pb, page(20)).getRows());
        FuFollowupTaskBo tb = new FuFollowupTaskBo();
        tb.setFillMode(FollowupConstants.FILL_DOCTOR);
        tb.getParams().put("tab", "due");
        m.put("pendingTasks", taskService.queryPageList(tb, page(50)).getRows());
        FuAlertRecordBo ab = new FuAlertRecordBo();
        ab.setHandleStatus(FollowupConstants.ALERT_WAIT);
        m.put("alerts", alertRecordService.queryPageList(ab, page(20)).getRows());
        m.put("stats", statsService.doctorDashboard(doctor.getUserId()));
        return R.ok(m);
    }

    private static PageQuery page(int size) {
        PageQuery q = new PageQuery();
        q.setPageNum(1);
        q.setPageSize(size);
        return q;
    }

    /**
     * 患者统计：绑定患者数、本月新增、待分配组别
     */
    @GetMapping("/stats")
    public R<Map<String, Long>> stats() {
        return R.ok(statsService.doctorDashboard(context.requireDoctor().getUserId()));
    }

    /**
     * 处理预警
     */
    @PutMapping("/alerts/{id}")
    public R<Void> handleAlert(@PathVariable("id") Long id, @RequestParam String handleStatus, @RequestParam(required = false) String note) {
        context.requireDoctor();
        alertRecordService.handle(id, handleStatus, note);
        return R.ok();
    }

    // ------------------------------------------------------------------ 患者管理

    /**
     * 所有患者：支持按疾病(diseaseInfo)、项目(params[projectId])、组别(params[groupId])筛选，姓名模糊查询
     */
    @GetMapping("/patients")
    public R<PageResult<FuPatientVo>> patients(FuPatientBo bo, PageQuery pageQuery) {
        context.requireDoctor();
        return R.ok(patientService.queryPageList(bo, pageQuery));
    }

    /**
     * 新建患者：平台已有（身份证或姓名+手机号）则直接绑定，否则新增并绑定
     *
     * @param projectId 绑定的项目（可空）
     */
    @Log(title = "医生新增患者", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/patients")
    public R<Long> addPatient(@Validated(AddGroup.class) @RequestBody FuPatientBo bo, @RequestParam(required = false) Long projectId) {
        FuDoctor doctor = context.requireDoctor();
        if (projectId != null) {
            checkMember(projectId);
        }
        FuPatient exist = patientService.findExisting(bo.getIdCard(), bo.getName(), bo.getPhone());
        if (exist != null) {
            patientService.bind(exist.getId(), doctor.getUserId(), projectId, FollowupConstants.SOURCE_DOCTOR);
            return R.ok("平台已有该患者，已直接绑定", exist.getId());
        }
        bo.getParams().put("projectId", projectId);
        patientService.insertByBo(bo);
        return R.ok(bo.getId());
    }

    /**
     * 患者详情：基本信息、档案（身高/体重/BMI等）、随访统计
     */
    @GetMapping("/patients/{id}")
    public R<Map<String, Object>> patient(@PathVariable("id") Long id) {
        context.requireDoctor();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("patient", patientService.queryById(id));
        m.put("archive", archiveService.queryByPatient(id));
        m.put("stats", formFillService.patientStats(id));
        return R.ok(m);
    }

    /**
     * 患者随访摘要（数值指标变化趋势）
     */
    @GetMapping("/patients/{id}/summary")
    public R<Map<String, Object>> summary(@PathVariable("id") Long id) {
        context.requireDoctor();
        return R.ok(governService.patientSummary(id));
    }

    /**
     * 修改患者健康档案
     */
    @PutMapping("/patients/{id}/archive")
    public R<Void> saveArchive(@PathVariable("id") Long id, @RequestBody FuPatientArchiveBo bo) {
        context.requireDoctor();
        bo.setPatientId(id);
        archiveService.saveByPatient(bo);
        return R.ok();
    }

    /**
     * 定时随访：患者全部随访任务及状态（tab：pending/week/done，可空）
     */
    @GetMapping("/patients/{id}/tasks")
    public R<PageResult<FuFollowupTaskVo>> patientTasks(@PathVariable("id") Long id, @RequestParam(required = false) String tab,
                                                        PageQuery pageQuery) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        FuFollowupTaskBo bo = new FuFollowupTaskBo();
        bo.setPatientId(id);
        bo.getParams().put("tab", tab);
        return R.ok(taskService.queryPageList(bo, pageQuery));
    }

    /**
     * 患者随访：当前日期及之前患者填写的随访任务记录
     */
    @GetMapping("/patients/{id}/patientTasks")
    public R<PageResult<FuFollowupTaskVo>> patientFilledTasks(@PathVariable("id") Long id, PageQuery pageQuery) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        FuFollowupTaskBo bo = new FuFollowupTaskBo();
        bo.setPatientId(id);
        bo.setFillMode(FollowupConstants.FILL_PATIENT);
        bo.getParams().put("endPlanTime", LocalDate.now().plusDays(1).atStartOfDay());
        bo.getParams().put("beginPlanTime", LocalDate.of(2000, 1, 1).atStartOfDay());
        return R.ok(taskService.queryPageList(bo, pageQuery));
    }

    /**
     * 表单记录：患者目前所有已提交的表单，标识患者/医生填写
     */
    @GetMapping("/patients/{id}/records")
    public R<List<Map<String, Object>>> records(@PathVariable("id") Long id) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        List<FuFormRecord> records = recordMapper.selectList(QueryBuilder.lambda(FuFormRecord.class)
            .select(FuFormRecord::getId, FuFormRecord::getFormId, FuFormRecord::getTaskId, FuFormRecord::getFillBy, FuFormRecord::getSubmitTime)
            .eq(FuFormRecord::getPatientId, id)
            .eq(FuFormRecord::getStatus, FollowupConstants.RECORD_SUBMITTED)
            .orderByDesc(FuFormRecord::getSubmitTime)
            .build());
        Map<Long, String> names = records.isEmpty() ? Map.of()
            : StreamUtils.toMap(formMapper.selectByIds(StreamUtils.toSet(records, FuFormRecord::getFormId)), FuForm::getId, FuForm::getFormName);
        List<Map<String, Object>> list = new ArrayList<>();
        for (FuFormRecord r : records) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("recordId", r.getId());
            m.put("taskId", r.getTaskId());
            m.put("formName", names.get(r.getFormId()));
            m.put("fillBy", FollowupConstants.FILL_PATIENT.equals(r.getFillBy()) ? "患者" : "医生");
            m.put("submitTime", r.getSubmitTime());
            list.add(m);
        }
        return R.ok(list);
    }

    /**
     * 就诊记录（含下次复诊日期，用于患者复诊提醒）
     */
    @GetMapping("/patients/{id}/visits")
    public R<List<FuVisitRecordVo>> visits(@PathVariable("id") Long id) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        FuVisitRecordBo bo = new FuVisitRecordBo();
        bo.setPatientId(id);
        return R.ok(visitRecordService.queryList(bo));
    }

    /**
     * 新增就诊记录
     */
    @PostMapping("/patients/{id}/visits")
    public R<Void> addVisit(@PathVariable("id") Long id, @RequestBody FuVisitRecordBo bo) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        bo.setPatientId(id);
        ValidatorUtils.validate(bo, AddGroup.class);
        return toAjax(visitRecordService.insertByBo(bo));
    }

    // ------------------------------------------------------------------ 健康方案管理

    /**
     * 推荐组别（根据患者疾病诊断、病程按组别规则匹配）
     */
    @GetMapping("/patients/{id}/suggestGroup")
    public R<FuProjectGroup> suggestGroup(@PathVariable("id") Long id, @RequestParam Long projectId) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        checkMember(projectId);
        return R.ok(engine.suggestGroup(id, projectId));
    }

    /**
     * 分配健康方案：选择组别下发，或 auto=true 按规则自动分配
     */
    @Log(title = "医生分配健康方案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/patients/{id}/plan")
    public R<Long> assign(@PathVariable("id") Long id, @RequestBody PlanAssignBo bo) {
        FuDoctor doctor = context.requireDoctor();
        bo.setPatientId(id);
        bo.setDoctorId(doctor.getUserId());
        return R.ok(patientPlanService.assign(bo).getId());
    }

    /**
     * 切换健康方案，同时更新随访任务
     */
    @Log(title = "医生切换健康方案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/plans/{planId}/switch")
    public R<Long> switchPlan(@PathVariable("planId") Long planId, @RequestBody PlanAssignBo bo) {
        context.requireDoctor();
        return R.ok(patientPlanService.switchPlan(planId, bo).getId());
    }

    /**
     * 取消健康方案
     */
    @PutMapping("/plans/{planId}/cancel")
    public R<Void> cancelPlan(@PathVariable("planId") Long planId, @RequestParam(required = false) String reason) {
        context.requireDoctor();
        patientPlanService.cancel(planId, reason);
        return R.ok();
    }

    /**
     * 健康方案记录：历次健康方案名称及开始时间
     */
    @GetMapping("/patients/{id}/plans")
    public R<List<FuPatientPlanVo>> planHistory(@PathVariable("id") Long id) {
        context.requireDoctor();
        context.checkPatientAccess(id);
        FuPatientPlanBo bo = new FuPatientPlanBo();
        bo.setPatientId(id);
        return R.ok(patientPlanService.queryList(bo));
    }

    // ------------------------------------------------------------------ 随访任务执行

    /**
     * 随访任务详情（表单定义 + 已填数据）
     */
    @GetMapping("/tasks/{taskId}")
    public R<TaskFormDetailVo> task(@PathVariable("taskId") Long taskId) {
        context.requireDoctor();
        return R.ok(formFillService.taskDetail(taskId, false));
    }

    /**
     * 保存/提交表单
     */
    @RepeatSubmit()
    @PostMapping("/tasks/save")
    public R<Long> saveForm(@Validated @RequestBody FormFillBo bo) {
        context.requireDoctor();
        return R.ok(formFillService.save(bo, false));
    }

    /**
     * 提交整个随访任务
     */
    @PutMapping("/tasks/{taskId}/complete")
    public R<Void> complete(@PathVariable("taskId") Long taskId) {
        context.requireDoctor();
        formFillService.completeTask(taskId, false);
        return R.ok();
    }

    /**
     * 任务日历
     */
    @GetMapping("/calendar")
    public R<List<CalendarItemVo>> calendar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        context.requireDoctor();
        return R.ok(taskService.calendar(start, end, null, null, null));
    }
}
