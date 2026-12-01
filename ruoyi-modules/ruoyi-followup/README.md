# ruoyi-followup · AI 智能随访模块

面向地市医院 / 县域医共体的出院随访系统：**AI 电话 + 短信自填 + 人工** 三通道触达，
随访结果自动结构化、异常自动成单闭环，并直接沉淀为**可用于科研分析的去标识化队列数据集**。

## 一、和传统随访系统的差别

| 传统做法 | 本模块 |
|---|---|
| 话术是固定录音 / 按键 IVR，患者只能答“1/2” | 口语理解：规则引擎（同义词、否定、模糊匹配、中文数字）+ 可选大模型兜底 |
| 一问一答，患者抢答后面的问题也会被重复问 | 槽位填充：一句话回答多题自动记录，不重复问 |
| 结果是“完成/未完成”+ 录音 | 每题即科研变量（变量名、取值编码、术语编码、缺失值编码），带置信度和来源 |
| 异常靠人工听录音 | 选项/数值阈值自动分级（HIGH/MEDIUM/LOW）→ 工单 → SLA（2h/24h/72h）→ 处置闭环 |
| 不处理危机场景 | 自杀倾向、急危重症状、死亡告知、拒访、非本人、忙碌、要求人工、投诉、咨询 全部在答案抽取前识别 |
| 外呼没接通就算了 | 重拨策略 → 自动降级短信自填 → 超时间窗判定失访（并计入保留率） |
| 数据导出 = 一张 Excel | 长 / 宽格式数据集、变量字典、HMAC 假名 ID、日期转“出院后天数”、仅导出知情同意者 |

**AI 的边界**：流程由表单严格驱动（可审计、可复现），大模型只做“理解”和“小结”，
**绝不生成诊疗建议**；患者问诊疗问题时固定话术引导并生成咨询工单交医生回复。

## 功能全景（对标商用随访平台）

| 模块 | 能力 |
|---|---|
| 随访引擎 | AI 电话对话、短信自填 H5、人工录入、网页对话；重拨→降级短信→失访判定；外呼时段控制 |
| 话术 / 表单 | 可视化设计器、口语同义词、异常规则、跳题与前置条件、版本追溯；预置 12 套专病话术（通用、PCI、脑卒中、糖尿病、高血压、心衰、慢阻肺、关节置换、产后、化疗、儿科、满意度）及围术期疼痛评估 |
| 随访计划 | 诊断前缀 / 科室自动入组；按出院日（天）或手术时间（小时）锚定时间轴；提醒节点（复诊 / 用药，仅发消息） |
| 异常闭环 | 分级工单 + SLA、认领处置、医护移动工作台（`/fu/m`） |
| 健康宣教 | 宣教库、答案触发 / 计划节点 / 手工推送、阅读追踪与阅读率 |
| 患者端智能体 | 公众号 H5（`/fu/app/:token`）：RAG 智能问答 + 延伸问题、个性化推送、疼痛 / 用药 / 锻炼 / 心情打卡与即时反馈、心理支持、危机识别；研究对照组自动隔离 |
| 质控 | 随机抽检 AI 记录、逐题复核纠正、准确率 / 漏报统计、易错题目反哺同义词 |
| 统计 | 运营看板、医共体成员院排名、满意度分析、月度质量报表导出 |
| 科研 | 去标识化长 / 宽数据集、变量字典、队列保留率、变量描述统计、智能体干预过程数据、研究分组 |
| 集成 | HIS 推送 / Excel 导入、呼叫平台回调协议、FHIR R4（Questionnaire / QuestionnaireResponse / Bundle）、一题一行答案表 |

围术期疼痛 PMT 课题的落地方式见 [docs/围术期疼痛PMT智能体-实施方案.md](docs/围术期疼痛PMT智能体-实施方案.md)。

## 二、架构

```
  HIS / 集成平台 ──POST /followup/open/patient/discharge──┐
                                                         ▼
  ┌────────── 患者 ─────────┐   自动入组(诊断前缀+科室)   ┌──────── 随访计划 ────────┐
  │ fu_patient              │ ───────────────────────▶   │ fu_plan: 节点时间轴      │
  └─────────────────────────┘                             └──────────┬──────────────┘
                                                                     ▼
                         FollowupDispatcher(每分钟, Redis 锁, 外呼时段)
                         ├─ 有线路: CallGateway.dial → 呼叫平台
                         ├─ 无线路/重拨耗尽: MessageSender 短信自填链接
                         └─ 超时间窗: LOST + 失联工单
                                                                     ▼
   呼叫平台(ASR/TTS) ⇄ /followup/open/call/start|turn|status ⇄  DialogueEngine
   网页对话 / 调试台  ⇄ /followup/dialog/*                     ⇄   ├ SafetyGuard   意图/危机识别
   患者 H5 自填       ⇄ /followup/public/form/{token}          ⇄   ├ AnswerExtractor 规则+LLM 抽取
   人工回访录入       ⇄ /followup/task/{id}/manual             ⇄   ├ FormSupport   跳题/前置条件
                                                                   └ AlertRecorder 工单+SLA
                                                                     ▼
                         fu_record(转写+结构化答案)   fu_alert(工单)
                                                                     ▼
                         FuStatsService 运营看板 · FuResearchService 科研数据集
```

