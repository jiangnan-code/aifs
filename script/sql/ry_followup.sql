-- ============================================================
-- AI 智能随访模块 (ruoyi-followup)  MySQL 8
-- 执行顺序：ry_vue.sql 之后执行本文件
-- ============================================================


drop table if exists fu_patient;
create table fu_patient (
    id               bigint(20)    not null              comment '主键',
    patient_no       varchar(64)   default null          comment '住院号/门诊号',
    patient_name     varchar(64)   not null              comment '姓名',
    gender           char(1)       default '2'           comment '性别（0男 1女 2未知）',
    birth_date       date          default null          comment '出生日期',
    phone            varchar(32)   default null          comment '联系电话',
    contact_phone    varchar(32)   default null          comment '家属电话',
    dept_name        varchar(64)   default null          comment '出院科室',
    diag_code        varchar(32)   default null          comment '主诊断ICD-10',
    diag_name        varchar(128)  default null          comment '主诊断名称',
    operation_name   varchar(128)  default null          comment '主要手术/操作',
    admission_date   date          default null          comment '入院日期',
    discharge_date   date          default null          comment '出院日期',
    doctor_name      varchar(64)   default null          comment '主管医生',
    source           varchar(16)   default 'MANUAL'      comment '来源 HIS/MANUAL/OPEN',
    research_consent char(1)       default '0'           comment '科研知情同意（0否 1是）',
    opt_out          char(1)       default '0'           comment '拒绝随访（0否 1是）',
    cohort_tags      varchar(255)  default null          comment '队列标签',
    status           char(1)       default '0'           comment '随访状态（0随访中 1结案 2失访 3死亡）',
    risk_level       varchar(16)   default 'NONE'        comment '最近风险等级',
    remark           varchar(500)  default null          comment '备注',
    del_flag         char(1)       default '0'           comment '删除标志（0存在 1删除）',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id),
    key idx_fu_patient_no (patient_no, discharge_date),
    key idx_fu_patient_discharge (discharge_date),
    key idx_fu_patient_diag (diag_code)
) engine=innodb comment = '随访患者';

drop table if exists fu_form;
create table fu_form (
    id               bigint(20)    not null              comment '主键',
    form_name        varchar(100)  not null              comment '表单名称',
    form_type        varchar(16)   default 'FOLLOWUP'    comment '类型 FOLLOWUP/SATISFACTION/SCALE',
    diag_codes       varchar(255)  default null          comment '适用诊断前缀',
    opening_text     varchar(500)  default null          comment 'AI开场白',
    closing_text     varchar(500)  default null          comment 'AI结束语',
    items            longtext                            comment '题目JSON',
    version          int(11)       default 1             comment '版本号',
    status           char(1)       default '0'           comment '状态（0启用 1停用）',
    remark           varchar(500)  default null          comment '备注',
    del_flag         char(1)       default '0'           comment '删除标志',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id)
) engine=innodb comment = '随访表单/AI话术';

drop table if exists fu_plan;
create table fu_plan (
    id               bigint(20)    not null              comment '主键',
    plan_name        varchar(100)  not null              comment '计划名称',
    dept_names       varchar(500)  default null          comment '适用科室',
    diag_codes       varchar(255)  default null          comment '入组诊断前缀',
    auto_enroll      char(1)       default 'Y'           comment '出院自动入组',
    nodes            text                                comment '随访节点JSON',
    status           char(1)       default '0'           comment '状态（0启用 1停用）',
    remark           varchar(500)  default null          comment '备注',
    del_flag         char(1)       default '0'           comment '删除标志',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id)
) engine=innodb comment = '专病随访计划';

