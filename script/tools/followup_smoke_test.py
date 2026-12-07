#!/usr/bin/env python3
"""可重复执行：每次运行使用时间后缀生成独立数据，患者端使用新建的独立账号。

随访平台接口冒烟测试（端到端走通 运营建项目 -> 建表单 -> 配方案 -> 分配 -> 生成任务 -> 填写 -> 预警 -> 切换）。

用法：先启动后端（建议关闭验证码与接口加密：--captcha.enable=false --api-decrypt.enabled=false），然后
    python3 script/tools/followup_smoke_test.py [http://localhost:8080] [clientId]
"""
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
CLIENT_ID = sys.argv[2] if len(sys.argv) > 2 else "e5cd7e4891bf95d1d19206ce24a7b32e"
TOKEN = None
SUFFIX = str(int(time.time()))[-6:]


def call(method, path, body=None, expect_ok=True):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + urllib.parse.quote(path, safe="/?=&"), data=data, method=method)
    req.add_header("Content-Type", "application/json;charset=utf-8")
    req.add_header("clientid", CLIENT_ID)
    if TOKEN:
        req.add_header("Authorization", "Bearer " + TOKEN)
    try:
        with urllib.request.urlopen(req) as resp:
            raw = resp.read().decode()
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
    res = json.loads(raw) if raw.startswith("{") else raw
    if expect_ok and isinstance(res, dict) and res.get("code") != 200:
        raise SystemExit(f"FAIL {method} {path}: {res}")
    return res


def rows(res):
    return res["data"]["rows"]


step = 0


def ok(msg):
    global step
    step += 1
    print(f"[{step:02d}] OK  {msg}")


# 1. 登录
res = call("POST", "/auth/login", {"clientId": CLIENT_ID, "grantType": "password", "username": "admin", "password": "admin123"})
TOKEN = res["data"]["access_token"]
ADMIN = call("GET", "/system/user/getInfo")["data"]["user"]["userId"]
ok("admin 登录")

# 2. 合作企业、项目
call("POST", "/followup/company", {"name": "测试药企" + SUFFIX, "contactName": "张三", "contactPhone": "13800000000"})
company = rows(call("GET", f"/followup/company/list?name=测试药企{SUFFIX}"))[0]
call("POST", "/followup/project", {"projectCode": "PDPN" + SUFFIX, "projectName": "痛性糖尿病周围神经病变" + SUFFIX,
                                   "companyId": company["id"], "projectType": "2", "diseaseCode": "PDPN", "intro": "<p>项目介绍</p>"})
project = rows(call("GET", f"/followup/project/list?projectCode=PDPN{SUFFIX}"))[0]
assert project["status"] == "0"
dup = call("POST", "/followup/project", {"projectCode": "PDPN" + SUFFIX, "projectName": "x", "companyId": company["id"],
                                         "projectType": "2"}, expect_ok=False)
assert dup["code"] != 200, dup
ok("合作企业、项目新增，项目代码唯一校验")

# 3. 平台表单库：表单 + 变量 + 发布
call("POST", "/followup/form", {"formName": "疼痛评估" + SUFFIX, "formCode": "PAIN", "tags": "疼痛"})
form = rows(call("GET", f"/followup/form/list?formName=疼痛评估{SUFFIX}"))[0]
call("POST", "/followup/formVariable", {"formId": form["id"], "varCode": "VAS", "varName": "VAS评分", "varType": "number",
                                        "required": "1", "minValue": 0, "maxValue": 10, "orderNum": 1})
call("POST", "/followup/formVariable", {"formId": form["id"], "varCode": "SLEEP", "varName": "睡眠影响", "varType": "radio",
                                        "options": "[\"无\",\"轻度\",\"重度\"]", "orderNum": 2})
call("PUT", f"/followup/form/publish/{form['id']}")
locked = call("POST", "/followup/formVariable", {"formId": form["id"], "varCode": "X", "varName": "x", "varType": "text"}, expect_ok=False)
assert locked["code"] != 200
ok("平台表单建变量、发布，发布后变量锁定")

