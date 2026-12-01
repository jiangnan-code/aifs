import sys;sys.path.insert(0,'.')
from common import *
random.seed(42); login()
ORGS=["朝阳医院本部","团结湖社区卫生服务中心","八里庄社区卫生服务中心","呼家楼社区卫生服务中心"]
DIAG=[("I21.0","急性心肌梗死","心血管内科"),("I25.1","冠心病","心血管内科"),("I63.9","脑梗死","神经内科"),("E11.9","2型糖尿病","内分泌科"),
      ("I10","高血压","心血管内科"),("I50.0","心力衰竭","心血管内科"),("J44.1","慢阻肺急性加重","呼吸内科"),("M17.1","膝骨关节炎","骨科"),
      ("O80","顺产","产科"),("C34.9","肺癌化疗","肿瘤科"),("J18.9","肺炎","儿科"),("K80.1","胆囊结石","普外科"),("M54.5","慢性腰痛","骨科")]
today=datetime.date.today()
batch=[]; total=1000
for i in range(total):
    d=random.choice(DIAG); off=random.randint(0,40)
    batch.append({"patientNo":f"L{i:05d}","patientName":name(),"gender":random.choice("01"),"birthDate":f"{random.randint(1935,1995)}-{random.randint(1,12):02d}-{random.randint(1,28):02d}",
      "phone":f"13{random.randint(100000000,999999999)}","orgName":random.choice(ORGS),"deptName":d[2],"diagCode":d[0],"diagName":d[1],
      "admissionDate":(today-datetime.timedelta(days=off+random.randint(3,15))).isoformat(),"dischargeDate":(today-datetime.timedelta(days=off)).isoformat(),
      "researchConsent":random.choice("01")})
t=time.time(); created=tasks=0
for k in range(0,total,100):
    r=call("POST","/followup/open/patient/discharge",batch[k:k+100],headers={"X-Api-Key":KEY},auth=False)
    assert r["code"]==200,r; created+=r["data"]["created"]; tasks+=r["data"]["tasks"]
el=time.time()-t
print(f"推送 {total} 人：新增 {created}，生成任务 {tasks}，耗时 {el:.1f}s（{el/total*1000:.0f} ms/人）")
r=call("POST","/followup/open/patient/discharge",batch[:100],headers={"X-Api-Key":KEY},auth=False); print("重复推送 100 人 →",r["data"])
for path in ["/followup/patient/list?pageSize=20","/followup/task/list?pageSize=20","/followup/task/list?pageSize=20&status=PENDING","/followup/stats/dashboard?days=30","/followup/stats/dashboard?days=90"]:
    r,ms=timed(call,"GET",path); print(f"  {path}: {ms:.0f} ms, code={r['code']}")
