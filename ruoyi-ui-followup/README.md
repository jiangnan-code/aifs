# 智能患者随访平台 - 管理后台前端

Vue3 + Element Plus + Vite 的独立管理后台，对接 `ruoyi-followup` 模块。

## 运行

```bash
npm install
npm run dev          # http://localhost:5173 ，/dev-api 代理到 VITE_API_TARGET（默认 http://localhost:8080）
npm run build        # 产物在 dist/，部署时把 /dev-api 反向代理到后端（或修改 .env 中 VITE_API_BASE）
```

`.env` 中 `VITE_CLIENT_ID` 为 `sys_client` 表中 PC 端客户端 ID。后端开启接口加密（`api-decrypt.enabled=true`）时，需要在 `request.js` 中补充加密逻辑或关闭加密。

## 结构

- 菜单来自后端 `/system/menu/getRouters` 中 `/followup` 目录（`script/sql/ry_followup.sql`），按钮按权限标识显示（`v-hasPermi`）。
- 菜单组件 `followup/<biz>/index` 映射规则：`src/views/followup/<biz>.vue` 存在则用定制页，否则使用通用 `CrudPage`。
- `src/meta.js` 由 `python3 script/tools/followup_ui_meta.py .` 根据后端代码生成器的 SPECS 生成（字段、查询条件、必填、选项、外键引用），后端字段变化后重新生成即可。

| 页面 | 说明 |
|---|---|
| 工作台 `dashboard` | 医生工作量指标、平台概览（`followup:stats:overview`）、超管手动触发定时任务 |
| 健康方案配置 `scheme` | 项目 → 组别树；随访/宣教/用药/运动/饮食方案维护，表单库引入并发布、随访方案关联表单、字典批量添加 |
| 随访项目 `project` | 发布/关闭，抽屉内维护组别与项目人员（批量添加医生/企业人员） |
| CRF表单 `form` | 变量设计、批量发布、已发布表单生成新版本、从平台表单库复制到项目 |
| 患者 `patient` | 详情抽屉：健康档案、健康方案（分配/切换/取消，规则推荐组别）、随访任务填写、就诊记录、绑定医生、填写记录、随访摘要 |
| 随访任务 / 任务日历 | 按表单变量动态渲染填写页，暂存/提交，全部提交后任务自动完成 |
| 文章 / 预警记录 | 提交审核、审核通过/驳回；预警处理/忽略 |
| 数据治理 `govern` | 历史数据 Excel 导入（支持导出宽表回导）、科研宽表导出、患者随访摘要 |
| 其余 | 字典、企业、医生（未指定账号时按手机号自动创建医生账号，初始密码取 `sys.user.initPassword`）等通用 CRUD |

## 端到端测试（Playwright）

后端与 `npm run dev` 启动后：

```bash
node tests/ui_flow.cjs     # 企业→项目→组别→医生→项目人员→表单变量→方案→患者→分配→填写→预警→文章→日历→治理→CRUD
node tests/ui_walk.cjs     # 遍历全部菜单，检查控制台/接口错误；UI_USER/UI_PASS 可切换为医生账号
node tests/ui_import.cjs   # 科研宽表导出后回导
```