| 表 | 说明 |
|---|---|
| `fu_patient` | 患者 / 队列成员（科研知情同意、拒访、结局状态） |
| `fu_form` | 表单 = 问卷 + AI 话术 + 科研变量定义（JSON 题目，带版本号） |
| `fu_plan` | 专病随访计划：入组规则 + 时间轴（D7/M1/M3…，时间窗，表单，通道） |
| `fu_task` | 计划节点实例；状态 `PENDING → CALLING/SMS_SENT/NO_ANSWER → COMPLETED/ESCALATED/LOST/CANCELLED` |
| `fu_record` | 一次随访会话：对话转写、结构化答案、总分、风险、情绪、小结、作答时表单版本 |
| `fu_alert` | 异常工单：级别、类型、患者原话、建议处置、SLA、处置结果 |
| `fu_answer` | 答案明细（一题一行），便于 SQL 统计与第三方对接 |
| `fu_education` / `fu_education_record` | 宣教 / 知识库（含 PMT 维度、阶段、推送窗口）与推送阅读记录 |
| `fu_qc` | 质控抽检 |
| `fu_checkin` / `fu_chat_log` | 患者端打卡与智能问答记录 |

## 三、部署

1. 执行 SQL（在 `ry_vue.sql` 之后）：MySQL `script/sql/ry_followup.sql`，PostgreSQL `script/sql/postgres/postgres_ry_followup.sql`。
   内含 6 张表、菜单与按钮权限、7 个字典、3 套预置话术（通用出院随访 / 急性心梗 PCI 术后科研版 / 满意度）和 2 个计划。
2. `application.yml` 中的 `followup:` 段按需配置（默认离线可用：无大模型、无线路、短信仅打日志）：

| 配置 | 说明 |
|---|---|
| `followup.hospital-name` | 话术变量 `{hospital}` |
| `followup.public-form-url` | 患者自填 H5 地址前缀（前端路由 `/fu/h5/:token`） |
| `followup.ai.enabled / base-url / api-key / model` | OpenAI 兼容接口（DeepSeek、通义、院内 vLLM/Ollama 均可），关闭则纯规则 |
| `followup.scheduler.*` | 外呼时段、重拨次数与间隔、批量 |
| `followup.call.gateway=http` + `gateway-url` | 对接外部呼叫平台 |
| `followup.sms.config-id / template-id` | sms4j 短信通道（模板变量 `name`、`hospital`、`link`） |
| `followup.open.api-key` | HIS 推送 / 呼叫平台回调的 `X-Api-Key`；为空即关闭开放接口 |
| `followup.research.salt / consent-only` | 假名化盐值（生产务必修改）、是否仅导出知情同意者 |

`security.excludes` 已放行 `/followup/public/**`（令牌 + IP 限流）与 `/followup/open/**`（API Key）。

## 四、呼叫平台对接协议

系统不绑定线路厂商。调度器向 `gateway-url` POST `{taskId, phone, patientName, callerTag}`，平台接通后：

```
POST /followup/open/call/start/{taskId}            → TurnResult（开场白，取 reply 做 TTS）
POST /followup/open/call/turn  {recordId, text}    → TurnResult（text 为 ASR 识别结果）
     循环直到 hangup=true；transferToHuman=true 时转坐席
POST /followup/open/call/status {taskId, result}   未接通 / 忙 / 空号回调，result = NO_ANSWER|BUSY|FAILED|REJECTED|EMPTY_NUMBER
```

请求头均需 `X-Api-Key`。`TurnResult` 还返回 `captured`（本轮识别的答案）、`alerts`、`trace`（决策轨迹）。

## 五、表单（话术）设计要点

- **一题三用**：`title` 给问卷 / 报表，`ask` 给电话口语，`varCode` 给数据集。
- **同义词决定识别率**：选项 `keywords` 写患者真实说法（“吃完了”“断了”“忘了吃”），≥4 字的同义词还会用于跨题槽位填充。
- **异常规则**：选项 `abnormal` 或数值 `min/max + abnormalLevel`，`tip` 即工单“建议处置”。
- **流程**：选项 `jump` > 题目 `next` > 顺序；`dependsOn + dependsValues` 做前置条件（如“发热=是”才问体温）。
- **缺失值**：`UNK` 不知道、`REFUSED` 拒答、`NA` 连续 2 次未识别（交人工补访）、空 = 跳题未问。
- 题目结构变化自动 `version+1`，记录保存作答版本，便于科研追溯。
- 上线前在「话术调试台」模拟对话，调试数据不计统计、不生成工单。

## 六、测试

```bash
mvn -pl ruoyi-modules/ruoyi-followup test
```

覆盖中文数值解析、意图 / 危机识别、口语答案抽取（通用 + PCI 两套真实话术）、模糊匹配、槽位填充、跳题逻辑。
