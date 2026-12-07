#!/usr/bin/env python3
"""随访模块标准 CRUD 代码 + 建表 SQL 生成器（一次性脚手架）。"""
import os, sys

ROOT = sys.argv[1]
BASE = os.path.join(ROOT, "ruoyi-modules/ruoyi-followup/src/main/java/org/dromara/followup")
PKG = "org.dromara.followup"
TYPES = {"S": "String", "L": "Long", "I": "Integer", "D": "LocalDate", "T": "LocalDateTime", "B": "BigDecimal"}
SQLT = {"S": "varchar(255)", "L": "bigint(20)", "I": "int(11)", "D": "date", "T": "datetime", "B": "decimal(12,2)"}

# (类名, 表名, 中文名, 业务路径(None=无controller), 字段...)
# 字段: name:type:comment[:q][:*] ; q in eq/like ; * = 必填 ; type 后可带 SQL 覆盖 S(1000)/X(text)
SPECS = [
    ("FuProject", "fu_project", "随访项目", "project", [
        "projectCode:S64:项目代码:like:*", "projectName:S128:项目名称:like:*", "companyId:L:所属单位(合作企业):eq:*",
        "projectType:S2:项目类型:eq:*", "diseaseCode:S64:病种编码:eq", "isPublic:S1:是否公开(0否 1是)", "allowFormAdjust:S1:允许单患者随访表调整(0否 1是)",
        "status:S1:状态(0初始化 1已发布 2已关闭):eq", "intro:X:项目介绍", "remark:S500:备注"]),
    ("FuProjectMember", "fu_project_member", "项目人员", "projectMember", [
        "projectId:L:项目ID:eq:*", "userId:L:用户ID:eq:*", "memberName:S64:姓名:like", "memberType:S1:人员类型(1企业人员 2医生):eq:*",
        "projectRole:S32:项目角色:eq", "joinStatus:S1:参与状态(0参与 1退出):eq"]),
    ("FuProjectGroup", "fu_project_group", "项目组别", "projectGroup", [
        "projectId:L:项目ID:eq:*", "groupName:S64:组别名称:like:*", "diseaseStage:S64:适用病程/严重度:eq",
        "autoAssignRule:S1000:自动分组规则(SpEL)", "orderNum:I:显示顺序", "remark:S500:备注"]),
    ("FuCompany", "fu_company", "合作企业", "company", [
        "name:S128:企业名称:like:*", "intro:S2000:简介", "website:S255:官方网站", "contactName:S64:联系人姓名",
        "contactEmail:S128:联系电子邮件", "contactPhone:S32:联系电话号码", "status:S1:状态(0正常 1停用):eq"]),
    ("FuCompanyUser", "fu_company_user", "企业单位人员", "companyUser", [
        "companyId:L:企业ID:eq:*", "userId:L:系统用户ID:eq", "name:S64:姓名:like:*", "phone:S32:手机号:like", "post:S64:职务"]),
    ("FuForm", "fu_form", "CRF表单", "form", [
        "formName:S128:表单名称:like:*", "formCode:S64:表单编码:eq", "tags:S255:标签:like", "status:S1:发布状态(0草稿 1已发布):eq",
        "version:I:版本号", "projectId:L:所属项目(空为平台表单库):eq", "sourceFormId:L:来源表单ID", "uiConfig:X:界面设置(JSON)", "remark:S500:备注"]),
    ("FuFormVariable", "fu_form_variable", "表单变量", "formVariable", [
        "formId:L:表单ID:eq:*", "varCode:S64:变量编码:like:*", "varName:S128:变量名称:like:*",
        "varType:S16:变量类型(text/number/radio/checkbox/date/datetime/textarea/file):eq:*", "unit:S32:单位", "options:S2000:选项(JSON数组)",
        "required:S1:是否必填(0否 1是)", "minValue:B:最小值", "maxValue:B:最大值", "regex:S255:校验正则", "showIf:S1000:显示条件(SpEL)", "formula:S1000:计算公式(SpEL)", "groupName:S64:分组", "orderNum:I:排序", "remark:S500:说明"]),
    ("FuFormRecord", "fu_form_record", "表单填写记录", "formRecord", [
        "formId:L:表单ID:eq", "formVersion:I:表单版本", "patientId:L:患者ID:eq", "taskId:L:随访任务ID:eq", "projectId:L:项目ID:eq",
        "fillBy:S1:填写人类型(1医生 2患者):eq", "fillerId:L:填写人用户ID", "status:S1:状态(0暂存 1已提交):eq", "submitTime:T:提交时间",
        "data:X:表单数据(JSON)", "valid:S1:是否有效(0否 1是):eq", "source:S1:来源(0随访 1导入):eq"]),
    ("FuFormRecordValue", "fu_form_record_value", "表单变量值", None, [
        "recordId:L:记录ID", "formId:L:表单ID", "patientId:L:患者ID", "varCode:S64:变量编码", "valueNum:B:数值", "valueText:S2000:文本值", "valueDate:T:日期值"]),
    ("FuDictDrug", "fu_dict_drug", "用药字典", "dictDrug", [
        "drugName:S128:药物名称:like:*", "spec:S128:规格", "dosage:S64:剂量", "frequency:S64:频次", "usageMethod:S64:用法", "status:S1:状态(0正常 1停用):eq", "remark:S500:备注"]),
    ("FuDictExercise", "fu_dict_exercise", "运动字典", "dictExercise", [
        "exerciseName:S128:运动项目:like:*", "intensity:S32:强度", "duration:S64:时长", "frequency:S64:频次", "status:S1:状态(0正常 1停用):eq", "remark:S500:备注"]),
    ("FuDictDiet", "fu_dict_diet", "饮食字典", "dictDiet", [
        "dietDesc:S500:饮食说明:like:*", "mealType:S16:餐次:eq", "calories:S32:热量", "status:S1:状态(0正常 1停用):eq", "remark:S500:备注"]),
    ("FuArticle", "fu_article", "文章", "article", [
        "title:S255:标题:like:*", "cover:S500:封面", "content:X:内容", "tags:S255:标签:like", "diseaseTags:S255:病种标签:like",
        "articleType:S1:文章类型(0平台 1医生):eq", "status:S1:状态(0草稿 1待审核 2正式 3驳回):eq", "authorId:L:作者:eq",
        "auditBy:L:审核人", "auditTime:T:审核时间", "auditRemark:S500:审核意见", "publishTime:T:发布时间"]),
    ("FuPlanFollowup", "fu_plan_followup", "随访方案", "planFollowup", [
        "projectId:L:项目ID:eq:*", "groupId:L:项目组别ID:eq:*", "planName:S128:随访名称:like:*",
        "followupType:S1:随访类型(1单次 2周期):eq:*", "followupMode:S1:随访方式(1医生填写 2患者填写):eq:*",
        "startOffsetDays:I:首次随访距方案开始天数", "periodDays:I:周期间隔天数", "times:I:随访次数(0不限)",
        "preCondition:S1000:前置条件(SpEL)", "effectCondition:S1000:生效条件(SpEL)", "remindBeforeDays:I:提前提醒天数", "status:S1:生效状态(0生效 1失效):eq"]),
    ("FuPlanFollowupForm", "fu_plan_followup_form", "随访方案表单", None, ["planId:L:随访方案ID", "formId:L:表单ID", "orderNum:I:排序"]),
    ("FuPlanEducation", "fu_plan_education", "宣教方案", "planEducation", [
        "projectId:L:项目ID:eq:*", "groupId:L:项目组别ID:eq:*", "articleId:L:文章ID:eq:*", "title:S255:宣教标题", "tags:S255:标签:like",
        "pushOffsetDays:I:推送时间(方案开始后天数)", "status:S1:生效状态(0生效 1失效):eq"]),
    ("FuPlanDrug", "fu_plan_drug", "用药方案", "planDrug", [
        "projectId:L:项目ID:eq:*", "groupId:L:项目组别ID:eq:*", "dictId:L:用药字典ID", "drugName:S128:药物名称:like:*", "dosage:S64:剂量",
        "frequency:S64:频次", "usageMethod:S64:用法", "remindTime:S64:提醒时间(HH:mm,逗号分隔)", "durationDays:I:持续天数", "status:S1:生效状态(0生效 1失效):eq"]),
    ("FuPlanExercise", "fu_plan_exercise", "运动方案", "planExercise", [
        "projectId:L:项目ID:eq:*", "groupId:L:项目组别ID:eq:*", "dictId:L:运动字典ID", "exerciseName:S128:运动项目:like:*", "intensity:S32:强度",
        "duration:S64:时长", "frequency:S64:频次", "remindTime:S64:提醒时间(HH:mm,逗号分隔)", "status:S1:生效状态(0生效 1失效):eq"]),
    ("FuPlanDiet", "fu_plan_diet", "饮食方案", "planDiet", [
        "projectId:L:项目ID:eq:*", "groupId:L:项目组别ID:eq:*", "dictId:L:饮食字典ID", "dietDesc:S500:饮食说明:like:*", "mealType:S16:餐次:eq",
        "remindTime:S64:提醒时间(HH:mm,逗号分隔)", "status:S1:生效状态(0生效 1失效):eq"]),
    ("FuDoctor", "fu_doctor", "医生", "doctor", [
        "userId:L:系统用户ID:eq", "name:S64:姓名:like:*", "phone:S32:手机号:like:*", "hospital:S128:医院:like", "dept:S64:科室:like",
        "title:S64:职称", "position:S64:职务", "center:S128:中心", "avatar:S500:头像", "intro:S2000:简介", "status:S1:状态(0正常 1停用):eq"]),
    ("FuPatient", "fu_patient", "患者", "patient", [
        "userId:L:患者账号ID:eq", "name:S64:姓名:like:*", "gender:S1:性别(0男 1女 2未知):eq:*", "birthDate:D:出生日期:*",
        "phone:S32:手机号:like:*", "idCard:S64:身份证号", "diseaseInfo:S500:疾病信息:like", "height:B:身高(cm)", "weight:B:体重(kg)",
        "bmi:B:BMI", "address:S255:住址", "source:S1:来源(1医生新增 2患者注册 3导入):eq", "remark:S500:备注"]),
    ("FuPatientArchive", "fu_patient_archive", "健康档案", "patientArchive", [
        "patientId:L:患者ID:eq:*", "diagnosis:S500:疾病诊断", "diseaseCourse:S255:病程", "complication:S500:并发症", "allergy:S500:过敏史",
        "medicalHistory:S2000:既往史", "familyHistory:S1000:家族史", "smoking:S1:吸烟(0否 1是)", "drinking:S1:饮酒(0否 1是)", "extData:X:扩展数据(JSON)"]),
    ("FuPatientDoctor", "fu_patient_doctor", "患者医生绑定", "patientDoctor", [
        "patientId:L:患者ID:eq:*", "doctorId:L:医生用户ID:eq:*", "projectId:L:项目ID:eq", "groupId:L:组别ID(空为待分配):eq",
        "bindStatus:S1:绑定状态(0已绑定 1已解绑):eq", "bindTime:T:绑定时间", "source:S1:来源(1医生新增 2扫码):eq"]),
    ("FuPatientRelative", "fu_patient_relative", "就诊人", None, ["userId:L:账号用户ID", "patientId:L:患者ID", "relation:S16:关系(self/parent/child/spouse/other)"]),
    ("FuVisitRecord", "fu_visit_record", "就诊记录", "visitRecord", [
        "patientId:L:患者ID:eq:*", "visitDate:D:就诊日期:*", "hospital:S128:医院:like", "dept:S64:科室", "doctorName:S64:医生",
        "diagnosis:S500:诊断", "nextVisitDate:D:下次复诊日期", "remark:S500:备注"]),
    ("FuPatientPlan", "fu_patient_plan", "患者健康方案", "patientPlan", [
        "patientId:L:患者ID:eq", "projectId:L:项目ID:eq", "groupId:L:项目组别ID:eq", "doctorId:L:负责医生ID:eq",
        "status:S1:状态(0进行中 1已切换 2已取消):eq", "startDate:D:开始日期", "endDate:D:终止日期", "prevPlanId:L:上一个方案ID", "cancelReason:S500:取消/切换原因"]),
    ("FuFollowupTask", "fu_followup_task", "随访任务", "followupTask", [
        "patientPlanId:L:患者健康方案ID:eq", "planFollowupId:L:随访方案ID:eq", "patientId:L:患者ID:eq", "doctorId:L:负责医生ID:eq",
        "projectId:L:项目ID:eq", "groupId:L:组别ID:eq", "taskName:S128:任务名称:like", "fillMode:S1:填写方式(1医生 2患者):eq", "seqNo:I:第几次",
        "planTime:T:计划执行时间", "actualTime:T:实际执行时间", "status:S1:状态(0待执行 1已执行 2已取消):eq"]),
    ("FuTaskForm", "fu_task_form", "任务表单", None, ["taskId:L:任务ID", "formId:L:表单ID", "recordId:L:填写记录ID", "status:S1:状态(0未填 1暂存 2已提交)"]),
    ("FuRemind", "fu_remind", "提醒", "remind", [
        "patientId:L:患者ID:eq", "userId:L:接收用户ID:eq", "remindType:S16:提醒类型(followup/visit/drug/exercise/diet/education/alert):eq",
        "bizId:L:业务ID", "remindTime:T:提醒时间", "title:S128:标题", "content:S1000:内容", "sendStatus:S1:发送状态(0待发送 1已发送 2失败):eq", "sendTime:T:发送时间"]),
    ("FuAlertRule", "fu_alert_rule", "预警规则", "alertRule", [
        "projectId:L:项目ID(空为全部):eq", "formId:L:表单ID:eq", "ruleName:S128:规则名称:like:*", "varCode:S64:变量编码:eq:*",
        "operator:S8:比较符(gt/ge/lt/le/eq/ne):*", "threshold:S64:阈值:*", "level:S1:级别(1提示 2警告 3危急):eq:*", "status:S1:状态(0启用 1停用):eq"]),
    ("FuAlertRecord", "fu_alert_record", "预警记录", "alertRecord", [
        "patientId:L:患者ID:eq", "doctorId:L:医生ID:eq", "ruleId:L:规则ID:eq", "recordId:L:表单记录ID", "ruleName:S128:规则名称",
        "varCode:S64:变量编码", "value:S255:触发值", "level:S1:级别(1提示 2警告 3危急):eq", "handleStatus:S1:处理状态(0待处理 1已处理 2忽略):eq",
        "handlerId:L:处理人", "handleTime:T:处理时间", "handleNote:S500:处理意见"]),
    ("FuWxAccount", "fu_wx_account", "微信账号", None, [
        "appid:S64:小程序appid", "openid:S128:openid", "unionid:S128:unionid", "userId:L:系统用户ID", "accountType:S16:账号类型(doctor/patient)"]),
]