# 4. 项目表单库：批量添加 + 发布
cands = call("GET", f"/followup/form/libraryCandidates?projectId={project['id']}")["data"]
assert any(c["id"] == form["id"] and not c["selected"] for c in cands)
assert call("POST", "/followup/form/copyToProject", {"projectId": project["id"], "ids": [form["id"]]})["data"] == 1
time.sleep(5.5)  # 防重复提交间隔
assert call("POST", "/followup/form/copyToProject", {"projectId": project["id"], "ids": [form["id"]]})["data"] == 0
pform = rows(call("GET", f"/followup/form/list?projectId={project['id']}"))[0]
assert len(call("GET", f"/followup/formVariable/all/{pform['id']}")["data"]) == 2
call("PUT", f"/followup/form/publish/{pform['id']}")
ok("CRF 批量添加到项目（变量转抄、已选不可再选）并发布")

# 5. 组别、随访方案、收集表单、用药字典批量添加、预警规则
call("POST", "/followup/projectGroup", {"projectId": project["id"], "groupName": "轻度组", "orderNum": 2, "autoAssignRule": "#age < 60"})
call("POST", "/followup/projectGroup", {"projectId": project["id"], "groupName": "重度组", "orderNum": 1, "autoAssignRule": "#age >= 60"})
groups = {g["groupName"]: g for g in rows(call("GET", f"/followup/projectGroup/list?projectId={project['id']}"))}
mild, severe = groups["轻度组"], groups["重度组"]
bad = call("POST", "/followup/planFollowup", {"projectId": project["id"], "groupId": mild["id"], "planName": "x", "followupType": "2",
                                              "followupMode": "2"}, expect_ok=False)
assert bad["code"] != 200  # 周期随访必须设置周期
for g in (mild, severe):
    call("POST", "/followup/planFollowup", {"projectId": project["id"], "groupId": g["id"], "planName": "疼痛周随访",
                                           "followupType": "2", "followupMode": "2", "startOffsetDays": 0, "periodDays": 7, "times": 4,
                                           "remindBeforeDays": 1})
    plan = rows(call("GET", f"/followup/planFollowup/list?groupId={g['id']}"))[0]
    call("PUT", f"/followup/scheme/followupForms/{plan['id']}", [pform["id"]])
call("POST", "/followup/dictDrug", {"drugName": "普瑞巴林" + SUFFIX, "dosage": "75mg", "frequency": "bid"})
drug = rows(call("GET", f"/followup/dictDrug/list?drugName=普瑞巴林{SUFFIX}"))[0]
assert call("POST", "/followup/scheme/batchFromDict/drug", {"projectId": project["id"], "groupId": mild["id"], "ids": [drug["id"]]})["data"] == 1
tree = call("GET", f"/followup/scheme/tree?projectId={project['id']}")["data"]
assert len(tree) == 2 and len(tree[0]["children"]) == 5
call("POST", "/followup/alertRule", {"projectId": project["id"], "ruleName": "VAS重度疼痛", "varCode": "VAS", "operator": "ge",
                                     "threshold": "7", "level": "3"})
ok("组别（自动分组规则）、周期随访方案、收集表单、用药字典批量添加、访视树、预警规则")

# 6. 发布项目、医生、项目成员
call("PUT", f"/followup/project/changeStatus/{project['id']}/1")
illegal = call("PUT", f"/followup/project/changeStatus/{project['id']}/0", expect_ok=False)
assert illegal["code"] != 200
r = call("POST", "/followup/doctor", {"userId": ADMIN, "name": "王医生", "phone": "139" + SUFFIX + "00", "hospital": "测试医院", "dept": "内分泌科"}, expect_ok=False)
assert r["code"] == 200 or "已关联医生" in r["msg"], r  # 重复执行时管理员已是医生
mem = call("GET", f"/followup/projectMember/candidates?projectId={project['id']}&type=2")["data"]
assert any(c["id"] == ADMIN for c in mem)
call("POST", "/followup/projectMember/batch", {"projectId": project["id"], "type": "2", "ids": [ADMIN]})
time.sleep(5.5)
assert call("POST", "/followup/projectMember/batch", {"projectId": project["id"], "type": "2", "ids": [ADMIN]})["data"] == 0
ok("项目发布（非法流转被拒）、医生入驻、批量添加项目医生（去重）")

# 7. 患者 + 档案 + 去重
call("POST", "/followup/patient", {"name": "李四" + SUFFIX, "gender": "0", "birthDate": "1950-03-01", "phone": "137" + SUFFIX + "11",
                                   "height": 170, "weight": 68})
