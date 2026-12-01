import sys,statistics;sys.path.insert(0,'.')
from common import *
login()
print("【导出性能】")
for k,(m,p) in {"科研长表(PCI)":("POST","/followup/research/export?planId=1890000000000000202&format=long&includeAll=true"),
               "科研宽表(通用)":("POST","/followup/research/export?planId=1890000000000000201&format=wide&includeAll=true"),
               "FHIR Bundle(通用)":("GET","/followup/fhir/Bundle?planId=1890000000000000201&includeAll=true"),
               "月度报表":("POST","/followup/stats/report/export?month="+datetime.date.today().strftime("%Y-%m")),
               "队列概览(通用)":("GET","/followup/research/overview?planId=1890000000000000201")}.items():
    r,ms=timed(call,m,p,raw=True); print(f"  {k}: {ms:.0f} ms, {len(r)/1024:.0f} KB, 行数≈{r.decode('utf-8','ignore').count(chr(10))}")
print("【失访判定】把 200 个未完成任务的截止时间改到过去，等待调度器")