def parse(f):
    p = f.split(":")
    name, t, comment = p[0], p[1], p[2]
    q = next((x for x in p[3:] if x in ("eq", "like")), "")
    req = "*" in p[3:]
    if t == "X":
        jt, st = "String", "text"
    elif t[0] == "S" and len(t) > 1:
        jt, st = "String", ("varchar(%s)" % t[1:]) if t[1:] != "1" else "char(1)"
    else:
        jt, st = TYPES[t], SQLT[t]
    return dict(name=name, jt=jt, st=st, comment=comment, q=q, req=req, cap=name[0].upper() + name[1:])


def col(n):
    return "".join("_" + c.lower() if c.isupper() else c for c in n)


def imports_for(fields):
    s = set()
    for f in fields:
        if f["jt"] == "LocalDate": s.add("java.time.LocalDate")
        if f["jt"] == "LocalDateTime": s.add("java.time.LocalDateTime")
        if f["jt"] == "BigDecimal": s.add("java.math.BigDecimal")
    return s


def write(path, txt):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    if os.path.exists(path) and "--force" not in sys.argv:
        return
    with open(path, "w") as fh:
        fh.write(txt)


def jimports(lst):
    return "\n".join("import %s;" % i for i in sorted(lst))


def gen(cls, table, cn, biz, raw):
    fields = [parse(x) for x in raw]
    ext = imports_for(fields)
    var = cls[2].lower() + cls[3:]  # FuProject -> project
    # ---------- entity
    body = "".join("""
    /**
     * %s
     */
    private %s %s;
""" % (f["comment"], f["jt"], f["name"]) for f in fields)
    write(f"{BASE}/domain/{cls}.java", f"""package {PKG}.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
{jimports(ext)}

/**
 * {cn}对象 {table}
 *
 * @author followup
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {cls} extends BaseEntity {{

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
{body}
    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}}
""")
    # ---------- bo
    bb = []
    for f in fields:
        ann = ""
        if f["req"]:
            a = "NotBlank" if f["jt"] == "String" else "NotNull"
            ann = f'    @{a}(message = "{f["comment"].split("(")[0]}不能为空", groups = {{AddGroup.class, EditGroup.class}})\n'
        bb.append("""
    /**
     * %s
     */
%s    private %s %s;
""" % (f["comment"], ann, f["jt"], f["name"]))
    write(f"{BASE}/domain/bo/{cls}Bo.java", f"""package {PKG}.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import {PKG}.domain.{cls};

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
{jimports(ext)}

/**
 * {cn}业务对象 {table}
 *
 * @author followup
 */
@Data
@AutoMapper(target = {cls}.class, reverseConvertGenerate = false)
public class {cls}Bo implements Serializable {{

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = {{EditGroup.class}})
    private Long id;
{"".join(bb)}
    /**
     * 请求参数（beginCreateTime/endCreateTime 等）
     */
    private Map<String, Object> params = new HashMap<>();

}}
""")
    # ---------- vo
    vb = "".join("""
    /**
     * %s
     */
    @ExcelProperty(value = "%s")
    private %s %s;
""" % (f["comment"], f["comment"].split("(")[0], f["jt"], f["name"]) for f in fields if f["st"] != "text")
    vb += "".join("""
    /**
     * %s
     */
    private %s %s;
""" % (f["comment"], f["jt"], f["name"]) for f in fields if f["st"] == "text")
    write(f"{BASE}/domain/vo/{cls}Vo.java", f"""package {PKG}.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import {PKG}.domain.{cls};

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
{jimports(ext - {"java.time.LocalDateTime"})}

/**
 * {cn}视图对象 {table}
 *
 * @author followup
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = {cls}.class)
public class {cls}Vo implements Serializable {{

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;
{vb}
    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}}
""")
    # ---------- mapper
    write(f"{BASE}/mapper/{cls}Mapper.java", f"""package {PKG}.mapper;

import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import {PKG}.domain.{cls};
import {PKG}.domain.vo.{cls}Vo;

/**
 * {cn}Mapper接口
 *
 * @author followup
 */
public interface {cls}Mapper extends BaseMapperPlus<{cls}, {cls}Vo> {{

}}
""")
    # SQL
    cols = ["    id                bigint(20)      not null                   comment '主键'"]
    for f in fields:
        d = " default '0'" if f["st"] == "char(1)" else " default null"
        cols.append("    %-17s %-15s%s comment '%s'" % (col(f["name"]), f["st"], d, f["comment"]))
    cols += ["    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）'",
             "    create_dept       bigint(20)      default null               comment '创建部门'",
             "    create_by         bigint(20)      default null               comment '创建者'",
             "    create_time       datetime                                   comment '创建时间'",
             "    update_by         bigint(20)      default null               comment '更新者'",
             "    update_time       datetime                                   comment '更新时间'",
             "    primary key (id)"]
    SQL.append(f"-- ----------------------------\n-- {cn}表\n-- ----------------------------\ndrop table if exists {table};\ncreate table {table} (\n" + ",\n".join(cols) + f"\n) engine=innodb comment = '{cn}表';\n")
    if not biz:
        return
    # ---------- service
    write(f"{BASE}/service/I{cls}Service.java", f"""package {PKG}.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import {PKG}.domain.bo.{cls}Bo;
import {PKG}.domain.vo.{cls}Vo;

import java.util.Collection;
import java.util.List;

/**
 * {cn}Service接口
 *
 * @author followup
 */
public interface I{cls}Service {{

    /**
     * 查询{cn}
     *
     * @param id 主键
     * @return {cn}
     */
    {cls}Vo queryById(Long id);

    /**
     * 分页查询{cn}列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return {cn}分页列表
     */
    PageResult<{cls}Vo> queryPageList({cls}Bo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的{cn}列表
     *
     * @param bo 查询条件
     * @return {cn}列表
     */
    List<{cls}Vo> queryList({cls}Bo bo);

    /**
     * 新增{cn}
     *
     * @param bo {cn}
     * @return 是否新增成功
     */
    Boolean insertByBo({cls}Bo bo);

    /**
     * 修改{cn}
     *
     * @param bo {cn}
     * @return 是否修改成功
     */
    Boolean updateByBo({cls}Bo bo);

    /**
     * 校验并批量删除{cn}信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}}
""")
    conds = []
    for f in fields:
        if f["q"] == "like":
            conds.append(f"            .likeIfText({cls}::get{f['cap']}, bo.get{f['cap']}())")
        elif f["q"] == "eq":
            m = "eqIfText" if f["jt"] == "String" else "eqIfPresent"
            conds.append(f"            .{m}({cls}::get{f['cap']}, bo.get{f['cap']}())")
    conds.append(f"            .betweenParams({cls}::getCreateTime, params, \"beginCreateTime\", \"endCreateTime\")")
    conds.append(f"            .orderByDesc({cls}::getCreateTime)")
    mv = var + "Mapper"
    write(f"{BASE}/service/impl/{cls}ServiceImpl.java", f"""package {PKG}.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import {PKG}.domain.{cls};
import {PKG}.domain.bo.{cls}Bo;
import {PKG}.domain.vo.{cls}Vo;
import {PKG}.mapper.{cls}Mapper;
import {PKG}.service.I{cls}Service;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * {cn}Service业务层处理
 *
 * @author followup
 */
@RequiredArgsConstructor
@Service
public class {cls}ServiceImpl implements I{cls}Service {{

    private final {cls}Mapper {mv};

    /**
     * 查询{cn}
     *
     * @param id 主键
     * @return {cn}
     */
    @Override
    public {cls}Vo queryById(Long id) {{
        return {mv}.selectVoById(id);
    }}

    /**
     * 分页查询{cn}列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return {cn}分页列表
     */
    @Override
    public PageResult<{cls}Vo> queryPageList({cls}Bo bo, PageQuery pageQuery) {{
        LambdaQueryWrapper<{cls}> lqw = buildQueryWrapper(bo);
        Page<{cls}Vo> result = {mv}.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }}

    /**
     * 查询符合条件的{cn}列表
     *
     * @param bo 查询条件
     * @return {cn}列表
     */
    @Override
    public List<{cls}Vo> queryList({cls}Bo bo) {{
        return {mv}.selectVoList(buildQueryWrapper(bo));
    }}

    private LambdaQueryWrapper<{cls}> buildQueryWrapper({cls}Bo bo) {{
        Map<String, Object> params = bo.getParams();
        return QueryBuilder.lambda({cls}.class)
{chr(10).join(conds)}
            .build();
    }}

    /**
     * 新增{cn}
     *
     * @param bo {cn}
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo({cls}Bo bo) {{
        {cls} add = MapstructUtils.convert(bo, {cls}.class);
        validEntityBeforeSave(add);
        boolean flag = {mv}.insert(add) > 0;
        if (flag) {{
            bo.setId(add.getId());
        }}
        return flag;
    }}

    /**
     * 修改{cn}
     *
     * @param bo {cn}
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo({cls}Bo bo) {{
        {cls} update = MapstructUtils.convert(bo, {cls}.class);
        validEntityBeforeSave(update);
        return {mv}.updateById(update) > 0;
    }}

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave({cls} entity) {{
    }}

    /**
     * 校验并批量删除{cn}信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {{
        return {mv}.deleteByIds(ids) > 0;
    }}
}}
""")
    perm = "followup:" + biz
    write(f"{BASE}/controller/{cls}Controller.java", f"""package {PKG}.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import {PKG}.domain.bo.{cls}Bo;
import {PKG}.domain.vo.{cls}Vo;
import {PKG}.service.I{cls}Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * {cn}
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/{biz}")
public class {cls}Controller extends BaseController {{

    private final I{cls}Service {var}Service;

    /**
     * 查询{cn}列表
     */
    @SaCheckPermission("{perm}:list")
    @GetMapping("/list")
    public R<PageResult<{cls}Vo>> list({cls}Bo bo, PageQuery pageQuery) {{
        return R.ok({var}Service.queryPageList(bo, pageQuery));
    }}

    /**
     * 导出{cn}列表
     */
    @SaCheckPermission("{perm}:export")
    @Log(title = "{cn}", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export({cls}Bo bo, HttpServletResponse response) {{
        List<{cls}Vo> list = {var}Service.queryList(bo);
        ExcelBuilder.of(list, {cls}Vo.class).sheetName("{cn}").toResponse(response);
    }}

    /**
     * 获取{cn}详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("{perm}:query")
    @GetMapping("/{{id}}")
    public R<{cls}Vo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {{
        return R.ok({var}Service.queryById(id));
    }}

    /**
     * 新增{cn}
     */
    @SaCheckPermission("{perm}:add")
    @Log(title = "{cn}", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody {cls}Bo bo) {{
        return toAjax({var}Service.insertByBo(bo));
    }}

    /**
     * 修改{cn}
     */
    @SaCheckPermission("{perm}:edit")
    @Log(title = "{cn}", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody {cls}Bo bo) {{
        return toAjax({var}Service.updateByBo(bo));
    }}

    /**
     * 删除{cn}
     *
     * @param ids 主键串
     */
    @SaCheckPermission("{perm}:remove")
    @Log(title = "{cn}", businessType = BusinessType.DELETE)
    @DeleteMapping("/{{ids}}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable("ids") Long[] ids) {{
        return toAjax({var}Service.deleteWithValidByIds(List.of(ids), true));
    }}
}}
""")
    MENUS.append((cls, cn, biz))