patient = rows(call("GET", f"/followup/patient/list?name=李四{SUFFIX}"))[0]
assert patient["bmi"] is not None
dup = call("POST", "/followup/patient", {"name": "李四" + SUFFIX, "gender": "0", "birthDate": "1950-03-01", "phone": "137" + SUFFIX + "11"},
           expect_ok=False)
assert dup["code"] != 200
call("PUT", "/followup/patientArchive/patient", {"patientId": patient["id"], "diagnosis": "2型糖尿病周围神经病变", "diseaseCourse": "5年"})
ok("新增患者（BMI 自动计算、姓名+手机号去重）、健康档案")

# 8. 自动分组 + 分配健康方案 -> 自动生成随访任务
sug = call("GET", f"/followup/patientPlan/suggestGroup?patientId={patient['id']}&projectId={project['id']}")["data"]
assert sug["id"] == severe["id"], sug
plan_id = call("POST", "/followup/patientPlan/assign", {"patientId": patient["id"], "projectId": project["id"], "auto": True, "doctorId": ADMIN})["data"]
tasks = rows(call("GET", f"/followup/followupTask/list?patientId={patient['id']}&pageSize=50"))
assert len(tasks) == 4, len(tasks)
assert tasks[-1]["displayStatus"] == "todo"
again = call("POST", "/followup/patientPlan/assign", {"patientId": patient["id"], "groupId": mild["id"], "doctorId": ADMIN}, expect_ok=False)
assert again["code"] != 200
ok("按规则自动分组到重度组、分配方案后自动生成 4 次周期随访任务、重复分配被拒")

# 9. 填写表单：校验 -> 提交 -> 任务完成 -> 预警
first = sorted(tasks, key=lambda t: t["planTime"])[0]
detail = call("GET", f"/followup/taskFill/{first['id']}")["data"]
assert detail["forms"][0]["form"]["id"] == pform["id"]
bad = call("POST", "/followup/taskFill/save", {"taskId": first["id"], "formId": pform["id"], "data": {"VAS": 11}, "submit": True},
           expect_ok=False)
assert bad["code"] != 200 and "10" in bad["msg"], bad
call("POST", "/followup/taskFill/save", {"taskId": first["id"], "formId": pform["id"], "data": {"VAS": 6}, "submit": False})
call("POST", "/followup/taskFill/save", {"taskId": first["id"], "formId": pform["id"], "data": {"VAS": 8, "SLEEP": "重度"}, "submit": True})
done = call("GET", f"/followup/followupTask/{first['id']}")["data"]
assert done["status"] == "1" and done["actualTime"], done
time.sleep(2)
alerts = rows(call("GET", f"/followup/alertRecord/list?patientId={patient['id']}"))
assert alerts and alerts[0]["level"] == "3", alerts
call("PUT", f"/followup/alertRecord/handle/{alerts[0]['id']}?handleStatus=1&note=已电话随访")
ok("表单校验（越界拒绝）、暂存、提交后任务自动完成、VAS≥7 触发危急预警并处理")

# 10. 日历、多标签、统计、摘要、导出
from datetime import date, timedelta
cal = call("GET", f"/followup/followupTask/calendar?start={date.today()}&end={date.today() + timedelta(days=30)}&patientId={patient['id']}")["data"]
assert any(c["displayStatus"] == "done" for c in cal) and all("-" in c["title"] for c in cal)
call("GET", "/followup/followupTask/tabCount")
call("GET", "/followup/patient/tabCount")
dash = call("GET", "/followup/stats/dashboard")["data"]
assert dash["patientCount"] >= 1
call("GET", "/followup/stats/overview")
summary = call("GET", f"/followup/govern/summary/{patient['id']}")["data"]
assert summary["items"][0]["varCode"] == "VAS"
stats = call("GET", f"/followup/taskFill/stats/{patient['id']}")["data"]
assert stats["followupCount"] == 1
ok("任务日历（已完成按实际时间）、多标签计数、工作台统计、随访摘要、患者随访统计")

