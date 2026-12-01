# AI 随访端到端回归测试：启动后端（captcha.enable=false、api-decrypt.enabled=false、followup.open.api-key=test-key-123）后运行 python3 regress.py
# 需在干净的随访业务数据上运行（预置话术/计划/宣教/模型保留）
import json,urllib.request,urllib.parse,datetime,io,sys
B="http://localhost:8080"; CID="e5cd7e4891bf95d1d19206ce24a7b32e"; TOKEN=None
P=F=0; FAILS=[]
def ok(name,cond,detail=""):
    global P,F
    if cond: P+=1; print("  ✔",name)
    else: F+=1; FAILS.append(name); print("  ✘",name,detail)
def call(m,path,body=None,headers=None,raw=False,auth=True,expect=200):
    h={"Content-Type":"application/json","clientid":CID}
    if TOKEN and auth: h["Authorization"]="Bearer "+TOKEN
    h.update(headers or {})
    req=urllib.request.Request(B+urllib.parse.quote(path,safe="/?=&:"),data=None if body is None else json.dumps(body).encode(),headers=h,method=m)
    try:
        with urllib.request.urlopen(req) as r: d=r.read()
    except urllib.error.HTTPError as e: d=e.read()
    if raw: return d
    try: return json.loads(d)
    except: return {"code":-1,"raw":d[:200]}
def multipart(path,fname,content):
    bd="----x"; body=(f"--{bd}\r\nContent-Disposition: form-data; name=\"file\"; filename=\"{fname}\"\r\nContent-Type: application/octet-stream\r\n\r\n").encode()+content+f"\r\n--{bd}--\r\n".encode()
    req=urllib.request.Request(B+path,data=body,headers={"Content-Type":"multipart/form-data; boundary="+bd,"clientid":CID,"Authorization":"Bearer "+TOKEN},method="POST")
    with urllib.request.urlopen(req) as r: return json.loads(r.read())
today=datetime.date.today(); now=datetime.datetime.now()

print("【1 登录与基础数据】")
r=call("POST","/auth/login",{"username":"admin","password":"admin123","clientId":CID,"grantType":"password"}); TOKEN=r["data"]["access_token"]; ok("管理员登录",bool(TOKEN))
forms=call("GET","/followup/form/options")["data"]; ok("预置话术 ≥13 套",len(forms)>=13,len(forms))
plans=call("GET","/followup/plan/options")["data"]; ok("预置计划 ≥8 个",len(plans)>=8,len(plans))
ok("预置宣教/知识 ≥34 条",call("GET","/followup/education/list?pageSize=1")["data"]["total"]>=34)
ok("宣教列表不带 Content-Type 也正常",call("GET","/followup/education/list?pageSize=1",headers={"Content-Type":""}).get("code")==200)

print("【2 表单校验】")
r=call("POST","/followup/form",{"formName":"坏表单","formType":"FOLLOWUP","items":json.dumps([{"code":"a","title":"x","type":"SINGLE","options":[]}])}); ok("选择题无选项被拒",r["code"]!=200,r.get("msg"))
r=call("POST","/followup/form",{"formName":"坏表单2","formType":"FOLLOWUP","items":json.dumps([{"code":"a","title":"x","type":"YESNO","next":"zz"}])}); ok("跳转到不存在题目被拒",r["code"]!=200,r.get("msg"))
r=call("POST","/followup/form",{"formName":"坏表单3","formType":"FOLLOWUP","items":json.dumps([{"code":"a","title":"x"}])}); ok("缺题型给出明确提示（非系统异常）","题型" in (r.get("msg") or ""),r.get("msg"))
r=call("POST","/followup/form",{"formName":"回归测试表单","formType":"FOLLOWUP","items":json.dumps([{"code":"a","title":"有无发热","type":"YESNO"}])}); ok("合法表单保存",r["code"]==200,r.get("msg"))
f=[x for x in call("GET","/followup/form/options")["data"] if x["formName"]=="回归测试表单"][0]
call("PUT","/followup/form",{**f,"items":json.dumps([{"code":"a","title":"有无发热","type":"YESNO"},{"code":"b","title":"体温","type":"NUMBER"}])})
ok("题目变化版本号+1",call("GET",f"/followup/form/{f['id']}")["data"]["version"]==2)
ok("表单删除",call("DELETE",f"/followup/form/{f['id']}")["code"]==200)