EXTRA_SQL = r"""
-- ----------------------------
-- 索引与唯一约束
-- ----------------------------
alter table fu_project add unique index uk_project_code (project_code, del_flag);
alter table fu_project_member add index idx_member_project (project_id, member_type, user_id);
alter table fu_project_group add index idx_group_project (project_id);
alter table fu_form add index idx_form_project (project_id, source_form_id);
alter table fu_form_variable add index idx_var_form (form_id, var_code);
alter table fu_form_record add index idx_record_patient (patient_id, form_id), add index idx_record_task (task_id);
alter table fu_form_record_value add index idx_value_record (record_id), add index idx_value_patient (patient_id, var_code);
alter table fu_plan_followup add index idx_plan_followup_group (group_id);
alter table fu_plan_followup_form add index idx_pff_plan (plan_id);
alter table fu_plan_education add index idx_plan_edu_group (group_id);
alter table fu_plan_drug add index idx_plan_drug_group (group_id);
alter table fu_plan_exercise add index idx_plan_ex_group (group_id);
alter table fu_plan_diet add index idx_plan_diet_group (group_id);
alter table fu_doctor add index idx_doctor_user (user_id), add index idx_doctor_phone (phone);
alter table fu_patient add index idx_patient_user (user_id), add index idx_patient_name_phone (name, phone), add index idx_patient_id_card (id_card);
alter table fu_patient_archive add index idx_archive_patient (patient_id);
alter table fu_patient_doctor add index idx_pd_doctor (doctor_id, bind_status, group_id), add index idx_pd_patient (patient_id);
alter table fu_patient_relative add index idx_relative_user (user_id);
alter table fu_visit_record add index idx_visit_patient (patient_id), add index idx_visit_next (next_visit_date);
alter table fu_patient_plan add index idx_pp_patient (patient_id, status), add index idx_pp_doctor (doctor_id, status);
alter table fu_followup_task add index idx_task_doctor (doctor_id, status, plan_time), add index idx_task_patient (patient_id, plan_time), add index idx_task_plan (patient_plan_id, plan_followup_id);
alter table fu_task_form add index idx_tf_task (task_id);
alter table fu_remind add index idx_remind_send (send_status, remind_time), add index idx_remind_patient (patient_id, remind_type, biz_id);
alter table fu_alert_record add index idx_alert_doctor (doctor_id, handle_status);
alter table fu_wx_account add unique index uk_wx_openid (appid, openid, account_type, del_flag);

-- ----------------------------
-- 额外菜单与按钮权限
-- ----------------------------
insert into sys_menu values(3100, '工作台', 3000, 0, 'dashboard', 'followup/dashboard/index', '', 'N', 'Y', 'C', '0', '0', 'followup:stats:dashboard', 'dashboard', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访工作台');
insert into sys_menu values(31001, '平台概览', 3100, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:stats:overview', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3101, '任务日历', 3000, 30, 'calendar', 'followup/calendar/index', '', 'N', 'Y', 'C', '0', '0', 'followup:followupTask:list', 'date', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '任务日历');
insert into sys_menu values(3102, '数据治理', 3000, 31, 'govern', 'followup/govern/index', '', 'N', 'Y', 'C', '0', '0', 'followup:govern:import', 'upload', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '历史数据导入与科研导出');
insert into sys_menu values(31021, '科研数据导出', 3102, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:govern:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(31022, '变量明细导入', 3102, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:import', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(31023, '文章审核', 3102, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:audit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');

-- ----------------------------
-- 角色：随访运营、医生（权限按需在后台调整）
-- ----------------------------
insert into sys_role values(30, '随访运营', 'followup_operator', 30, '1', 1, 1, '0', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访平台运营人员');
insert into sys_role values(31, '随访医生', 'followup_doctor', 31, '1', 1, 1, '0', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '医生 PC 端，数据范围由业务层限定为本人患者');
insert into sys_role_menu select 30, menu_id from sys_menu where menu_id = 3000 or parent_id = 3000 or perms like 'followup:%';
insert into sys_role_menu select 31, menu_id from sys_menu where perms in ('followup:stats:dashboard')
    or perms like 'followup:patient:%' or perms like 'followup:patientArchive:%' or perms like 'followup:patientPlan:%'
    or perms like 'followup:followupTask:%' or perms like 'followup:article:%' or perms like 'followup:visitRecord:%'
    or perms like 'followup:alertRecord:%' or perms = 'followup:projectGroup:list' or perms = 'followup:planFollowup:query';
insert into sys_role_menu values (31, 3000);

-- ----------------------------
-- 字典
-- ----------------------------
insert into sys_dict_type values(300, '随访项目状态', 'fu_project_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '初始化->已发布->已关闭->已发布');
insert into sys_dict_type values(301, '随访项目类型', 'fu_project_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(302, '表单发布状态', 'fu_form_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(303, '表单变量类型', 'fu_var_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(304, '随访类型', 'fu_followup_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(305, '随访方式', 'fu_followup_mode', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(306, '方案生效状态', 'fu_effect_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(307, '健康方案状态', 'fu_plan_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(308, '随访任务状态', 'fu_task_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(309, '文章状态', 'fu_article_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '草稿->待审核->正式');
insert into sys_dict_type values(310, '预警级别', 'fu_alert_level', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(311, '预警处理状态', 'fu_alert_handle', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(312, '提醒类型', 'fu_remind_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(313, '项目人员类型', 'fu_member_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(314, '餐次', 'fu_meal_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
"""