# 11. 切换方案 -> 未执行任务取消并重新生成；取消方案
new_plan = call("PUT", f"/followup/patientPlan/switch/{plan_id}", {"groupId": mild["id"], "reason": "病情好转"})["data"]
old_tasks = rows(call("GET", f"/followup/followupTask/list?patientPlanId={plan_id}&pageSize=50"))
assert sorted(t["status"] for t in old_tasks) == ["1", "2", "2", "2"], [t["status"] for t in old_tasks]
assert len(rows(call("GET", f"/followup/followupTask/list?patientPlanId={new_plan}&pageSize=50"))) == 4
hist = call("GET", f"/followup/patientPlan/list?patientId={patient['id']}")
assert {p["status"] for p in rows(hist)} == {"0", "1"}
call("PUT", f"/followup/patientPlan/cancel/{new_plan}?reason=退出研究")
ok("切换方案（原方案未执行任务取消、新方案重新生成）、方案记录、取消方案")

# 12. 文章审核流
call("POST", "/followup/article", {"title": "糖尿病足护理" + SUFFIX, "content": "<p>内容</p>", "diseaseTags": "PDPN"})
art = rows(call("GET", f"/followup/article/list?title=糖尿病足护理{SUFFIX}"))[0]
call("PUT", f"/followup/article/submit/{art['id']}")
call("PUT", f"/followup/article/audit/{art['id']}?pass=true")
assert call("GET", f"/followup/article/{art['id']}")["data"]["status"] == "2"
ok("文章 草稿 -> 待审核 -> 正式")

# 13. 关闭项目后禁止写入
call("PUT", f"/followup/project/changeStatus/{project['id']}/2")
closed = call("POST", "/followup/projectGroup", {"projectId": project["id"], "groupName": "x"}, expect_ok=False)
assert closed["code"] != 200 and "已关闭" in closed["msg"], closed
call("PUT", f"/followup/project/changeStatus/{project['id']}/1")
ok("项目关闭后写入被拒，重新发布")

# 14. 定时任务手动触发
call("POST", "/followup/job/rolling")
call("POST", "/followup/job/dailyRemind")
call("POST", "/followup/job/dispatch")
ok("滚动生成、每日提醒、提醒发送")

# 15. 医生移动端（admin 已入驻为医生）
prof = call("GET", "/app/doctor/profile")["data"]
assert prof and prof["name"] == "王医生"
call("PUT", "/app/doctor/profile", {"name": "改名", "phone": "100", "gender": "0", "title": "主任医师", "hospital": "测试医院"})
prof = call("GET", "/app/doctor/profile")["data"]
assert prof["name"] == "王医生" and prof["title"] == "主任医师"
assert any(p["id"] == project["id"] for p in call("GET", "/app/doctor/projects")["data"])
qr = call("GET", f"/app/doctor/qrcode?projectId={project['id']}")["data"]
assert len(qr["scene"]) <= 32
call("GET", "/app/doctor/todo")
call("GET", "/app/doctor/stats")
pid2 = call("POST", f"/app/doctor/patients?projectId={project['id']}", {"name": "赵六" + SUFFIX, "gender": "1",
            "birthDate": "1980-01-01", "phone": "136" + SUFFIX + "22"})["data"]
d = call("GET", f"/app/doctor/patients/{pid2}")["data"]
assert d["patient"]["name"] == "赵六" + SUFFIX
plan2 = call("POST", f"/app/doctor/patients/{pid2}/plan", {"projectId": project["id"], "auto": True})["data"]
assert len(rows(call("GET", f"/app/doctor/patients/{pid2}/tasks"))) == 4
call("GET", f"/app/doctor/patients/{pid2}/plans")
call("GET", f"/app/doctor/patients/{pid2}/records")
call("POST", f"/app/doctor/patients/{pid2}/visits", {"visitDate": str(date.today()), "hospital": "测试医院",
     "nextVisitDate": str(date.today() + timedelta(days=3))})
ok("医生端：入驻信息（姓名手机号不可改）、项目、二维码 scene≤32、待办、新建患者自动绑定、自动分组分配、就诊记录")

# 16. 患者移动端：注册认领医生建的患者 -> 扫码绑定 -> 首页 -> 填写任务（使用新建的独立账号，保证可重复执行）
pt_user = "pt" + SUFFIX
call("POST", "/system/user", {"userName": pt_user, "nickName": "患者" + SUFFIX, "password": "Pt@" + SUFFIX, "status": "0"})
ADMIN_TOKEN = TOKEN
TOKEN = call("POST", "/auth/login", {"clientId": CLIENT_ID, "grantType": "password", "username": pt_user,
                                     "password": "Pt@" + SUFFIX})["data"]["access_token"]
