package org.dromara.followup.app;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.constant.FollowupConstants;
import org.dromara.followup.domain.*;
import org.dromara.followup.domain.bo.FuFollowupTaskBo;
import org.dromara.followup.domain.bo.FuPatientArchiveBo;
import org.dromara.followup.domain.dto.FormFillBo;
import org.dromara.followup.domain.dto.PatientRegisterBo;
import org.dromara.followup.domain.dto.TaskFormDetailVo;
import org.dromara.followup.domain.vo.*;
import org.dromara.followup.mapper.*;
import org.dromara.followup.service.*;
import org.dromara.followup.support.DoctorQrCode;
import org.dromara.followup.support.FollowupContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

/**
 * 患者移动端（小程序）接口
 * <p>
 * 登录：POST /auth/login，grantType=xcx，body 带 accountType=patient；首次登录后调用 /app/patient/register 填写个人信息。
 * 所有接口均从登录态取患者本人，不接受前端传入的患者ID。
 *
 * @author followup
 */
@SaCheckLogin
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/app/patient")
public class AppPatientController extends BaseController {

    private final FollowupContext context;
    private final DoctorQrCode qrCode;
    private final FuPatientMapper patientMapper;
    private final FuPatientRelativeMapper relativeMapper;
    private final FuPatientDoctorMapper patientDoctorMapper;
    private final FuPatientPlanMapper patientPlanMapper;
    private final FuDoctorMapper doctorMapper;
    private final FuProjectMapper projectMapper;
    private final FuProjectMemberMapper projectMemberMapper;
    private final FuFollowupTaskMapper taskMapper;
    private final FuVisitRecordMapper visitRecordMapper;
    private final FuRemindMapper remindMapper;
    private final IFuPatientService patientService;
    private final IFuPatientArchiveService archiveService;
    private final IFuFollowupTaskService taskService;
    private final IFuFormFillService formFillService;
    private final IFuArticleService articleService;
    private final IFuSchemeService schemeService;

    // ------------------------------------------------------------------ 注册与个人信息