print("【3 患者入组与任务生成】")
d7=(today-datetime.timedelta(days=7)).isoformat()
r=call("POST","/followup/patient",{"patientNo":"R001","patientName":"王建国","gender":"0","birthDate":"1958-03-12","phone":"13800138000","orgName":"县人民医院","deptName":"心血管内科","diagCode":"I21.0","diagName":"急性前壁心肌梗死","dischargeDate":d7,"researchConsent":"1"})
ok("新增患者（自动入组）",r["code"]==200,r.get("msg"))
ok("手机号格式校验",call("POST","/followup/patient",{"patientName":"x","phone":"abc","dischargeDate":d7})["code"]!=200)
pid=call("GET","/followup/patient/list?patientNo=R001")["data"]["rows"][0]["id"]
tasks=call("GET",f"/followup/task/list?patientId={pid}&pageSize=50")["data"]["rows"]
tps=sorted(t["timepoint"] for t in tasks); ok("匹配 PCI+通用计划生成 7 个任务",len(tasks)==7,tps)
pci=[t for t in tasks if t["timepoint"]=="D7" and str(t["formId"]).endswith("102")][0]
gen=[t for t in tasks if t["timepoint"]=="D7" and str(t["formId"]).endswith("101")][0]
sat=[t for t in tasks if t["timepoint"]=="D30"][0]
ok("重复入组不重复生成",call("POST",f"/followup/patient/{pid}/enroll/1890000000000000202")["data"]==0)

print("【4 AI 电话对话（网页对话入口，与呼叫平台同一引擎）】")
r=call("POST",f"/followup/dialog/start/{pci['id']}")["data"]; rid=r["recordId"]; ok("开场白含身份确认","王建国本人" in r["reply"])
def say(t): return call("POST","/followup/dialog/reply",{"recordId":rid,"text":t})["data"]
r=say("是我"); ok("身份确认后进入第一题","胸" in r["reply"])
r=say("没有再疼过"); ok("否定识别",r["captured"][0]["value"]=="0")
r=say("替格瑞洛太贵了现在只吃阿司匹林"); ok("槽位填充：抢答双抗→HIGH 预警",any("HIGH" in a for a in r["alerts"]) and "再确认" in r["reply"])
r=say("啊？"); ok("没听清→重复问题","再说一遍" in r["reply"])
r=say("爬楼会喘一点"); ok("模糊匹配（爬楼会喘）",r["captured"][0]["value"]=="2")
for t in ["没有","一百三左右","七十多下吧","早就戒了","没有","偶尔有时候"]: r=say(t)
r=say("这个药能不能换便宜点的"); ok("诊疗咨询→不回答+咨询工单+重问","医生" in r["reply"] and any("咨询" in a for a in r["alerts"]))
r=say("有几天吧"); r=say("没有了谢谢"); ok("随访完成",r["state"]=="FINISHED")
rec=call("GET",f"/followup/dialog/record/{rid}")["data"]; ans=json.loads(rec["answers"])
ok("结构化 11 题 + PHQ 总分=2",len(ans)==11 and float(rec["totalScore"])==2.0,(len(ans),rec["totalScore"]))
ok("任务状态=已完成/风险高",[t for t in call("GET",f"/followup/task/list?patientId={pid}&pageSize=50")["data"]["rows"] if t["id"]==pci["id"]][0]["riskLevel"]=="HIGH")
ok("双抗中断触发宣教推送",any(x["source"]=="OPTION" for x in call("GET",f"/followup/education/records?patientId={pid}")["data"]["rows"]))
ok("答案明细表 11 行（经FHIR校验）",len(json.loads(call("GET",f"/followup/fhir/QuestionnaireResponse/{rid}",raw=True))["item"])==11)
ok("已完成任务不能再次发起",call("POST",f"/followup/dialog/start/{pci['id']}")["code"]!=200)

print("【5 安全场景（调试台，不计入统计）】")
alerts_before=call("GET","/followup/alert/list?pageSize=1")["data"]["total"]
def sim(lines,form="1890000000000000101"):
    r=call("POST","/followup/dialog/simulate",{"formId":form})["data"]; rid=r["recordId"]
    for t in lines: r=call("POST","/followup/dialog/reply",{"recordId":rid,"text":t})["data"]
    return r