reg = call("POST", "/app/patient/register", {"name": "赵六" + SUFFIX, "gender": "1", "birthDate": "1980-01-01",
                                            "phone": "136" + SUFFIX + "22"})["data"]
assert reg["patient"]["id"] == pid2
pv = call("GET", f"/app/patient/bind/preview?scene={qr['scene']}")["data"]
assert pv["doctor"]["name"] == "王医生" and pv["bound"] is True
assert call("POST", f"/app/patient/bind?scene={qr['scene']}&projectId={project['id']}")["data"]["status"] == "bound"
# 篡改签名末位（确保与原字符不同，否则偶发命中原值）
tampered = call("GET", "/app/patient/bind/preview?scene=" + qr["scene"][:-1] + ("1" if qr["scene"][-1] == "0" else "0"), expect_ok=False)
assert tampered["code"] != 200
home = call("GET", "/app/patient/home")["data"]
assert home["doctors"] and home["visitReminds"] and home["todayTodo"]
assert home["todayTodo"][0]["displayText"].endswith("之前完成")
ptask = home["todayTodo"][0]
pd = call("GET", f"/app/patient/tasks/{ptask['id']}")["data"]
call("POST", "/app/patient/tasks/save", {"taskId": ptask["id"], "formId": pd["forms"][0]["form"]["id"], "data": {"VAS": 3}, "submit": True})
assert rows(call("GET", "/app/patient/tasks?tab=done"))[0]["displayText"] == "已完成"
other = call("GET", f"/app/patient/tasks/{first['id']}", expect_ok=False)
assert other["code"] != 200  # 不能看别人的任务
call("PUT", "/app/patient/profile", {"name": "改名", "phone": "1", "height": 160, "weight": 50})
me = call("GET", "/app/patient/profile")["data"]
assert me["name"] == "赵六" + SUFFIX and me["bmi"] is not None
rid = call("POST", "/app/patient/relatives", {"name": "赵父" + SUFFIX, "gender": "0", "birthDate": "1950-01-01",
            "phone": "135" + SUFFIX + "33", "relation": "parent"})["data"]
assert len(call("GET", "/app/patient/relatives")["data"]) == 2
call("GET", f"/app/patient/archive?patientId={rid}")
call("GET", "/app/patient/articles?tag=all")
call("GET", "/app/patient/visits")
ok("患者端：注册自动认领并回显、扫码预览/已绑定/篡改拒绝、首页、填写任务、越权拦截、姓名手机号不可改、就诊人")

# 17. 删除引用校验、名称批量解析、状态分组计数、表单逻辑表达式语法校验
TOKEN = ADMIN_TOKEN
for path, ids in [("projectGroup", mild["id"]), ("company", company["id"]), ("doctor", rows(call("GET", "/followup/doctor/list?name=王医生"))[0]["id"])]:
    r = call("DELETE", f"/followup/{path}/{ids}", expect_ok=False)
    assert r["code"] != 200, (path, r)
names = call("GET", f"/followup/ref/names?type=project&ids={project['id']},{company['id']}")["data"]
assert names == {str(project["id"]): project["projectName"]}, names
assert call("GET", f"/followup/ref/names?type=doctor&ids={ADMIN}")["data"][str(ADMIN)] == "王医生"
sc = call("GET", "/followup/project/statusCount")["data"]
assert sc["all"] == sc["0"] + sc["1"] + sc["2"] and sc["1"] >= 1, sc
call("POST", "/followup/form", {"formName": "逻辑表" + SUFFIX, "formCode": "L" + SUFFIX})
lform = rows(call("GET", f"/followup/form/list?formName=逻辑表{SUFFIX}"))[0]
bad = call("POST", "/followup/formVariable", {"formId": lform["id"], "varCode": "bmi", "varName": "BMI", "varType": "number",
                                             "formula": "#w / ((#h"}, expect_ok=False)
assert bad["code"] != 200 and "公式" in bad["msg"], bad
call("POST", "/followup/formVariable", {"formId": lform["id"], "varCode": "bmi", "varName": "BMI", "varType": "number",
                                       "formula": "#w / ((#h / 100) ^ 2)", "showIf": "#h != null"})
ok("删除引用校验、名称批量解析、状态分组计数、公式/显示条件语法校验")

print(f"\n全部 {step} 组检查通过")