    /**
     * 注册：填写姓名、性别、身份证号、出生日期、手机号。
     * 姓名+手机号（或身份证）在平台已存在且未被其他账号认领时，自动关联并回显平台健康档案；
     * 已被其他账号认领时提示"手机号已被注册"。
     */
    @Log(title = "患者注册", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> register(@Validated @RequestBody PatientRegisterBo bo) {
        if (context.currentPatient() != null) {
            throw new ServiceException("您已完成注册");
        }
        FuPatient patient = claimOrCreate(bo, LoginHelper.getUserId(), FollowupConstants.SOURCE_PATIENT);
        relate(patient.getId(), "self");
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("patient", MapstructUtils.convert(patient, FuPatientVo.class));
        m.put("archive", archiveService.queryByPatient(patient.getId()));
        return R.ok(m);
    }

    /**
     * 认领平台已有患者，或新建患者
     *
     * @param ownerUserId 认领账号（就诊人传 null，不占用患者账号）
     */
    private FuPatient claimOrCreate(PatientRegisterBo bo, Long ownerUserId, String source) {
        FuPatient exist = patientService.findExisting(bo.getIdCard(), bo.getName(), bo.getPhone());
        if (exist != null) {
            if (ownerUserId != null) {
                if (exist.getUserId() != null && !exist.getUserId().equals(ownerUserId)) {
                    throw new ServiceException("手机号已被注册");
                }
                FuPatient update = new FuPatient();
                update.setId(exist.getId());
                update.setUserId(ownerUserId);
                patientMapper.updateById(update);
                exist.setUserId(ownerUserId);
            }
            return exist;
        }
        FuPatient p = new FuPatient();
        p.setName(bo.getName());
        p.setGender(bo.getGender());
        p.setIdCard(StringUtils.isBlank(bo.getIdCard()) ? null : bo.getIdCard().toUpperCase());
        p.setBirthDate(bo.getBirthDate());
        p.setPhone(bo.getPhone());
        p.setUserId(ownerUserId);
        p.setSource(source);
        patientMapper.insert(p);
        return p;
    }

    private void relate(Long patientId, String relation) {
        Long userId = LoginHelper.getUserId();
        boolean exist = relativeMapper.exists(QueryBuilder.lambda(FuPatientRelative.class)
            .eq(FuPatientRelative::getUserId, userId).eq(FuPatientRelative::getPatientId, patientId).build());
        if (!exist) {
            FuPatientRelative r = new FuPatientRelative();
            r.setUserId(userId);
            r.setPatientId(patientId);
            r.setRelation(relation);
            relativeMapper.insert(r);
        }
    }

    /**
     * 当前账号信息卡片：姓名、性别、年龄、手机号（未注册返回 null）
     */
    @GetMapping("/profile")
    public R<FuPatientVo> profile() {
        FuPatient p = context.currentPatient();
        if (p == null) {
            return R.ok();
        }
        FuPatientVo vo = MapstructUtils.convert(p, FuPatientVo.class);
        if (p.getBirthDate() != null) {
            vo.setAge(Period.between(p.getBirthDate(), LocalDate.now()).getYears());
        }
        return R.ok(vo);
    }

    /**
     * 修改个人基本信息（姓名、手机号不允许修改）
     */
    @PutMapping("/profile")
    public R<Void> updateProfile(@RequestBody FuPatient body) {
        FuPatient p = context.requirePatient();
        updateBasic(p.getId(), body);
        return R.ok();
    }

    private void updateBasic(Long patientId, FuPatient body) {
        FuPatient update = new FuPatient();
        update.setId(patientId);
        update.setGender(body.getGender());
        update.setBirthDate(body.getBirthDate());
        update.setHeight(body.getHeight());
        update.setWeight(body.getWeight());
        update.setAddress(body.getAddress());
        update.setDiseaseInfo(body.getDiseaseInfo());
        if (StringUtils.isNotBlank(body.getIdCard())) {
            FuPatient other = patientService.findExisting(body.getIdCard(), null, null);
            if (other != null && !other.getId().equals(patientId)) {
                throw new ServiceException("身份证号已被使用");
            }
            update.setIdCard(body.getIdCard());
        }
        FuPatient db = patientMapper.selectById(patientId);
        if (update.getHeight() == null) {
            update.setHeight(db.getHeight());
        }
        if (update.getWeight() == null) {
            update.setWeight(db.getWeight());
        }
        patientService.computeBmi(update);
        patientMapper.updateById(update);
    }

    /**
     * 健康档案（平台层患者唯一）
     */
    @GetMapping("/archive")
    public R<FuPatientArchiveVo> archive(@RequestParam(required = false) Long patientId) {
        return R.ok(archiveService.queryByPatient(resolve(patientId)));
    }

    /**
     * 新增/修改健康档案
     */
    @PutMapping("/archive")
    public R<Void> saveArchive(@RequestBody FuPatientArchiveBo bo) {
        bo.setPatientId(resolve(bo.getPatientId()));
        archiveService.saveByPatient(bo);
        return R.ok();
    }

    /**
     * 解析操作的患者：为空取本人，否则必须是本账号的就诊人
     */
    private Long resolve(Long patientId) {
        FuPatient self = context.requirePatient();
        if (patientId == null || patientId.equals(self.getId())) {
            return self.getId();
        }
        boolean mine = relativeMapper.exists(QueryBuilder.lambda(FuPatientRelative.class)
            .eq(FuPatientRelative::getUserId, LoginHelper.getUserId())
            .eq(FuPatientRelative::getPatientId, patientId).build());
        if (!mine) {
            throw new ServiceException("无权访问该就诊人");
        }
        return patientId;
    }

    // ------------------------------------------------------------------ 就诊人

    /**
     * 就诊人列表
     */
    @GetMapping("/relatives")
    public R<List<Map<String, Object>>> relatives() {
        List<FuPatientRelative> rels = relativeMapper.selectList(QueryBuilder.lambda(FuPatientRelative.class)
            .eq(FuPatientRelative::getUserId, LoginHelper.getUserId()).build());
        if (rels.isEmpty()) {
            return R.ok(List.of());
        }
        Map<Long, FuPatient> patients = StreamUtils.toIdentityMap(patientMapper.selectByIds(StreamUtils.toSet(rels, FuPatientRelative::getPatientId)), FuPatient::getId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (FuPatientRelative r : rels) {
            FuPatient p = patients.get(r.getPatientId());
            if (p == null) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("patientId", p.getId());
            m.put("relation", r.getRelation());
            m.put("name", p.getName());
            m.put("gender", p.getGender());
            m.put("phone", p.getPhone());
            m.put("age", p.getBirthDate() == null ? null : Period.between(p.getBirthDate(), LocalDate.now()).getYears());
            list.add(m);
        }
        return R.ok(list);
    }

    /**
     * 新增就诊人
     */
    @RepeatSubmit()
    @PostMapping("/relatives")
    @Transactional(rollbackFor = Exception.class)
    public R<Long> addRelative(@Validated @RequestBody PatientRegisterBo bo) {
        context.requirePatient();
        FuPatient p = claimOrCreate(bo, null, FollowupConstants.SOURCE_PATIENT);
        relate(p.getId(), StringUtils.blankToDefault(bo.getRelation(), "other"));
        return R.ok(p.getId());
    }

    /**
     * 修改就诊人基本信息（姓名、手机号不允许修改）
     */
    @PutMapping("/relatives/{patientId}")
    public R<Void> updateRelative(@PathVariable("patientId") Long patientId, @RequestBody FuPatient body) {
        updateBasic(resolve(patientId), body);
        return R.ok();
    }

    /**
     * 删除就诊人（仅解除关联，不删除平台患者数据）
     */
    @DeleteMapping("/relatives/{patientId}")
    public R<Void> removeRelative(@PathVariable("patientId") Long patientId) {
        FuPatient self = context.requirePatient();
        if (self.getId().equals(patientId)) {
            throw new ServiceException("不能删除本人");
        }
        relativeMapper.delete(QueryBuilder.lambda(FuPatientRelative.class)
            .eq(FuPatientRelative::getUserId, LoginHelper.getUserId())
            .eq(FuPatientRelative::getPatientId, patientId).build());
        return R.ok();
    }

    // ------------------------------------------------------------------ 扫码绑定

    /**
     * 扫码回显：医生信息及医生绑定项目下的疾病
     */
    @GetMapping("/bind/preview")
    public R<Map<String, Object>> bindPreview(@RequestParam String scene) {
        DoctorQrCode.Scene s = qrCode.decode(scene);
        FuDoctor doctor = doctorMapper.selectOne(QueryBuilder.lambda(FuDoctor.class).eq(FuDoctor::getUserId, s.doctorUserId()).build(), false);
        if (doctor == null || FollowupConstants.DISABLE.equals(doctor.getStatus())) {
            throw new ServiceException("医生不存在或已停用");
        }
        List<FuProjectVo> projects = doctorProjects(s.doctorUserId(), s.projectId());
        Map<String, Object> m = new LinkedHashMap<>();
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("name", doctor.getName());
        d.put("hospital", doctor.getHospital());
        d.put("dept", doctor.getDept());
        d.put("center", doctor.getCenter());
        d.put("title", doctor.getTitle());
        d.put("avatar", doctor.getAvatar());
        m.put("doctor", d);
        m.put("projects", StreamUtils.toList(projects, p -> Map.of("projectId", p.getId(), "projectName", p.getProjectName(),
            "diseaseCode", StringUtils.defaultString(p.getDiseaseCode()))));
        FuPatient self = context.currentPatient();
        m.put("registered", self != null);
        m.put("bound", self != null && patientDoctorMapper.exists(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, self.getId())
            .eq(FuPatientDoctor::getDoctorId, s.doctorUserId())
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON).build()));
        return R.ok(m);
    }

