import sys;sys.path.insert(0,'.')
from common import *
login()
def cnt(st): return call("GET",f"/followup/task/list?pageSize=1&status={st}")["data"]["total"]
before={s:cnt(s) for s in ["PENDING","SMS_SENT","NO_ANSWER","LOST","CANCELLED","COMPLETED"]}; print("派发前:",before)
t=time.time(); rounds=0; n=1
while n>0 and rounds<40:
    r=call("POST","/followup/task/dispatch"); n=r["data"]; rounds+=1
print(f"派发 {rounds} 轮，耗时 {time.time()-t:.1f}s")
after={s:cnt(s) for s in ["PENDING","SMS_SENT","NO_ANSWER","LOST","CANCELLED","COMPLETED"]}; print("派发后:",after)
# 未来任务不应被派发
fut=call("GET","/followup/task/list?pageSize=1&status=SMS_SENT")["data"]["rows"]
import datetime as dt
bad=[x for x in call("GET","/followup/task/list?pageSize=500&status=SMS_SENT")["data"]["rows"] if dt.datetime.strptime(x["planTime"],"%Y-%m-%d %H:%M:%S")>dt.datetime.now()]
print("误派未来任务:",len(bad))
print("应用日志中的随访短信条数:",open('/tmp/claude-0/run/app.log',encoding='utf-8',errors='ignore').read().count("[随访短信-未配置通道]"))
