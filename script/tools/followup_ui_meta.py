#!/usr/bin/env python3
"""从 followup_gen.py 的 SPECS 生成前端字段元数据 ruoyi-ui-followup/src/meta.js。"""
import ast, json, os, re, sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else os.getcwd()
src = open(os.path.join(ROOT, "script/tools/followup_gen.py"), encoding="utf-8").read()
tree = ast.parse(src)
SPECS = next(ast.literal_eval(n.value) for n in tree.body if isinstance(n, ast.Assign) and n.targets[0].id == "SPECS")

# 外键字段 -> (业务路径, 显示字段, 取值字段, 依赖字段)
REFS = {
    "projectId": ("project", "projectName", "id", None),
    "groupId": ("projectGroup", "groupName", "id", "projectId"),
    "companyId": ("company", "name", "id", None),
    "formId": ("form", "formName", "id", None),
    "patientId": ("patient", "name", "id", None),
    "articleId": ("article", "title", "id", None),
    "ruleId": ("alertRule", "ruleName", "id", None),
    "doctorId": ("doctor", "name", "userId", None),
    "planFollowupId": ("planFollowup", "planName", "id", None),
}
DICT_REFS = {"planDrug": ("dictDrug", "drugName"), "planExercise": ("dictExercise", "exerciseName"), "planDiet": ("dictDiet", "dietDesc")}


def options(comment):
    m = re.search(r"\(([^()]*)\)\s*$", comment)
    if not m:
        return None
    body = m.group(1)
    toks = body.split()
    pairs = [re.match(r"^([0-9]+)(\S+)$", t) for t in toks]
    if len(toks) >= 2 and all(pairs):
        return [{"value": p.group(1), "label": p.group(2)} for p in pairs]
    if "/" in body and re.fullmatch(r"[a-z]+(/[a-z]+)+", body):
        return [{"value": v, "label": v} for v in body.split("/")]
    return None


meta = {}
for cls, table, cn, biz, fields in SPECS:
    if not biz:
        continue
    items = []
    for f in fields:
        p = f.split(":")
        name, t, comment = p[0], p[1], p[2]
        q = next((x for x in p[3:] if x in ("eq", "like")), "")
        label = re.sub(r"\([^()]*\)\s*$", "", comment).strip() or comment
        if name in REFS or name == "dictId":
            label = re.sub(r"(用户)?ID$", "", label) or label
        it = {"prop": name, "label": label, "query": q, "required": "*" in p[3:]}
        opts = options(comment)
        if opts:
            it.update(type="select", options=opts)
        elif name in REFS and t == "L":
            r = REFS[name]
            it.update(type="ref", ref=r[0], refLabel=r[1], refValue=r[2], dependsOn=r[3])
        elif name == "dictId" and biz in DICT_REFS:
            r = DICT_REFS[biz]
            it.update(type="ref", ref=r[0], refLabel=r[1], refValue="id", dependsOn=None, fill=True)
        elif t == "X" or (t[0] == "S" and t[1:].isdigit() and int(t[1:]) >= 500):
            it["type"] = "textarea"
        elif t == "D":
            it["type"] = "date"
        elif t == "T":
            it["type"] = "datetime"
        elif t in ("I", "B", "L"):
            it["type"] = "number"
        else:
            it["type"] = "text"
        it["column"] = it["type"] != "textarea"
        if "hint" not in it and re.search(r"\((SpEL|JSON|JSON数组|HH:mm,逗号分隔)\)", comment):
            it["hint"] = re.search(r"\(([^()]*)\)\s*$", comment).group(1)
        items.append({k: v for k, v in it.items() if v not in (None, "")})
    meta[biz] = {"title": cn, "fields": items}

out = os.path.join(ROOT, "ruoyi-ui-followup/src/meta.js")
with open(out, "w", encoding="utf-8") as fp:
    fp.write("// 由 script/tools/followup_ui_meta.py 生成，请勿手改\nexport default " + json.dumps(meta, ensure_ascii=False, indent=1) + "\n")
print("wrote", out, len(meta))