DICT_DATA = [
    ("fu_project_status", [("初始化", "0", "info"), ("已发布", "1", "success"), ("已关闭", "2", "danger")]),
    ("fu_project_type", [("临床研究", "1", "primary"), ("专病随访", "2", "success"), ("真实世界研究", "3", "warning")]),
    ("fu_form_status", [("草稿", "0", "info"), ("已发布", "1", "success")]),
    ("fu_var_type", [("单行文本", "text", ""), ("多行文本", "textarea", ""), ("数值", "number", ""), ("单选", "radio", ""),
                     ("多选", "checkbox", ""), ("下拉", "select", ""), ("日期", "date", ""), ("日期时间", "datetime", ""), ("附件", "file", "")]),
    ("fu_followup_type", [("单次随访", "1", "primary"), ("周期随访", "2", "success")]),
    ("fu_followup_mode", [("医生填写", "1", "primary"), ("患者填写", "2", "success")]),
    ("fu_effect_status", [("生效", "0", "success"), ("失效", "1", "info")]),
    ("fu_plan_status", [("进行中", "0", "success"), ("已切换", "1", "warning"), ("已取消", "2", "info")]),
    ("fu_task_status", [("待执行", "0", "warning"), ("已执行", "1", "success"), ("已取消", "2", "info")]),
    ("fu_article_status", [("草稿", "0", "info"), ("待审核", "1", "warning"), ("正式", "2", "success"), ("驳回", "3", "danger")]),
    ("fu_alert_level", [("提示", "1", "info"), ("警告", "2", "warning"), ("危急", "3", "danger")]),
    ("fu_alert_handle", [("待处理", "0", "warning"), ("已处理", "1", "success"), ("忽略", "2", "info")]),
    ("fu_remind_type", [("随访", "followup", ""), ("复诊", "visit", ""), ("用药", "drug", ""), ("运动", "exercise", ""),
                        ("饮食", "diet", ""), ("宣教", "education", ""), ("预警", "alert", "")]),
    ("fu_member_type", [("企业人员", "1", "primary"), ("医生", "2", "success")]),
    ("fu_meal_type", [("早餐", "breakfast", ""), ("午餐", "lunch", ""), ("晚餐", "dinner", ""), ("加餐", "snack", "")]),
]