    private List<FuProjectVo> doctorProjects(Long doctorUserId, Long projectId) {
        Set<Long> ids = StreamUtils.toSet(projectMemberMapper.selectList(QueryBuilder.lambda(FuProjectMember.class)
            .eq(FuProjectMember::getUserId, doctorUserId)
            .eq(FuProjectMember::getMemberType, FollowupConstants.MEMBER_DOCTOR)
            .eqIfPresent(FuProjectMember::getProjectId, projectId)
            .build()), FuProjectMember::getProjectId);
        if (ids.isEmpty()) {
            return List.of();
        }
        return projectMapper.selectVoList(QueryBuilder.lambda(FuProject.class)
            .in(FuProject::getId, ids).eq(FuProject::getStatus, FollowupConstants.PROJECT_PUBLISHED).build());
    }

    /**
     * 选择医生下的疾病（项目）进行绑定。未注册时可同时提交注册信息。
     *
     * @return status：bound 已绑定 / success 绑定成功 / phone_registered 手机号已被注册
     */
    @Log(title = "患者扫码绑定", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/bind")
    @Transactional(rollbackFor = Exception.class)
    public R<Map<String, Object>> bind(@RequestParam String scene, @RequestParam Long projectId,
                                       @RequestBody(required = false) PatientRegisterBo register) {
        DoctorQrCode.Scene s = qrCode.decode(scene);
        if (s.projectId() != null && !s.projectId().equals(projectId)) {
            throw new ServiceException("二维码与所选疾病不匹配");
        }
        if (doctorProjects(s.doctorUserId(), projectId).isEmpty()) {
            throw new ServiceException("该医生未参与此项目或项目未发布");
        }
        FuPatient patient = context.currentPatient();
        if (patient == null) {
            if (register == null) {
                throw new ServiceException("请先填写个人信息");
            }
            FuPatient exist = patientService.findExisting(register.getIdCard(), register.getName(), register.getPhone());
            if (exist != null && exist.getUserId() != null && !exist.getUserId().equals(LoginHelper.getUserId())) {
                return R.ok(Map.of("status", "phone_registered"));
            }
            patient = claimOrCreate(register, LoginHelper.getUserId(), FollowupConstants.SOURCE_PATIENT);
            relate(patient.getId(), "self");
        }
        boolean bound = patientDoctorMapper.exists(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, patient.getId())
            .eq(FuPatientDoctor::getDoctorId, s.doctorUserId())
            .eq(FuPatientDoctor::getProjectId, projectId)
            .eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON).build());
        if (bound) {
            return R.ok(Map.of("status", "bound"));
        }
        patientService.bind(patient.getId(), s.doctorUserId(), projectId, FollowupConstants.SOURCE_PATIENT);
        return R.ok(Map.of("status", "success"));
    }

    // ------------------------------------------------------------------ 首页

    /**
     * 首页：科普文章、我的医生、今日待办（前三条）、复诊提醒（未来一周）、用药/运动/饮食提醒
     */
    @GetMapping("/home")
    public R<Map<String, Object>> home() {
        FuPatient p = context.requirePatient();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("articles", articleService.formalArticles(diseaseTags(p), null, 6));
        m.put("doctors", myDoctors(p.getId()));
        m.put("todayTodo", todo(p.getId(), "todo", 3));
        m.put("visitReminds", visitReminds(p.getId()));
        m.put("healthReminds", healthReminds(p.getId()));
        return R.ok(m);
    }

    /**
     * 患者所属病种标签：绑定项目的病种编码 + 患者疾病信息
     */
    private String diseaseTags(FuPatient p) {
        Set<Long> projectIds = StreamUtils.toSet(patientDoctorMapper.selectList(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, p.getId()).eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON)
            .isNotNull(FuPatientDoctor::getProjectId).build()), FuPatientDoctor::getProjectId);
        List<String> tags = new ArrayList<>();
        if (!projectIds.isEmpty()) {
            projectMapper.selectByIds(projectIds).forEach(pr -> {
                if (StringUtils.isNotBlank(pr.getDiseaseCode())) {
                    tags.add(pr.getDiseaseCode());
                }
            });
        }
        if (StringUtils.isNotBlank(p.getDiseaseInfo())) {
            tags.addAll(List.of(p.getDiseaseInfo().split("[,，、]")));
        }
        return String.join(",", tags);
    }

    /**
     * 科普文章（按病种标签匹配，tag=all 显示全部）
     */
    @GetMapping("/articles")
    public R<List<FuArticleVo>> articles(@RequestParam(required = false) String keyword, @RequestParam(required = false) String tag) {
        FuPatient p = context.requirePatient();
        String tags = "all".equals(tag) ? null : StringUtils.isNotBlank(tag) ? tag : diseaseTags(p);
        return R.ok(articleService.formalArticles(tags, keyword, 50));
    }

    /**
     * 文章详情
     */
    @GetMapping("/articles/{id}")
    public R<FuArticleVo> article(@PathVariable("id") Long id) {
        return R.ok(articleService.formalDetail(id));
    }

    /**
     * 我的医生：姓名、中心、科室
     */
    @GetMapping("/doctors")
    public R<List<Map<String, Object>>> doctors() {
        return R.ok(myDoctors(context.requirePatient().getId()));
    }

    private List<Map<String, Object>> myDoctors(Long patientId) {
        List<FuPatientDoctor> binds = patientDoctorMapper.selectList(QueryBuilder.lambda(FuPatientDoctor.class)
            .eq(FuPatientDoctor::getPatientId, patientId).eq(FuPatientDoctor::getBindStatus, FollowupConstants.BIND_ON).build());
        if (binds.isEmpty()) {
            return List.of();
        }
        List<FuDoctor> doctors = doctorMapper.selectList(QueryBuilder.lambda(FuDoctor.class)
            .in(FuDoctor::getUserId, StreamUtils.toSet(binds, FuPatientDoctor::getDoctorId)).build());
        return StreamUtils.toList(doctors, d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", d.getName());
            m.put("center", d.getCenter());
            m.put("hospital", d.getHospital());
            m.put("dept", d.getDept());
            m.put("title", d.getTitle());
            m.put("avatar", d.getAvatar());
            return m;
        });
    }

    /**
     * 我的代办：tab=todo 未完成 / done 已完成
     */
    @GetMapping("/tasks")
    public R<PageResult<FuFollowupTaskVo>> tasks(@RequestParam(defaultValue = "todo") String tab, PageQuery pageQuery) {
        FuFollowupTaskBo bo = new FuFollowupTaskBo();
        bo.setPatientId(resolve(null));
        bo.setFillMode(FollowupConstants.FILL_PATIENT);
        bo.setStatus("done".equals(tab) ? FollowupConstants.TASK_DONE : FollowupConstants.TASK_PENDING);
        return R.ok(taskService.queryPageList(bo, pageQuery));
    }

    private List<FuFollowupTaskVo> todo(Long patientId, String tab, int limit) {
        PageQuery q = new PageQuery();
        q.setPageNum(1);
        q.setPageSize(limit);
        FuFollowupTaskBo bo = new FuFollowupTaskBo();
        bo.setPatientId(patientId);
        bo.setFillMode(FollowupConstants.FILL_PATIENT);
        bo.setStatus(FollowupConstants.TASK_PENDING);
        // 今日待办：计划执行时间截至今天的未完成任务，按计划时间倒序
        bo.getParams().put("beginPlanTime", LocalDate.of(2000, 1, 1).atStartOfDay());
        bo.getParams().put("endPlanTime", LocalDate.now().plusDays(1).atStartOfDay());
        return new ArrayList<>(taskService.queryPageList(bo, q).getRows());
    }

    /**
     * 复诊提醒：未来一周的复诊日期、复诊医院、生成该复诊的医生信息
     */
    private List<Map<String, Object>> visitReminds(Long patientId) {
        List<FuVisitRecord> visits = visitRecordMapper.selectList(QueryBuilder.lambda(FuVisitRecord.class)
            .eq(FuVisitRecord::getPatientId, patientId)
            .between(FuVisitRecord::getNextVisitDate, LocalDate.now(), LocalDate.now().plusDays(7))
            .orderByAsc(FuVisitRecord::getNextVisitDate).build());
        return StreamUtils.toList(visits, v -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("visitDate", v.getNextVisitDate());
            m.put("hospital", v.getHospital());
            m.put("dept", v.getDept());
            m.put("doctorName", v.getDoctorName());
            return m;
        });
    }

    /**
     * 用药/运动/饮食提醒：当前进行中健康方案下的方案项
     */
    private Map<String, Object> healthReminds(Long patientId) {
        Map<String, Object> m = new LinkedHashMap<>();
        List<Object> drugs = new ArrayList<>();
        List<Object> exercises = new ArrayList<>();
        List<Object> diets = new ArrayList<>();
        for (FuPatientPlan plan : patientPlanMapper.selectList(QueryBuilder.lambda(FuPatientPlan.class)
            .eq(FuPatientPlan::getPatientId, patientId).eq(FuPatientPlan::getStatus, FollowupConstants.PLAN_ACTIVE).build())) {
            schemeService.healthSchemes(plan.getProjectId(), plan.getGroupId(), true).forEach(s -> {
                drugs.addAll(s.getDrugs());
                exercises.addAll(s.getExercises());
                diets.addAll(s.getDiets());
            });
        }
        m.put("drug", drugs);
        m.put("exercise", exercises);
        m.put("diet", diets);
        return m;
    }

    /**
     * 我的提醒消息（最近 30 天）
     */
    @GetMapping("/reminds")
    public R<List<FuRemindVo>> reminds() {
        FuPatient p = context.requirePatient();
        return R.ok(remindMapper.selectVoList(QueryBuilder.lambda(FuRemind.class)
            .eq(FuRemind::getPatientId, p.getId())
            .eq(FuRemind::getSendStatus, FollowupConstants.SEND_DONE)
            .ge(FuRemind::getRemindTime, LocalDateTime.now().minusDays(30))
            .orderByDesc(FuRemind::getRemindTime)
            .last("limit 100").build()));
    }

    // ------------------------------------------------------------------ 随访任务填写

    /**
     * 随访任务详情（CRF 表单）
     */
    @GetMapping("/tasks/{taskId}")
    public R<TaskFormDetailVo> task(@PathVariable("taskId") Long taskId) {
        return R.ok(formFillService.taskDetail(taskId, true));
    }

    /**
     * 保存/提交 CRF 表单
     */
    @RepeatSubmit()
    @PostMapping("/tasks/save")
    public R<Long> saveForm(@Validated @RequestBody FormFillBo bo) {
        return R.ok(formFillService.save(bo, true));
    }

    /**
     * 提交整个随访任务
     */
    @PutMapping("/tasks/{taskId}/complete")
    public R<Void> complete(@PathVariable("taskId") Long taskId) {
        formFillService.completeTask(taskId, true);
        return R.ok();
    }

    // ------------------------------------------------------------------ 就诊记录

    /**
     * 历次就诊记录
     */
    @GetMapping("/visits")
    public R<List<FuVisitRecordVo>> visits(@RequestParam(required = false) Long patientId) {
        return R.ok(visitRecordMapper.selectVoList(QueryBuilder.lambda(FuVisitRecord.class)
            .eq(FuVisitRecord::getPatientId, resolve(patientId))
            .orderByDesc(FuVisitRecord::getVisitDate).build()));
    }
}