drop table if exists fu_task;
create table fu_task (
    id               bigint(20)    not null              comment '主键',
    patient_id       bigint(20)    not null              comment '患者ID',
    patient_name     varchar(64)   default null          comment '患者姓名',
    dept_name        varchar(64)   default null          comment '科室',
    diag_name        varchar(128)  default null          comment '诊断',
    plan_id          bigint(20)    default null          comment '计划ID',
    form_id          bigint(20)    not null              comment '表单ID',
    node_name        varchar(64)   default null          comment '节点名称',
    timepoint        varchar(16)   default null          comment '科研时间点',
    channel          varchar(16)   default 'AI_CALL'     comment '首选通道',
    plan_time        datetime      not null              comment '计划执行时间',
    deadline         datetime      default null          comment '时间窗截止',
    status           varchar(16)   default 'PENDING'     comment '状态',
    attempts         int(11)       default 0             comment '尝试次数',
    next_retry_time  datetime      default null          comment '下次重试',
    complete_time    datetime      default null          comment '完成时间',
    risk_level       varchar(16)   default 'NONE'        comment '风险等级',
    record_id        bigint(20)    default null          comment '随访记录ID',
    access_token     varchar(64)   default null          comment '自填链接令牌',
    remark           varchar(500)  default null          comment '备注',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id),
    unique key uk_fu_task_token (access_token),
    key idx_fu_task_dispatch (status, plan_time),
    key idx_fu_task_patient (patient_id),
    key idx_fu_task_plan (plan_id, timepoint)
) engine=innodb comment = '随访任务';

drop table if exists fu_record;
create table fu_record (
    id               bigint(20)    not null              comment '主键',
    task_id          bigint(20)    default null          comment '任务ID',
    patient_id       bigint(20)    default null          comment '患者ID',
    form_id          bigint(20)    not null              comment '表单ID',
    form_version     int(11)       default null          comment '作答时表单版本',
    channel          varchar(16)   default null          comment '通道',
    state            varchar(16)   default 'ACTIVE'      comment '会话状态',
    cur_item         varchar(64)   default null          comment '当前题目',
    retry_count      int(11)       default 0             comment '当前题追问次数',
    transcript       longtext                            comment '对话转写JSON',
    answers          longtext                            comment '结构化答案JSON',
    total_score      decimal(10,2) default null          comment '总分',
    risk_level       varchar(16)   default 'NONE'        comment '风险等级',
    sentiment        varchar(16)   default null          comment '情绪',
    summary          varchar(2000) default null          comment '随访小结',
    start_time       datetime      default null          comment '开始时间',
    end_time         datetime      default null          comment '结束时间',
    audio_url        varchar(500)  default null          comment '录音地址',
    operator_name    varchar(64)   default null          comment '执行人',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id),
    key idx_fu_record_task (task_id),
    key idx_fu_record_patient (patient_id)
) engine=innodb comment = '随访记录';

drop table if exists fu_alert;
create table fu_alert (
    id               bigint(20)    not null              comment '主键',
    patient_id       bigint(20)    default null          comment '患者ID',
    patient_name     varchar(64)   default null          comment '患者姓名',
    dept_name        varchar(64)   default null          comment '科室',
    task_id          bigint(20)    default null          comment '任务ID',
    record_id        bigint(20)    default null          comment '记录ID',
    alert_level      varchar(16)   not null              comment '级别 HIGH/MEDIUM/LOW',
    alert_type       varchar(16)   not null              comment '类型',
    item_code        varchar(64)   default null          comment '题目编码',
    content          varchar(500)  default null          comment '异常描述',
    evidence         varchar(1000) default null          comment '患者原话',
    suggestion       varchar(500)  default null          comment '建议处置',
    status           varchar(16)   default 'OPEN'        comment '状态',
    due_time         datetime      default null          comment 'SLA截止',
    handler_name     varchar(64)   default null          comment '处置人',
    handle_time      datetime      default null          comment '处置时间',
    handle_result    varchar(1000) default null          comment '处置结果',
    create_dept bigint(20) default null comment '创建部门',
    create_by bigint(20) default null comment '创建者',
    create_time datetime comment '创建时间',
    update_by bigint(20) default null comment '更新者',
    update_time datetime comment '更新时间',
    primary key (id),
    key idx_fu_alert_status (status, alert_level),
    key idx_fu_alert_record (record_id)
) engine=innodb comment = '随访异常工单';


