import json,urllib.request,urllib.parse,time,random,datetime
B="http://localhost:8080"; CID="e5cd7e4891bf95d1d19206ce24a7b32e"; KEY="test-key-123"
TOKEN=None
def call(m,path,body=None,headers=None,raw=False,auth=True,timeout=120):
    h={"Content-Type":"application/json","clientid":CID}
    if TOKEN and auth: h["Authorization"]="Bearer "+TOKEN
    h.update(headers or {})
    req=urllib.request.Request(B+urllib.parse.quote(path,safe="/?=&:,"),data=None if body is None else json.dumps(body).encode(),headers=h,method=m)
    try:
        with urllib.request.urlopen(req,timeout=timeout) as r: d=r.read()
    except urllib.error.HTTPError as e: d=e.read()
    if raw: return d
    try: return json.loads(d)
    except: return {"code":-1,"raw":d[:300]}
def login():
    global TOKEN
    TOKEN=call("POST","/auth/login",{"username":"admin","password":"admin123","clientId":CID,"grantType":"password"})["data"]["access_token"]
    return TOKEN
def timed(f,*a,**k):
    t=time.time(); r=f(*a,**k); return r,(time.time()-t)*1000
SUR=list("赵钱孙李周吴郑王冯陈褚卫蒋沈韩杨朱秦尤许何吕施张孔曹严华金魏陶姜")
GIV=["建国","秀英","桂兰","志强","丽华","海燕","德明","玉梅","国庆","淑珍","文杰","红梅","振华","秀兰","伟","敏","静","磊","洋","芳"]
def name(): return random.choice(SUR)+random.choice(GIV)