def extra_sql():
    lines = [EXTRA_SQL]
    code = 3000
    for dtype, items in DICT_DATA:
        for i, (label, value, cls) in enumerate(items):
            lines.append(f"insert into sys_dict_data values({code}, {i + 1}, '{label}', '{value}', '{dtype}', '', '{cls}', '{'Y' if i == 0 else 'N'}', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');")
            code += 1
    return "\n".join(lines) + "\n"

SQL, MENUS = [], []
for s in SPECS:
    gen(*s)

# 菜单 SQL
menu = ["-- ----------------------------\n-- 随访平台菜单（一级目录 id 3000）\n-- ----------------------------",
        "insert into sys_menu values(3000, '随访平台', 0, 6, 'followup', null, '', 'N', 'Y', 'M', '0', '0', '', 'monitor', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '智能患者随访平台');"]
mid = 3001
for cls, cn, biz in MENUS:
    comp = "followup/%s/index" % biz
    menu.append(f"insert into sys_menu values({mid}, '{cn}', 3000, {len(menu)}, '{biz}', '{comp}', '', 'N', 'Y', 'C', '0', '0', 'followup:{biz}:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '{cn}菜单');")
    bid = mid * 10
    for i, (a, n) in enumerate([("query", "查询"), ("add", "新增"), ("edit", "修改"), ("remove", "删除"), ("export", "导出")]):
        menu.append(f"insert into sys_menu values({bid + i}, '{cn}{n}', {mid}, {i + 1}, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:{biz}:{a}', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');")
    mid += 1

os.makedirs(os.path.join(ROOT, "script/sql"), exist_ok=True)
with open(os.path.join(ROOT, "script/sql/ry_followup.sql"), "w") as fh:
    fh.write("-- 智能患者随访平台 建表与初始化脚本（MySQL）\n\n" + "\n".join(SQL) + "\n" + "\n".join(menu) + "\n" + extra_sql())
print("generated", len(SPECS), "entities,", len(MENUS), "controllers")