-- ---------------- 预置话术 ----------------
insert into fu_form values(1890000000000000101, '通用出院随访', 'FOLLOWUP', '', '您好，这里是{hospital}{dept}随访中心，我是智能随访助手。为保证服务质量，本次通话将被录音。', '本次随访就到这里，感谢您的配合，祝您早日康复，再见！', '[{"code": "recovery", "title": "出院后总体恢复情况", "type": "SINGLE", "varCode": "general_recovery", "ask": "您出院以后，总体感觉恢复得怎么样？是很好、比较好、一般，还是比较差？", "options": [{"value": "5", "label": "很好", "keywords": ["很好", "非常好", "挺好", "特别好", "好多了", "都好了"], "score": 5}, {"value": "4", "label": "较好", "keywords": ["比较好", "还行", "还可以", "挺不错", "不错", "还好"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "凑合", "马马虎虎", "老样子", "差不多"], "score": 3}, {"value": "2", "label": "较差", "keywords": ["比较差", "不太好", "不怎么好", "差一些"], "score": 2, "abnormal": "LOW", "tip": "自评恢复较差，建议护士回访了解原因"}, {"value": "1", "label": "很差", "keywords": ["很差", "非常差", "越来越差", "更严重", "加重"], "score": 1, "abnormal": "MEDIUM", "tip": "自评恢复很差/加重，需医生评估"}], "scored": false}, {"code": "fever", "title": "出院后是否发热", "type": "YESNO", "varCode": "fever", "ask": "出院后有没有发过烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热", "烧了", "有烧"], "abnormal": "MEDIUM", "tip": "出院后发热，需排查感染"}, {"value": "0", "label": "否/没有", "keywords": ["没烧", "没发烧", "不烧", "体温正常"], "jump": "pain"}]}, {"code": "fever_max", "title": "最高体温", "type": "NUMBER", "varCode": "fever_max_temp", "ask": "最高烧到多少度？", "unit": "℃", "min": 35, "max": 38.5, "abnormalLevel": "MEDIUM", "abnormalTip": "体温超过 38.5℃，需评估感染风险", "dependsOn": "fever", "dependsValues": ["1"]}, {"code": "pain", "title": "目前疼痛评分（NRS 0-10）", "type": "SCALE", "varCode": "pain_nrs", "ask": "现在身上疼痛的程度，用 0 到 10 分说的话大概几分？0 分是不疼，10 分是疼得受不了。", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "NRS≥7 重度疼痛，需评估镇痛方案", "scored": false}, {"code": "wound", "title": "伤口/穿刺点情况", "type": "SINGLE", "varCode": "wound_status", "ask": "伤口或者穿刺的地方现在怎么样？长得好吗，有没有红肿、渗液？", "options": [{"value": "1", "label": "愈合良好", "keywords": ["长好了", "愈合了", "挺好", "没问题", "好了", "正常", "结痂"]}, {"value": "2", "label": "红肿", "keywords": ["红肿", "有点红", "肿了", "发红"], "abnormal": "LOW", "tip": "伤口红肿，建议观察或门诊换药"}, {"value": "3", "label": "渗液/流脓/裂开", "keywords": ["渗液", "流水", "流脓", "化脓", "裂开", "渗血"], "abnormal": "HIGH", "tip": "伤口渗液/感染迹象，需尽快就诊处理"}, {"value": "9", "label": "无伤口", "keywords": ["没有伤口", "没做手术", "没伤口", "不适用"]}]}, {"code": "med", "title": "是否遵医嘱按时服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，每天都有按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "按医生说的"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "没按时", "有时候忘", "不想吃"], "abnormal": "MEDIUM", "tip": "用药依从性差或断药，需药学/医生干预"}]}, {"code": "revisit", "title": "是否知晓并按时复诊", "type": "YESNO", "varCode": "revisit_aware", "ask": "医生交代的复诊时间您还记得吗？会按时回来复查吗？", "options": [{"value": "1", "label": "知晓/已复诊", "keywords": ["记得", "知道", "会来", "已经复查", "复查过了", "约好了"]}, {"value": "0", "label": "不清楚/未复诊", "keywords": ["不记得", "忘了", "不知道", "没约", "不来"], "abnormal": "LOW", "tip": "不清楚复诊安排，需护士告知复诊时间"}]}, {"code": "satisfaction", "title": "对住院期间医疗护理服务满意度", "type": "SINGLE", "varCode": "satisfaction", "ask": "对这次住院期间医生护士的服务，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意", "特别满意", "太好了"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺满意", "还不错", "可以"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行", "凑合"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意", "不好"], "score": 2, "abnormal": "LOW", "tip": "服务不满意，转医患关系办回访"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很不满意", "太差", "很差"], "score": 1, "abnormal": "MEDIUM", "tip": "服务非常不满意，24 小时内回访"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有没有其他不舒服，或者需要我们帮忙的地方？", "required": false}]', 1, '0', '适用于各科室出院后 7 天常规随访，含满意度', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null);
insert into fu_form values(1890000000000000102, '急性心梗 PCI 术后随访（科研版）', 'FOLLOWUP', 'I21,I22,I25', '您好，这里是{hospital}心血管内科随访中心，我是智能随访助手。为保证服务质量，本次通话将被录音。', '感谢您的配合。请继续坚持服药、按时复查，祝您早日康复，再见！', '[{"code": "chest_pain", "title": "出院后是否再发胸痛/胸闷", "type": "YESNO", "varCode": "chest_pain", "ask": "出院以后，有没有再出现胸口疼或者胸闷的情况？", "options": [{"value": "1", "label": "是/有", "keywords": ["胸痛", "胸口疼", "胸闷", "心口疼", "压着", "憋得慌"], "abnormal": "HIGH", "tip": "再发胸痛，警惕支架内血栓/再梗，需立即评估"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "没疼", "不疼", "没闷"]}]}, {"code": "dyspnea", "title": "活动后气短程度", "type": "SINGLE", "varCode": "dyspnea_nyha", "ask": "平时走路、上楼梯的时候，会不会觉得喘不上气？", "options": [{"value": "1", "label": "无气短", "keywords": ["不喘", "没有", "不会", "正常", "上楼也行"]}, {"value": "2", "label": "剧烈活动后气短", "keywords": ["爬楼喘", "快走喘", "剧烈运动", "跑步才喘"]}, {"value": "3", "label": "轻微活动即气短", "keywords": ["走几步就喘", "稍微动一下就喘", "穿衣服都喘"], "abnormal": "MEDIUM", "tip": "轻微活动即气短，评估心衰"}, {"value": "4", "label": "休息时也气短", "keywords": ["躺着也喘", "坐着也喘", "休息也喘", "晚上憋醒"], "abnormal": "HIGH", "tip": "静息呼吸困难，警惕急性心衰"}]}, {"code": "dapt", "title": "双联抗血小板药物（阿司匹林+替格瑞洛/氯吡格雷）是否坚持", "type": "SINGLE", "varCode": "dapt_adherence", "ask": "阿司匹林和替格瑞洛（或者氯吡格雷）这两种抗血小板的药，每天都在吃吗？", "options": [{"value": "1", "label": "两种都坚持", "keywords": ["都在吃", "两个都吃", "每天都吃", "一直吃", "按时吃"]}, {"value": "2", "label": "只吃一种", "keywords": ["只吃一种", "只吃阿司匹林", "只吃一个", "停了一个"], "abnormal": "HIGH", "tip": "DAPT 中断，支架血栓高危，需医生立即评估"}, {"value": "3", "label": "都停了", "keywords": ["都停了", "不吃了", "都没吃", "停药了", "没吃"], "abnormal": "HIGH", "tip": "DAPT 完全中断，支架血栓高危，需医生立即评估"}]}, {"code": "bleeding", "title": "是否有出血情况", "type": "YESNO", "varCode": "bleeding", "ask": "有没有出现牙龈出血、鼻子出血、黑便或者皮肤青紫这些情况？", "options": [{"value": "1", "label": "是/有", "keywords": ["出血", "牙龈出血", "流鼻血", "黑便", "青紫", "淤青", "尿血"], "abnormal": "MEDIUM", "tip": "抗栓治疗相关出血，需评估 BARC 分级"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "sbp", "title": "最近收缩压（高压）", "type": "NUMBER", "varCode": "sbp", "ask": "最近量的血压，高压大概是多少？", "unit": "mmHg", "min": 90, "max": 150, "abnormalLevel": "MEDIUM", "abnormalTip": "收缩压异常，需调整降压方案"}, {"code": "hr", "title": "最近静息心率", "type": "NUMBER", "varCode": "heart_rate", "ask": "安静的时候心跳一分钟大概多少下？", "unit": "次/分", "min": 50, "max": 100, "abnormalLevel": "MEDIUM", "abnormalTip": "心率异常，评估β受体阻滞剂剂量"}, {"code": "smoking", "title": "吸烟情况", "type": "SINGLE", "varCode": "smoking_status", "ask": "您现在还抽烟吗？", "options": [{"value": "0", "label": "从不吸烟", "keywords": ["从来不抽", "不抽烟", "从不", "没抽过"]}, {"value": "1", "label": "已戒烟", "keywords": ["戒了", "戒掉了", "不抽了", "已经戒"]}, {"value": "2", "label": "仍在吸烟", "keywords": ["还在抽", "抽", "每天抽", "少抽点", "偶尔抽"], "abnormal": "LOW", "tip": "仍在吸烟，转戒烟门诊干预"}]}, {"code": "readmit", "title": "出院后是否因心血管原因再住院", "type": "YESNO", "varCode": "readmission_cv", "ask": "出院以后，有没有因为心脏的问题又住过院或者去过急诊？", "options": [{"value": "1", "label": "是/有", "keywords": ["住院", "又住", "急诊", "去医院", "抢救"], "abnormal": "MEDIUM", "tip": "MACE 事件：再住院，需补录住院信息"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "没住"]}]}, {"code": "phq1", "title": "PHQ-2 ①做事提不起劲或没有兴趣", "type": "SINGLE", "varCode": "phq2_interest", "ask": "最近两周，您有没有觉得做什么事情都提不起劲、没兴趣？", "options": [{"value": "0", "label": "完全没有", "keywords": ["没有", "完全没有", "不会"], "score": 0}, {"value": "1", "label": "有几天", "keywords": ["有几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上时间", "keywords": ["一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天", "一直", "几乎每天"], "score": 3}], "scored": true}, {"code": "phq2", "title": "PHQ-2 ②感到心情低落、沮丧或绝望", "type": "SINGLE", "varCode": "phq2_mood", "ask": "最近两周，您有没有觉得心情低落、沮丧，或者觉得没有希望？", "options": [{"value": "0", "label": "完全没有", "keywords": ["没有", "完全没有", "不会"], "score": 0}, {"value": "1", "label": "有几天", "keywords": ["有几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上时间", "keywords": ["一半", "经常", "挺多"], "score": 2, "abnormal": "LOW", "tip": "PHQ-2 阳性倾向，建议心理评估"}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天", "一直", "几乎每天"], "score": 3, "abnormal": "MEDIUM", "tip": "PHQ-2 阳性，建议双心门诊评估"}], "scored": true}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有没有其他不舒服，或者想问医生的问题？我会转告给医生。", "required": false}]', 1, '0', 'PCI 术后 MACE、DAPT 依从性、危险因素控制与 PHQ-2 心理筛查，变量可直接用于队列研究', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null);
insert into fu_form values(1890000000000000103, '出院患者满意度调查', 'SATISFACTION', '', '您好，这里是{hospital}患者服务中心，想占用您一分钟做个满意度回访。', '感谢您的宝贵意见，祝您身体健康，再见！', '[{"code": "s_doctor", "title": "对医生服务的满意度", "type": "SINGLE", "varCode": "sat_doctor", "ask": "对住院期间医生的诊疗和沟通，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2, "abnormal": "LOW", "tip": "对医生服务不满意"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1, "abnormal": "MEDIUM", "tip": "对医生服务非常不满意"}], "scored": true}, {"code": "s_nurse", "title": "对护士服务的满意度", "type": "SINGLE", "varCode": "sat_nurse", "ask": "对护士的护理和态度满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2, "abnormal": "LOW", "tip": "对护理服务不满意"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1, "abnormal": "MEDIUM", "tip": "对护理服务非常不满意"}], "scored": true}, {"code": "s_env", "title": "对病房环境的满意度", "type": "SINGLE", "varCode": "sat_env", "ask": "病房的环境、卫生和饭菜，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1}], "scored": true}, {"code": "s_recommend", "title": "是否愿意推荐亲友来本院就医", "type": "YESNO", "varCode": "sat_recommend", "ask": "如果亲戚朋友需要看病，您愿意推荐他们来我们医院吗？", "options": [{"value": "1", "label": "愿意", "keywords": ["愿意", "会推荐", "会的", "当然"]}, {"value": "0", "label": "不愿意", "keywords": ["不愿意", "不推荐", "不会"]}]}, {"code": "s_advice", "title": "意见和建议", "type": "TEXT", "varCode": "sat_advice", "ask": "您对我们医院还有什么意见或建议吗？", "required": false}]', 1, '0', '国家卫健委满意度评价口径简化版', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null);

