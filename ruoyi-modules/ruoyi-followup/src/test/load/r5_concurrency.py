import sys,threading,statistics,collections;sys.path.insert(0,'.')
from common import *
login()
lat=collections.defaultdict(list); errs=collections.Counter(); lock=threading.Lock()
ANS=["是我","挺好的","没有发烧","不疼了","伤口长好了","每天都按时吃","记得","很满意","没有"]
def dialog(n):
    for _ in range(n):
        r,ms=timed(call,"POST","/followup/dialog/simulate",{"formId":"1890000000000000101"})
        with lock: lat["对话开场"].append(ms)
        if r.get("code")!=200:
            with lock: errs["simulate:"+str(r.get("msg") or r.get("raw"))[:60]]+=1
            continue
        rid=r["data"]["recordId"]
        for a in ANS:
            r,ms=timed(call,"POST","/followup/dialog/reply",{"recordId":rid,"text":a})
            with lock:
                lat["对话单轮"].append(ms)
                if r.get("code")!=200: errs["reply:"+str(r.get("msg"))[:60]]+=1
def reads(n):
    pid=call("GET","/followup/patient/list?pageSize=1")["data"]["rows"][0]["id"]
    for _ in range(n):
        for k,p in [("看板","/followup/stats/dashboard?days=30"),("报告",f"/followup/report/patient/{pid}"),("科研概览","/followup/research/overview?planId=1890000000000000202"),("工单列表","/followup/alert/list?pageSize=20&status=OPEN,PROCESSING")]:
            r,ms=timed(call,"GET",p)
            with lock:
                lat[k].append(ms)
                if r.get("code")!=200: errs[k+":"+str(r.get("msg"))[:60]]+=1
t=time.time()
th=[threading.Thread(target=dialog,args=(5,)) for _ in range(60)]+[threading.Thread(target=reads,args=(10,)) for _ in range(10)]
[x.start() for x in th]; [x.join() for x in th]
el=time.time()-t; total=sum(len(v) for v in lat.values())
print(f"并发 70 线程，共 {total} 次请求，{el:.1f}s，吞吐 {total/el:.0f} 次/秒")
for k,v in lat.items(): v=sorted(v); print(f"  {k}: n={len(v)} P50 {statistics.median(v):.0f} ms  P95 {v[int(len(v)*.95)]:.0f} ms  max {v[-1]:.0f} ms")
print("错误:",dict(errs) or "无")