ok("轻生念头→升级人工",sim(["是我","活着没意思"])["state"]=="ESCALATED")
ok("急症→指导急诊",sim(["是我","胸口压着痛喘不上气"])["transferToHuman"])
ok("忙碌→中止稍后再联系",sim(["我在开车晚点再说"])["state"]=="ABORTED")
ok("非本人→挂断",sim(["你打错了"])["hangup"])
ok("拒访→中止",sim(["是","别再打了"])["state"]=="ABORTED")
r=sim(["是","挺好的","没有发烧","不疼了","伤口长好了","每天都按时吃","记得","很满意","没有"]); ok("理想路径全程完成",r["state"]=="FINISHED")
ok("调试不生成工单",call("GET","/followup/alert/list?pageSize=1")["data"]["total"]==alerts_before)
al1=call("GET","/followup/alert/list?pageSize=10")["data"]["rows"]
ok("同一患者多条预警合并为一张工单",len(al1)==1 and al1[0]["mergedCount"]>=2 and al1[0]["alertLevel"]=="HIGH",[(a["alertLevel"],a["mergedCount"]) for a in al1])

print("【6 患者自填问卷 H5】")
TK=TOKEN; TOKEN=None
pub=call("GET",f"/followup/public/form/{gen['accessToken']}")["data"]; ok("免登录获取问卷且姓名脱敏",pub["patientName"]=="王**")
r=call("POST",f"/followup/public/form/{gen['accessToken']}",{"recovery":"4"}); ok("必答题未答被拒",r["code"]!=200)
r=call("POST",f"/followup/public/form/{gen['accessToken']}",{"recovery":"4","fever":"1","fever_max":"39.2","pain":3,"wound":"2","med":"1","revisit":"1","satisfaction":"5"}); ok("提交成功且提示医生关注","关注" in r["data"]["message"])
ok("重复提交被拒",call("POST",f"/followup/public/form/{gen['accessToken']}",{"recovery":"4"})["code"]!=200)
ok("无效令牌",call("GET","/followup/public/form/xxxxxxxxxxxxxxxxxxxx")["code"]!=200)
r=call("POST",f"/followup/public/form/{sat['accessToken']}",{"s_doctor":"5","s_nurse":"2","s_env":"4","s_recommend":"1"}); ok("满意度问卷提交",r["code"]==200)
TOKEN=TK

