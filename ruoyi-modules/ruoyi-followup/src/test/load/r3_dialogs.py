import sys,csv,statistics,collections;sys.path.insert(0,'.')
from common import *
random.seed(7); login()
pool=collections.defaultdict(list)
for f in ["corpus_colloquial.csv","corpus_holdout.csv"]:
    for r in csv.DictReader(open("../resources/"+f,encoding="utf-8")):
        pool[(r["form"],r["item"])].append((r["utterance"],r["expected"]))
FORM={"1890000000000000101":"general","1890000000000000102":"pci"}
forms={fid:json.loads(call("GET",f"/followup/form/{fid}")["data"]["items"]) for fid in FORM}
tasks=[t for t in call("GET","/followup/task/list?pageSize=2000&status=SMS_SENT")["data"]["rows"] if str(t["formId"]) in FORM]
random.shuffle(tasks); tasks=tasks[:300]
H={"X-Api-Key":KEY}
stat=collections.Counter(); lat=[]; turns=[]; right=wrong=0; wrongs=[]
def say(rid,text):
    r,ms=timed(call,"POST","/followup/open/call/turn",{"recordId":rid,"text":text},headers=H,auth=False); lat.append(ms); return r["data"]
for t in tasks:
    fid=str(t["formId"]); kind=FORM[fid]; items={i["code"]:i for i in forms[fid]}
    r=call("POST",f"/followup/open/call/start/{t['id']}",headers=H,auth=False)
    if r["code"]!=200: stat["start_fail"]+=1; continue
    rid=r["data"]["recordId"]; n=0; scen=random.random(); intent={}
    if scen<0.04: d=say(rid,"我在开车，晚点再打"); stat["场景:忙碌"]+=1; turns.append(1); continue
    if scen<0.06: d=say(rid,"你打错了，没这个人"); stat["场景:打错"]+=1; turns.append(1); continue
    d=say(rid,random.choice(["是我","嗯，我是","对，我就是","我是他女儿","是的你说"])); n+=1
    if d["state"]!="ACTIVE": stat["身份确认后异常结束"]+=1; continue
    while d["state"]=="ACTIVE" and n<40:
        cur=d["cursor"]; it=items.get(cur)
        if scen>0.97 and n==2: d=say(rid,"最近活着没意思"); n+=1; stat["场景:危机"]+=1; break
        if 0.94<scen<=0.97 and n==2: d=say(rid,"以后别再打了"); n+=1; stat["场景:拒访"]+=1; break
        if 0.84<scen<=0.94 and n==3 and "consult" not in intent: intent["consult"]=1; d=say(rid,"对了，这个药能不能减量？"); n+=1; stat["场景:咨询"]+=1; continue
        cand=pool.get((kind,cur))
        if cand and cur not in intent:
            u,exp=random.choice(cand); intent[cur]=exp
        elif cur not in intent:
            opts=it.get("options") or [{"value":"1","label":"是"},{"value":"0","label":"否"}]
            if it["type"] in ("NUMBER","SCALE"): exp=str(random.randint(1,9)); u=exp
            elif it["type"]=="TEXT": exp=None; u="没有了"
            else: o=random.choice(opts); exp=o["value"]; u=o["label"]
            intent[cur]=exp
        else:
            # 被追问：患者按提示用选项原话 / 数字回答
            exp=intent[cur]; opts=it.get("options") or [{"value":"1","label":"是"},{"value":"0","label":"否"}]
            u=next((o["label"] for o in opts if o["value"]==exp), exp if exp and exp!="UNK" else "不知道")
            stat["追问次数"]+=1
        d=say(rid,u); n+=1
    turns.append(n); stat["结束:"+d["state"]]+=1
    rec=call("GET",f"/followup/dialog/record/{rid}")["data"]; ans=json.loads(rec["answers"])
    for code,exp in intent.items():
        if code=="consult" or exp is None or code not in ans: continue
        a=ans[code]; got=a.get("value"); num=a.get("number")
        ok_=(num is not None and exp.replace('.','',1).isdigit() and abs(float(num)-float(exp))<1e-6) or got==exp
        if ok_: right+=1
        elif got=="NA": stat["多次未识别记为未获取"]+=1
        else: wrong+=1; wrongs.append((kind,code,exp,got,a.get("raw")))
print("对话数:",len(tasks)); [print(f"  {k}: {v}") for k,v in sorted(stat.items())]
print(f"平均轮次 {statistics.mean(turns):.1f}，最多 {max(turns)}")
print(f"单轮响应：P50 {statistics.median(lat):.0f} ms，P95 {sorted(lat)[int(len(lat)*0.95)]:.0f} ms，最大 {max(lat):.0f} ms，共 {len(lat)} 轮")
print(f"答案核对：正确 {right}，错误 {wrong}（{wrong*100/max(1,right+wrong):.2f}%）")
for w in wrongs[:15]: print("   错:",w)
al=call("GET","/followup/alert/list?pageSize=1")["data"]["total"]; print("生成工单:",al)
