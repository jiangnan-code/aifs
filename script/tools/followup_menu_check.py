#!/usr/bin/env python3
"""随访平台菜单检查：新建角色账号登录，按角色递归检查菜单入口。

不依赖默认账号做检查：admin 只用来新建两个测试账号（随访运营、随访医生，随机后缀和密码），
之后用这两个新账号登录，取各自的 /system/menu/getRouters，递归检查每个页面入口：
  1. 组件路径是 followup/<biz>/index 的页面，在独立管理端 ruoyi-ui-followup 里有定制页或字段定义；
  2. 有字段定义（通用列表页）的入口，调用 /followup/<biz>/list 返回 code=200；
  3. 每个一级菜单不超过 8 个页面。
任何一项不通过，退出码为 1。

用法：后端关闭接口加密与验证码启动（--captcha.enable=false --api-decrypt.enabled=false）后
    python3 script/tools/followup_menu_check.py [http://localhost:8080] [clientId]
"""
import json
import os
import random
import re
import string
import sys
import urllib.error
import urllib.parse
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
CLIENT_ID = sys.argv[2] if len(sys.argv) > 2 else "e5cd7e4891bf95d1d19206ce24a7b32e"
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
UI = os.path.join(ROOT, "ruoyi-ui-followup", "src")
ADMIN_USER = os.environ.get("FU_ADMIN_USER", "admin")
ADMIN_PASS = os.environ.get("FU_ADMIN_PASS", "admin123")
MAX_PER_GROUP = 8


def call(method, path, body=None, token=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + urllib.parse.quote(path, safe="/?=&"), data=data, method=method)
    req.add_header("Content-Type", "application/json;charset=utf-8")
    req.add_header("clientid", CLIENT_ID)
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as resp:
            raw = resp.read().decode()
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
    return json.loads(raw) if raw.startswith("{") else {"code": -1, "msg": raw[:200]}


def must(res, what):
    if res.get("code") != 200:
        raise SystemExit(f"FAIL {what}: {res.get('msg')}")
    return res


def login(user, pwd):
    res = must(call("POST", "/auth/login", {"clientId": CLIENT_ID, "grantType": "password", "username": user, "password": pwd}), f"{user} 登录")
    return res["data"]["access_token"]


def ui_bizes():
    custom = {f[:-4] for f in os.listdir(os.path.join(UI, "views", "followup")) if f.endswith(".vue")}
    meta_src = open(os.path.join(UI, "meta.js"), encoding="utf-8").read()
    meta = set(re.findall(r'^ "([A-Za-z]+)": \{', meta_src, re.M))
    return custom, meta


def walk(routes, trail=()):
    for r in routes or []:
        title = (r.get("meta") or {}).get("title", r.get("path"))
        if r.get("children"):
            yield from walk(r["children"], trail + (title,))
        elif r.get("component") and r["component"] not in ("Layout", "ParentView", "InnerLink"):
            yield trail, title, r


def main():
    suffix = "".join(random.choices(string.digits, k=6))
    pwd = "Ci@" + "".join(random.choices(string.ascii_letters + string.digits, k=10))
    admin = login(ADMIN_USER, ADMIN_PASS)
    accounts = [("ci_op" + suffix, "CI运营" + suffix, 30), ("ci_doc" + suffix, "CI医生" + suffix, 31)]
    for user, nick, role in accounts:
        must(call("POST", "/system/user", {"userName": user, "nickName": nick, "password": pwd, "status": "0", "roleIds": [role]}, admin), f"新建账号 {user}")
    doc = must(call("GET", f"/system/user/list?userName={accounts[1][0]}", token=admin), "查询医生账号")["data"]["rows"][0]
    must(call("POST", "/followup/doctor", {"userId": doc["userId"], "name": accounts[1][1], "phone": "137" + suffix + "01", "hospital": "CI医院", "dept": "内科"}, admin), "新建医生档案")

    custom, meta = ui_bizes()
    problems, total = [], 0
    for user, nick, _ in accounts:
        token = login(user, pwd)
        routes = must(call("GET", "/system/menu/getRouters", token=token), f"{user} 取菜单")["data"]
        groups = {}
        for trail, title, r in walk(routes):
            total += 1
            comp = r["component"]
            where = f"{user} {' / '.join(trail + (title,))}"
            groups.setdefault(trail[:1], []).append(title)
            m = re.fullmatch(r"followup/([A-Za-z]+)/index", comp)
            if not m:
                problems.append(f"{where}: 组件 {comp} 不是随访页面")
                continue
            biz = m.group(1)
            if biz not in custom and biz not in meta:
                problems.append(f"{where}: 独立管理端没有 {biz} 页面")
            if biz in meta:
                res = call("GET", f"/followup/{biz}/list?pageNum=1&pageSize=10", token=token)
                if res.get("code") != 200:
                    problems.append(f"{where}: /followup/{biz}/list -> {res.get('code')} {res.get('msg')}")
        for g, items in groups.items():
            if len(items) > MAX_PER_GROUP:
                problems.append(f"{user} 一级菜单 {g} 有 {len(items)} 个页面，超过 {MAX_PER_GROUP}")
        print(f"OK  {user}（{nick}）: {sum(len(v) for v in groups.values())} 个入口，{len(groups)} 个一级菜单")
    if problems:
        print("\n".join("FAIL " + p for p in problems))
        raise SystemExit(1)
    out = os.environ.get("FU_ACCOUNTS_OUT")
    if out:
        # 供后续浏览器端到端测试用新账号登录
        with open(out, "w", encoding="utf-8") as f:
            json.dump([{"username": u, "password": pwd, "role": r} for u, _, r in accounts], f)
    print(f"菜单检查通过：{total} 个入口")


if __name__ == "__main__":
    main()
