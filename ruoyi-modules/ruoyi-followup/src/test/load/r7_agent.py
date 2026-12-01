import sys;sys.path.insert(0,'.')
from common import *
login()
st=(datetime.datetime.now()-datetime.timedelta(hours=30)).strftime("%Y-%m-%d %H:%M:%S")
toks=[]
for i in range(30):
    call("POST","/followup/patient?autoEnroll=false",{"patientName":f"病区患者{i}","phone":"13900000009","surgeryType":"骨科","surgeryTime":st,"studyGroup":"INTERVENTION","dischargeDate":datetime.date.today().isoformat()})
for p in call("GET","/followup/patient/list?patientName=病区患者&pageSize=50")["data"]["rows"]:
    toks.append(call("GET",f"/followup/patient/{p['id']}/appLink")["data"].rsplit("/",1)[1])
print("同一 IP 下 30 名患者各问 1 题:",sum(call("POST",f"/followup/public/app/{t}/ask",{"question":"止痛药会成瘾吗"},auth=False)["code"]==200 for t in toks),"/ 30 成功")
blocked=[call("POST",f"/followup/public/app/{toks[0]}/ask",{"question":"测试"},auth=False)["code"] for _ in range(25)]
print("同一患者 1 分钟内连续问 26 次 → 被限流次数:",sum(c!=200 for c in blocked))
Q=[("吃止疼片会不会依赖上","成瘾"),("止痛药是不是吃多了伤身体还会上瘾","成瘾"),("镇痛泵我能自己按吗","镇痛泵"),("那个止痛的泵多按几次会不会出事","镇痛泵"),
   ("疼几分要叫护士","几分"),("怎么给疼痛打分","打分"),("咳嗽的时候刀口好疼","咳嗽"),("翻身太疼了不敢动","翻身"),("什么时候能下地走路","下床"),
   ("能不能早点下床活动","下床"),("手术后哪几天最疼","最疼"),("为什么我比别人疼得厉害","最疼"),("吃了止疼药一直想吐","恶心"),("好几天没大便了","便秘"),
   ("不吃止痛药忍着行不行","硬扛"),("疼痛不管它会怎么样","影响"),("除了吃药还有什么办法止疼","不吃药"),("可以冰敷吗","不吃药"),
   ("晚上疼得睡不着","睡眠"),("做手术之前很紧张怎么办","紧张"),("老麻烦护士不好意思","麻烦"),("回家以后还疼怎么办","出院"),
   ("膝盖手术后怎么锻炼","关节置换"),("锻炼之前要不要先吃止疼药","关节置换"),("止痛药副作用大吗","副作用"),("头晕是不是药的问题","副作用"),
   ("我怕疼，好焦虑","紧张"),("按时吃止疼药好还是疼了再吃好","按时"),("止痛药可以随便停吗","按时"),("医生开的药要吃到什么时候","按时")]
hit=top3=0; miss=[]
for i,(q,kw) in enumerate(Q):
    r=call("POST",f"/followup/public/app/{toks[1+i%20]}/ask",{"question":q},auth=False)["data"]
    titles=[s["title"] for s in r["sources"]]
    if titles and kw in titles[0]: hit+=1
    if any(kw in t for t in titles[:3]): top3+=1
    else: miss.append((q,kw,titles[:2],r["answer"][:30]))
print(f"问答盲测 {len(Q)} 题：首条命中 {hit}（{hit*100/len(Q):.0f}%），前三条命中 {top3}（{top3*100/len(Q):.0f}%）")
for m in miss: print("  未命中:",m)