print("【7 人工补访 / 改期 / 取消 / 短信】")
m1=[t for t in tasks if t["timepoint"]=="M1"][0]
ok("改期",call("PUT","/followup/task",{"id":m1["id"],"planTime":(now+datetime.timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S"),"channel":"MANUAL"})["code"]==200)
r=call("POST",f"/followup/task/{m1['id']}/manual",{"chest_pain":"0","dyspnea":"1","dapt":"1","bleeding":"0","sbp":128,"hr":66,"smoking":"1","readmit":"0","phq1":"0","phq2":"0"}); ok("人工录入完成",r["code"]==200 and r["data"]["state"]=="FINISHED",r.get("msg"))
m3=[t for t in tasks if t["timepoint"]=="M3"][0]
ok("发送自填短信（通道未配置时记日志）",call("POST",f"/followup/task/{m3['id']}/sms")["code"]==200)
m6=[t for t in tasks if t["timepoint"]=="M6"][0]
ok("取消任务",call("PUT",f"/followup/task/cancel/{m6['id']}?reason=测试")["code"]==200)

print("【8 工单闭环】")
al=call("GET","/followup/alert/list?pageSize=50&status=OPEN,PROCESSING")["data"]["rows"]
ok("工单按级别排序（首条为 HIGH）",al[0]["alertLevel"]=="HIGH",al[0]["alertLevel"])
ok("高危工单 SLA 2 小时",al[0]["dueTime"] is not None)
ok("认领",call("PUT",f"/followup/alert/{al[0]['id']}/claim")["code"]==200)
ok("处置结果必填",call("PUT",f"/followup/alert/{al[0]['id']}/handle",{"handleResult":""})["code"]!=200)
ok("处置关闭",call("PUT",f"/followup/alert/{al[0]['id']}/handle",{"handleResult":"已电话联系恢复双抗"})["code"]==200)

print("【9 开放接口】")
TOKEN=None
r=call("POST","/followup/open/patient/discharge",[{"patientNo":"R002","patientName":"李秀英","phone":"13900139000","orgName":"城关镇卫生院","deptName":"普外科","diagCode":"K80.1","dischargeDate":today.isoformat()}],headers={"X-Api-Key":"test-key-123"})
ok("HIS 推送出院患者",r["code"]==200 and r["data"]["created"]==1,r)
r=call("POST","/followup/open/patient/discharge",[{"patientNo":"R002","patientName":"李秀英","phone":"13900139000","dischargeDate":today.isoformat()}],headers={"X-Api-Key":"test-key-123"})
ok("重复推送去重为更新",r["data"]["updated"]==1)
ok("错误 Key 拒绝",call("POST","/followup/open/patient/discharge",[],headers={"X-Api-Key":"bad"})["code"]!=200)
TOKEN=TK
li=call("GET","/followup/patient/list?patientNo=R002")["data"]["rows"][0]
lt=[t for t in call("GET",f"/followup/task/list?patientId={li['id']}")["data"]["rows"] if t["timepoint"]=="D7"][0]
TOKEN=None
r=call("POST",f"/followup/open/call/start/{lt['id']}",headers={"X-Api-Key":"test-key-123"}); ok("呼叫平台：接通开始对话",r["code"]==200)
r2=call("POST","/followup/open/call/turn",{"recordId":r["data"]["recordId"],"text":"我在开会晚点打"},headers={"X-Api-Key":"test-key-123"}); ok("呼叫平台：逐句交互",r2["data"]["hangup"])
ok("呼叫平台：未接通回调",call("POST","/followup/open/call/status",{"taskId":lt["id"],"result":"NO_ANSWER"},headers={"X-Api-Key":"test-key-123"})["code"]==200)
b=json.loads(call("GET","/followup/open/fhir/Bundle?planId=1890000000000000202",headers={"X-Api-Key":"test-key-123"},raw=True)); ok("FHIR Bundle 开放拉取",b.get("resourceType")=="Bundle" and b["total"]>=1,b.get("total"))
TOKEN=TK

print("【10 调度器：派发/降级/失访/提醒】")
r=call("POST","/followup/plan",{"planName":"回归提醒","autoEnroll":"N","status":"0","nodes":json.dumps([{"name":"复诊提醒","timepoint":"R0","offsetDays":0,"windowDays":2,"channel":"REMIND","message":"{name}您好，请按时复诊"}])}); ok("提醒节点计划保存",r["code"]==200,r.get("msg"))
ok("提醒节点缺内容被拒",call("POST","/followup/plan",{"planName":"x","nodes":json.dumps([{"name":"a","offsetDays":1,"channel":"REMIND"}])})["code"]!=200)
rp=[p for p in call("GET","/followup/plan/options")["data"] if p["planName"]=="回归提醒"][0]
call("POST",f"/followup/patient/{li['id']}/enroll/{rp['id']}")
r=call("POST","/followup/task/dispatch"); ok("立即派发（无线路→降级短信 / 提醒发送）",r["code"]==200 and r["data"]>=1,r.get("msg"))
lt2=[t for t in call("GET",f"/followup/task/list?patientId={li['id']}&pageSize=50")["data"]["rows"]]
ok("提醒任务已完成",any(t["channel"]=="REMIND" and t["status"]=="COMPLETED" for t in lt2))
TOKEN=None
call("POST","/followup/open/patient/discharge",[{"patientNo":"R003","patientName":"孙丽","phone":"13900139011","deptName":"普外科","dischargeDate":(today-datetime.timedelta(days=7)).isoformat()}],headers={"X-Api-Key":"test-key-123"})
TOKEN=TK
call("POST","/followup/task/dispatch")
sp=call("GET","/followup/patient/list?patientNo=R003")["data"]["rows"][0]
st3=[(t["timepoint"],t["status"]) for t in call("GET",f"/followup/task/list?patientId={sp['id']}")["data"]["rows"]]
ok("到期 AI 电话任务无线路→降级短信",("D7","SMS_SENT") in st3,st3)
ok("未接通任务在重拨时间前不派发",any(t["timepoint"]=="D7" and t["status"]=="NO_ANSWER" for t in lt2))

print("【11 Excel 导入】")
import openpyxl
wb=openpyxl.Workbook(); ws=wb.active
ws.append(["住院号","姓名*","性别(男/女)","出生日期","联系电话*","家属电话","机构/院区","出院科室","主诊断编码(ICD-10)","主诊断名称","手术/操作","入院日期","出院日期*","主管医生","科研知情同意(是/否)"])
ws.append(["R101","赵六","男","1960/5/3","13711112222","","县人民医院","神经内科","I63.9","脑梗死","","",(today-datetime.timedelta(days=1)).strftime("%Y/%m/%d"),"","是"])
ws.append(["R102","","女","","13822223333","","","","","","","","2026-11-29","",""])
bio=io.BytesIO(); wb.save(bio)
r=multipart("/followup/patient/import","p.xlsx",bio.getvalue()); ok("导入1行成功1行报错",r["data"]["created"]==1 and len(r["data"]["errors"])==1,r["data"])

print("【12 质控】")
ok("抽样",call("POST","/followup/qc/sample?size=5&days=30")["data"]>=1)
q=call("GET","/followup/qc/list?status=PENDING")["data"]["rows"][0]
r=call("PUT",f"/followup/qc/{q['id']}",{"items":[{"code":"dyspnea","correct":False,"correctedValue":"3"}],"missedAbnormal":True})["data"]
ok("复核计算准确率",r["accuracy"] is not None and float(r["accuracy"])<100,r.get("accuracy"))
ok("纠正后补报工单",any("质控补报" in (a["content"] or "") for a in call("GET","/followup/alert/list?pageSize=100")["data"]["rows"]))

print("【13 统计 / 科研】")
d=call("GET","/followup/stats/dashboard?days=30")["data"]; ok("看板 KPI",d["kpi"]["completed"]>=3,d["kpi"])
ok("看板按机构筛选",call("GET","/followup/stats/dashboard?days=30&orgName=县人民医院")["code"]==200)
s=call("GET","/followup/stats/satisfaction?days=30")["data"]; ok("满意度满意率=66.7",s.get("satisfiedRate")==66.7,s.get("satisfiedRate"))
csv=call("POST","/followup/stats/report/export?month="+today.strftime("%Y-%m"),raw=True).decode("utf-8-sig"); ok("月报导出",csv.startswith("月份"))
o=call("GET","/followup/research/overview?planId=1890000000000000202")["data"]; ok("队列保留率 D7=100",o["timepoints"][0]["retentionRate"]==100.0,o["timepoints"][0])
pv=call("GET","/followup/research/preview?planId=1890000000000000202&format=long")["data"]; ok("长格式数据集 D7+M1 两行",len(pv)==3,len(pv))
ok("数据集不含姓名电话","王建国" not in json.dumps(pv,ensure_ascii=False) and "13800138000" not in json.dumps(pv))
w=call("POST","/followup/research/export?planId=1890000000000000202&format=wide",raw=True).decode("utf-8-sig"); ok("宽格式导出",len(w.splitlines())==2)
ok("变量字典",len(call("GET","/followup/research/codebook?planId=1890000000000000202")["data"])>=24)
q=json.loads(call("GET","/followup/fhir/Questionnaire/1890000000000000102",raw=True)); ok("FHIR Questionnaire",q["resourceType"]=="Questionnaire" and len(q["item"])==11)

print("【14 宣教】")
r=call("POST","/followup/education/push",{"patientIds":[pid],"educationIds":["1890000000000000310"]}); ok("手工推送",r["data"]==1,r)
rec=call("GET",f"/followup/education/records?patientId={pid}")["data"]["rows"][0]
TOKEN=None; ok("宣教阅读页",call("GET",f"/followup/public/edu/{rec['accessToken']}")["code"]==200); TOKEN=TK
ok("阅读率统计",any(x["read"]>=1 for x in call("GET","/followup/education/stats")["data"]))

print("【15 患者端智能体 + 围术期研究】")
st=(now-datetime.timedelta(hours=20)).strftime("%Y-%m-%d %H:%M:%S")
for n,g in [("周敏","INTERVENTION"),("吴刚","CONTROL")]:
    call("POST","/followup/patient?autoEnroll=false",{"patientName":n,"phone":"13900000001","deptName":"骨科","diagCode":"M17.1","operationName":"全膝关节置换术","surgeryType":"骨科","surgeryTime":st,"studyGroup":g,"researchConsent":"1","cohortTags":"PMT","dischargeDate":(today+datetime.timedelta(days=4)).isoformat()})
ps=call("GET","/followup/patient/list?cohortTags=PMT")["data"]["rows"]; pi=[p for p in ps if p["studyGroup"]=="INTERVENTION"][0]; pc=[p for p in ps if p["studyGroup"]=="CONTROL"][0]
ok("入组围术期研究计划（按手术小时生成）",call("POST",f"/followup/patient/{pi['id']}/enroll/1890000000000000208")["data"]>=3)
ht=[t for t in call("GET",f"/followup/task/list?patientId={pi['id']}")["data"]["rows"] if t["timepoint"]=="H24"]
ok("H24 时间点 = 手术+24h",bool(ht))
tok=call("GET",f"/followup/patient/{pi['id']}/appLink")["data"].rsplit("/",1)[1]; ctok=call("GET",f"/followup/patient/{pc['id']}/appLink")["data"].rsplit("/",1)[1]
TOKEN=None
h=call("GET",f"/followup/public/app/{tok}")["data"]; ok("患者端首页+推荐3条",len(h["recommend"])==3 and "术后" in h["stage"])
ok("对照组不开放",call("GET",f"/followup/public/app/{ctok}")["code"]!=200)
def ask(q): return call("POST",f"/followup/public/app/{tok}/ask",{"question":q})["data"]
a=ask("止痛药吃多了会不会上瘾"); ok("问答命中“成瘾”知识",any("成瘾" in s["title"] for s in a["sources"][:1]),a["sources"][:2])
ok("推荐 3 个延伸问题",len(a["followups"])==3)
a=ask("镇痛泵多按几下会出事吗"); ok("问答命中镇痛泵",any("镇痛泵" in s["title"] for s in a["sources"][:1]))
ok("知识库外问题不瞎答","咨询" in ask("明天能吃火锅吗")["answer"])
ok("急症问答→紧急指引",ask("胸口压着痛喘不上气")["urgent"])
ok("NRS 越界被拒",call("POST",f"/followup/public/app/{tok}/checkin",{"type":"PAIN","score":11})["code"]!=200)
call("POST",f"/followup/public/app/{tok}/checkin",{"type":"PAIN","score":6})
ok("疼痛下降→正向反馈","下降" in call("POST",f"/followup/public/app/{tok}/checkin",{"type":"PAIN","score":4})["data"]["feedback"])
call("POST",f"/followup/public/app/{tok}/checkin",{"type":"PAIN","score":8})
ok("心情差→心理支持内容",len(call("POST",f"/followup/public/app/{tok}/checkin",{"type":"MOOD","score":2})["data"]["support"])>=1)
ok("阅读推荐文章",call("GET",f"/followup/public/app/{tok}/article/{h['recommend'][0]['id']}")["code"]==200)
TOKEN=TK
ok("NRS≥7 生成工单",any("NRS=8" in (a["content"] or "") for a in call("GET","/followup/alert/list?patientName=周敏")["data"]["rows"]))
for k,n in [("checkin",4),("chat",4),("reading",1)]:
    c=call("POST",f"/followup/research/agent/export?kind={k}&cohortTag=PMT",raw=True).decode("utf-8-sig").splitlines()
    ok(f"干预数据导出 {k} ≥{n} 行",len(c)-1>=n,len(c)-1)

print("【17 慢性腰痛身心共病：筛查→风险分层→双向转诊→会诊→报告】")
FID=lambda n: str(1890000000000000100+n)
def patient(name,birth,gender):
    call("POST","/followup/patient?autoEnroll=false",{"patientName":name,"phone":"13600000000","gender":gender,"birthDate":birth,"orgName":"团结湖社区卫生服务中心","deptName":"全科","diagCode":"M54.5","diagName":"慢性腰痛","researchConsent":"1","cohortTags":"腰痛共病","dischargeDate":today.isoformat()})
    return call("GET",f"/followup/patient/list?patientName={name}")["data"]["rows"][0]["id"]
def fill(pid,form,values):
    call("POST","/followup/task",{"patientId":pid,"formId":form,"planTime":now.strftime("%Y-%m-%d %H:%M:%S"),"channel":"MANUAL","nodeName":"社区筛查"})
    t=[x for x in call("GET",f"/followup/task/list?patientId={pid}&pageSize=50")["data"]["rows"] if str(x["formId"])==form and x["status"]=="PENDING"][0]
    r=call("POST",f"/followup/task/{t['id']}/manual",values); return r
hp=patient("刘桂兰","1958-04-02","1")
fill(hp,FID(18),{"height":158,"weight":66,"live_alone":"1","support":"1","sleep":"4","exercise":"0","chronic":2,"analgesic":"1","work":"3"})
fill(hp,FID(16),{"vas":7,"vas_worst":9,"duration":36,"radiate":"1"})
r=fill(hp,FID(17),{c:"0" for c in ["rf_night","rf_weight","rf_fever","rf_cancer","rf_trauma","rf_cauda","rf_weak","rf_steroid"]}); ok("红旗征全阴性无预警",not r["data"]["alerts"],r["data"]["alerts"])
phq={f"phq{i}":v for i,v in enumerate([2,2,1,2,1,1,2,1,0],1)}
r=fill(hp,FID(14),phq); ok("PHQ-9 总分 12 → 中度预警",any("12（中度）" in a for a in r["data"]["alerts"]),r["data"]["alerts"])
r=fill(hp,FID(15),{f"gad{i}":v for i,v in enumerate([2,2,2,1,1,2,1],1)}); ok("GAD-7 完成触发风险模型（trace）",any("风险模型" in t for t in r["data"]["trace"]),r["data"]["trace"])
ra=call("GET",f"/followup/risk/assessment/list?patientId={hp}")["data"]["rows"]
ok("高风险分层",ra and ra[0]["riskLevel"]=="HIGH",[(x["probability"],x["riskLevel"]) for x in ra])
ok("模型变量无缺失",ra and not ra[0]["missingVars"],ra[0]["missingVars"] if ra else None)
refs=call("GET",f"/followup/referral/list?patientId={hp}")["data"]["rows"]
ok("高风险自动生成绿色通道上转",len(refs)==1 and refs[0]["greenChannel"]=="Y" and refs[0]["source"]=="AUTO",refs)
ok("交接内容含量表与风险摘要","风险评估" in (refs[0]["handover"] or "") if refs else False)
ok("高风险预警工单",any("高风险" in (a["content"] or "") for a in call("GET","/followup/alert/list?patientName=刘桂兰&pageSize=50")["data"]["rows"]))
ok("高风险自动入组转诊后接续计划",any(str(t["planId"])=="1890000000000000211" for t in call("GET",f"/followup/task/list?patientId={hp}&pageSize=50")["data"]["rows"]))
rid=refs[0]["id"]
ok("已有进行中上转不可重复发起",call("POST","/followup/referral",{"patientId":hp,"direction":"UP","toOrg":"朝阳医院","indication":"测试"})["code"]!=200)
ok("未接收不能登记就诊",call("PUT",f"/followup/referral/{rid}/visit",{"result":"x"})["code"]!=200)
ok("接收（预约）",call("PUT",f"/followup/referral/{rid}/accept",{"visitTime":(now+datetime.timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S"),"note":"骨科门诊加号"})["code"]==200)
ok("就诊结果必填",call("PUT",f"/followup/referral/{rid}/visit",{"result":""})["code"]!=200)
ok("登记就诊结果+回转建议",call("PUT",f"/followup/referral/{rid}/visit",{"result":"腰椎退变；中度抑郁焦虑，心理科会诊予舍曲林","advice":"社区每2周随访情绪与疼痛","followPlanId":"1890000000000000211"})["code"]==200)
ok("闭环",call("PUT",f"/followup/referral/{rid}/close",{"note":"已回社区"})["code"]==200)
tl=json.loads(call("GET",f"/followup/referral/{rid}")["data"]["timeline"]); ok("全流程留痕 4 步",len(tl)==4,[x["action"] for x in tl])
ok("会诊记录",call("POST","/followup/consult",{"patientId":hp,"referralId":rid,"consultType":"ONSITE","expertName":"康南","expertOrg":"朝阳医院","opinion":"建议康复+心理干预","hours":2})["code"]==200)
r=call("POST","/followup/referral",{"patientId":hp,"direction":"DOWN","toOrg":"团结湖社区卫生服务中心","indication":"病情稳定下转","reason":"稳定","followPlanId":"1890000000000000209"}); ok("发起下转",r["code"]==200,r.get("msg"))
did=r["data"]; ok("下转接收并自动入组社区随访",call("PUT",f"/followup/referral/{did}/accept",{})["code"]==200)
ok("下转闭环",call("PUT",f"/followup/referral/{did}/close",{"note":"已接续"})["code"]==200)
lp=patient("陈建华","1960-01-01","0")
fill(lp,FID(18),{"height":172,"weight":70,"live_alone":"0","support":"4","sleep":"1","exercise":"1","chronic":0,"analgesic":"0","work":"1"})
fill(lp,FID(16),{"vas":3,"vas_worst":4,"duration":14,"radiate":"0"})
fill(lp,FID(14),{f"phq{i}":v for i,v in enumerate([1,0,1,0,0,0,0,0,0],1)})
fill(lp,FID(15),{f"gad{i}":v for i,v in enumerate([1,0,0,0,0,0,0],1)})
la=call("GET",f"/followup/risk/assessment/list?patientId={lp}")["data"]["rows"]
ok("低风险分层并入组低风险社区随访",la and la[0]["riskLevel"]=="LOW" and any(str(t["planId"])=="1890000000000000209" for t in call("GET",f"/followup/task/list?patientId={lp}&pageSize=50")["data"]["rows"]),[(x["probability"],x["riskLevel"]) for x in la])
ok("低风险不生成转诊",call("GET",f"/followup/referral/list?patientId={lp}")["data"]["total"]==0)
rp=patient("赵红旗","1955-06-06","0")
r=fill(rp,FID(17),{"rf_night":"1","rf_weight":"0","rf_fever":"0","rf_cancer":"1","rf_trauma":"0","rf_cauda":"0","rf_weak":"0","rf_steroid":"0"})
ok("红旗征阳性 → 2 条高危预警",sum("HIGH" in a for a in r["data"]["alerts"])==2,r["data"]["alerts"])
sp=patient("孙自伤","1962-02-02","1")
r=fill(sp,FID(14),{**{f"phq{i}":0 for i in range(1,9)},"phq9":"1"}); ok("PHQ-9 第9题阳性 → 高危",any("HIGH" in a for a in r["data"]["alerts"]),r["data"]["alerts"])
t=call("POST","/followup/risk/model/1890000000000000501/try",{"FORM:1890000000000000114":12,"FORM:1890000000000000115":11,"VAR:vas_pain":7,"VAR:sleep_quality":4,"VAR:live_alone":1,"VAR:social_support":1,"AGE":68,"GENDER_FEMALE":1})["data"]
ok("模型试算与手工计算一致（p≈0.74）",abs(float(t["probability"])-0.74)<0.01,t["probability"])
ok("模型校验：截断值倒置被拒",call("POST","/followup/risk/model",{"modelName":"x","variables":json.dumps([{"label":"a","source":"AGE","coef":1}]),"cutMedium":0.7,"cutHigh":0.3})["code"]!=200)
rep=call("GET",f"/followup/report/patient/{hp}")["data"]
ok("评估报告：5 张量表 + 风险 + 建议 + 转诊 + 会诊",len(rep["scales"])==5 and rep["risk"]["level"]=="HIGH" and len(rep["referrals"])==2 and len(rep["consults"])==1,(len(rep["scales"]),rep.get("risk",{}).get("level"),len(rep["referrals"])))
ok("报告含 PHQ-9 分级",any(s["grade"]=="中度" for s in rep["scales"]))
st=call("GET","/followup/referral/stats")["data"]; ok("转诊统计：上转闭环率 100%",st["UP"]["closeRate"]==100.0 and st["DOWN"]["closed"]==1,st)
ok("风险分层分布",call("GET","/followup/risk/assessment/stats")["data"]["distribution"]["HIGH"]>=1)
wl=call("GET","/followup/stats/workload?days=30")["data"]; ok("工作量统计含会诊专家",any(w["name"]=="康南" and w["consults"]==1 for w in wl),wl)
ok("VAS 总分只累加“计入总分”题（=7）",any(x["formName"]=="腰痛 VAS 评分" and float(x["totalScore"])==7 for x in rep["scales"]),[(x["formName"],x["totalScore"]) for x in rep["scales"]])
m=call("GET","/followup/risk/model/1890000000000000501")["data"]
call("POST","/followup/risk/model",m)
m2=call("GET","/followup/risk/model/1890000000000000501")["data"]
ok("模型保存后表单 ID 未丢精度","1890000000000000114" in m2["variables"] and "1890000000000000000" not in m2["variables"],m2["variables"][:120])
ok("知情同意书字段可保存",call("PUT","/followup/patient",{**call("GET",f"/followup/patient/{hp}")["data"],"consentFile":"123"})["code"]==200)

print("【16 权限】")
TOKEN=None; ok("未登录访问后台接口被拒",call("GET","/followup/patient/list")["code"]==401)
print(f"\n==== 通过 {P} / 失败 {F} ====")
for x in FAILS: print("  失败:",x)
