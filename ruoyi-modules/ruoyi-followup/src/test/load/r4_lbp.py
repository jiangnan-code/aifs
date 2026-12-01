import sys,collections,statistics;sys.path.insert(0,'.')
from common import *
random.seed(11); login()
FID=lambda n: str(1890000000000000100+n)
now=datetime.datetime.now(); today=datetime.date.today()
lvl=collections.Counter(); errs=collections.Counter(); t0=time.time(); lat=[]
for i in range(400):
    call("POST","/followup/patient?autoEnroll=false",{"patientNo":f"Y{i:04d}","patientName":name(),"phone":f"13{random.randint(100000000,999999999)}","gender":random.choice("01"),
        "birthDate":f"{random.randint(1945,1980)}-{random.randint(1,12):02d}-15","orgName":random.choice(["团结湖社区卫生服务中心","八里庄社区卫生服务中心"]),
        "deptName":"全科","diagCode":"M54.5","diagName":"慢性腰痛","researchConsent":"1","cohortTags":"腰痛共病","dischargeDate":today.isoformat()})
pids=[p["id"] for p in call("GET","/followup/patient/list?cohortTags=腰痛共病&pageSize=1000")["data"]["rows"]]
print("建档",len(pids),f"{time.time()-t0:.1f}s")
def fill(pid,form,values):
    call("POST","/followup/task",{"patientId":pid,"formId":form,"planTime":now.strftime("%Y-%m-%d %H:%M:%S"),"channel":"MANUAL","nodeName":"社区筛查"})
    t=[x for x in call("GET",f"/followup/task/list?patientId={pid}&pageSize=50&status=PENDING")["data"]["rows"] if str(x["formId"])==form][0]
    r,ms=timed(call,"POST",f"/followup/task/{t['id']}/manual",values); lat.append(ms)
    if r["code"]!=200: errs[r.get("msg")]+=1
    return r
t0=time.time()
for pid in pids:
    dep=random.random()  # 潜在抑郁焦虑程度
    fill(pid,FID(18),{"height":random.randint(150,180),"weight":random.randint(45,90),"live_alone":random.choice("01") if dep>0.5 else "0","support":str(random.randint(1,2) if dep>0.6 else random.randint(2,4)),
        "sleep":str(min(4,max(1,int(dep*4)+random.randint(0,1)))),"exercise":random.choice("01"),"chronic":random.randint(0,4),"analgesic":random.choice("01"),"work":str(random.randint(1,4))})
    fill(pid,FID(16),{"vas":random.randint(2,9),"vas_worst":random.randint(4,10),"duration":random.randint(3,120),"radiate":random.choice("01")})
    rf={c:("1" if random.random()<0.02 else "0") for c in ["rf_night","rf_weight","rf_fever","rf_cancer","rf_trauma","rf_cauda","rf_weak","rf_steroid"]}
    fill(pid,FID(17),rf)
    fill(pid,FID(14),{f"phq{i}":str(min(3,max(0,int(dep*3.6)+random.randint(-1,0)))) if i<9 else ("1" if dep>0.97 else "0") for i in range(1,10)})
    fill(pid,FID(15),{f"gad{i}":str(min(3,max(0,int(dep*3.4)+random.randint(-1,0)))) for i in range(1,8)})
print(f"筛查 {len(pids)} 人 × 5 张表：{time.time()-t0:.1f}s；提交 P50 {statistics.median(lat):.0f} ms P95 {sorted(lat)[int(len(lat)*.95)]:.0f} ms；失败 {dict(errs)}")
st=call("GET","/followup/risk/assessment/stats")["data"]; print("风险分层:",st)
refs=call("GET","/followup/referral/list?pageSize=1000&direction=UP")["data"]["rows"]; print("自动上转:",len(refs))
# 转诊处理：80% 接收→就诊→闭环，10% 拒绝，10% 搁置
t0=time.time(); act=collections.Counter()
for r in refs:
    x=random.random()
    if x<0.1: call("PUT",f"/followup/referral/{r['id']}/reject",{"reason":"患者拒绝上转"}); act["拒绝"]+=1; continue
    if x<0.2: act["待处理"]+=1; continue
    a=call("PUT",f"/followup/referral/{r['id']}/accept",{"note":"门诊加号"}); b=call("PUT",f"/followup/referral/{r['id']}/visit",{"result":"专科评估完成","advice":"社区随访","followPlanId":"1890000000000000211"})
    c=call("PUT",f"/followup/referral/{r['id']}/close",{"note":"回社区"})
    act["闭环" if c["code"]==200 else "失败:"+str(c.get("msg"))]+=1
print("转诊处理:",dict(act),f"{time.time()-t0:.1f}s")
s=call("GET","/followup/referral/stats")["data"]; print("转诊统计 UP:",s["UP"])
for p in ["/followup/stats/dashboard?days=30","/followup/stats/workload?days=30","/followup/risk/assessment/list?pageSize=20","/followup/referral/list?pageSize=20",f"/followup/report/patient/{pids[0]}"]:
    r,ms=timed(call,"GET",p); print(f"  {p}: {ms:.0f} ms code={r['code']}")
print("工单总数:",call("GET","/followup/alert/list?pageSize=1")["data"]["total"],"；高危待处理:",call("GET","/followup/alert/list?pageSize=1&alertLevel=HIGH&status=OPEN")["data"]["total"])