-- ---------------- 预置随访计划 ----------------
insert into fu_plan values(1890000000000000201, '全院通用出院随访', '', '', 'Y', '[{"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 7, "formId": "1890000000000000101", "channel": "AI_CALL"}, {"name": "出院后30天满意度", "timepoint": "D30", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000103", "channel": "SMS_FORM"}]', '0', '所有出院患者自动入组', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null);
insert into fu_plan values(1890000000000000202, '急性心梗 PCI 术后队列', '心血管内科', 'I21,I22,I25', 'Y', '[{"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 5, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后6个月", "timepoint": "M6", "offsetDays": 180, "windowDays": 21, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后12个月", "timepoint": "M12", "offsetDays": 365, "windowDays": 30, "formId": "1890000000000000102", "channel": "AI_CALL"}]', '0', '心内科 I21/I22/I25 患者自动入组；时间点与 MACE 研究常用随访窗对齐', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null);

-- ---------------- 菜单 ----------------
insert into sys_menu values(1890000000000001000, 'AI随访', 0, 2, 'followup', null, '', 'N', 'Y', 'M', '0', '0', '', 'phone', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, 'AI 智能随访目录');
insert into sys_menu values(1890000000000001010, '随访看板', 1890000000000001000, 1, 'dashboard', 'followup/dashboard/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dashboard:view', 'chart', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001020, '随访患者', 1890000000000001000, 2, 'patient', 'followup/patient/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patient:list', 'peoples', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001021, '随访患者查询', 1890000000000001020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001022, '随访患者新增', 1890000000000001020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001023, '随访患者修改', 1890000000000001020, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001024, '随访患者删除', 1890000000000001020, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001030, '随访任务', 1890000000000001000, 3, 'task', 'followup/task/index', '', 'N', 'Y', 'C', '0', '0', 'followup:task:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001031, '随访任务查询', 1890000000000001030, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001032, '随访任务新增', 1890000000000001030, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001033, '随访任务执行/改期', 1890000000000001030, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001040, '异常工单', 1890000000000001000, 4, 'alert', 'followup/alert/index', '', 'N', 'Y', 'C', '0', '0', 'followup:alert:list', 'bug', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001041, '异常工单处置', 1890000000000001040, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alert:handle', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001050, '随访表单', 1890000000000001000, 5, 'form', 'followup/form/index', '', 'N', 'Y', 'C', '0', '0', 'followup:form:list', 'form', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001051, '随访表单查询', 1890000000000001050, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001052, '随访表单新增', 1890000000000001050, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001053, '随访表单修改', 1890000000000001050, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001054, '随访表单删除', 1890000000000001050, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001060, '随访计划', 1890000000000001000, 6, 'plan', 'followup/plan/index', '', 'N', 'Y', 'C', '0', '0', 'followup:plan:list', 'date-range', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001061, '随访计划查询', 1890000000000001060, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001062, '随访计划新增', 1890000000000001060, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001063, '随访计划修改', 1890000000000001060, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001064, '随访计划删除', 1890000000000001060, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001070, '话术调试台', 1890000000000001000, 7, 'dialog', 'followup/dialog/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dialog:use', 'message', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001080, '科研数据', 1890000000000001000, 8, 'research', 'followup/research/index', '', 'N', 'Y', 'C', '0', '0', 'followup:research:view', 'education', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(1890000000000001081, '科研数据导出', 1890000000000001080, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:research:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');

-- ---------------- 字典 ----------------
insert into sys_dict_type values(1890000000000002001, '随访任务状态', 'fu_task_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访任务状态');
insert into sys_dict_data values(1890000000000003001, 1, '待执行', 'PENDING', 'fu_task_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003002, 2, '外呼中', 'CALLING', 'fu_task_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003003, 3, '已完成', 'COMPLETED', 'fu_task_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003004, 4, '未接通', 'NO_ANSWER', 'fu_task_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003005, 5, '已发短信', 'SMS_SENT', 'fu_task_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003006, 6, '已转人工', 'ESCALATED', 'fu_task_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003007, 7, '已取消', 'CANCELLED', 'fu_task_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003008, 8, '失访', 'LOST', 'fu_task_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002002, '风险等级', 'fu_risk_level', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '风险等级');
insert into sys_dict_data values(1890000000000003009, 1, '无', 'NONE', 'fu_risk_level', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003010, 2, '低', 'LOW', 'fu_risk_level', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003011, 3, '中', 'MEDIUM', 'fu_risk_level', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003012, 4, '高', 'HIGH', 'fu_risk_level', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002003, '随访通道', 'fu_channel', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访通道');
insert into sys_dict_data values(1890000000000003013, 1, 'AI电话', 'AI_CALL', 'fu_channel', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003014, 2, '短信自填', 'SMS_FORM', 'fu_channel', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003015, 3, '人工', 'MANUAL', 'fu_channel', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003016, 4, '调试', 'SIMULATION', 'fu_channel', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002004, '异常类型', 'fu_alert_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '异常类型');
insert into sys_dict_data values(1890000000000003017, 1, '症状', 'SYMPTOM', 'fu_alert_type', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003018, 2, '安全', 'SAFETY', 'fu_alert_type', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003019, 3, '咨询', 'CONSULT', 'fu_alert_type', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003020, 4, '情绪', 'EMOTION', 'fu_alert_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003021, 5, '失联', 'NO_CONTACT', 'fu_alert_type', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003022, 6, '投诉', 'COMPLAINT', 'fu_alert_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003023, 7, '结局事件', 'OUTCOME', 'fu_alert_type', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002005, '工单状态', 'fu_alert_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '工单状态');
insert into sys_dict_data values(1890000000000003024, 1, '待处理', 'OPEN', 'fu_alert_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003025, 2, '处理中', 'PROCESSING', 'fu_alert_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003026, 3, '已关闭', 'CLOSED', 'fu_alert_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002006, '表单类型', 'fu_form_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '表单类型');
insert into sys_dict_data values(1890000000000003027, 1, '随访', 'FOLLOWUP', 'fu_form_type', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003028, 2, '满意度', 'SATISFACTION', 'fu_form_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003029, 3, '量表', 'SCALE', 'fu_form_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(1890000000000002007, '患者随访状态', 'fu_patient_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '患者随访状态');
insert into sys_dict_data values(1890000000000003030, 1, '随访中', '0', 'fu_patient_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003031, 2, '已结案', '1', 'fu_patient_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003032, 3, '失访', '2', 'fu_patient_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(1890000000000003033, 4, '死亡', '3', 'fu_patient_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
