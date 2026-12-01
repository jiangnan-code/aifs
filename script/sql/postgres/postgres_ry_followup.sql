-- ============================================================
-- AI 智能随访模块 (ruoyi-followup)  PostgreSQL
-- 执行顺序：ry_vue.sql 之后执行本文件
-- ============================================================


drop table if exists fu_patient;
create table fu_patient (
    id               int8    not null,
    patient_no       varchar(64)   default null,
    patient_name     varchar(64)   not null,
    gender           char(1)       default '2',
    birth_date       date          default null,
    phone            varchar(32)   default null,
    contact_phone    varchar(32)   default null,
    org_name         varchar(64)   default null,
    dept_name        varchar(64)   default null,
    diag_code        varchar(32)   default null,
    diag_name        varchar(128)  default null,
    operation_name   varchar(128)  default null,
    surgery_type     varchar(32)   default null,
    surgery_time     timestamp      default null,
    study_group      varchar(16)   default null,
    app_token        varchar(64)   default null,
    admission_date   date          default null,
    discharge_date   date          default null,
    doctor_name      varchar(64)   default null,
    source           varchar(16)   default 'MANUAL',
    research_consent char(1)       default '0',
    consent_file     varchar(500)  default null,
    opt_out          char(1)       default '0',
    cohort_tags      varchar(255)  default null,
    status           char(1)       default '0',
    risk_level       varchar(16)   default 'NONE',
    remark           varchar(500)  default null,
    del_flag         char(1)       default '0',
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_patient_no on fu_patient (patient_no, discharge_date);
create index idx_fu_patient_discharge on fu_patient (discharge_date);
create index idx_fu_patient_diag on fu_patient (diag_code);
create unique index uk_fu_patient_app on fu_patient (app_token);

drop table if exists fu_form;
create table fu_form (
    id               int8    not null,
    form_name        varchar(100)  not null,
    form_type        varchar(16)   default 'FOLLOWUP',
    diag_codes       varchar(255)  default null,
    opening_text     varchar(500)  default null,
    closing_text     varchar(500)  default null,
    items            text,
    score_rules      text,
    version          int4       default 1,
    status           char(1)       default '0',
    remark           varchar(500)  default null,
    del_flag         char(1)       default '0',
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);

drop table if exists fu_plan;
create table fu_plan (
    id               int8    not null,
    plan_name        varchar(100)  not null,
    dept_names       varchar(500)  default null,
    diag_codes       varchar(255)  default null,
    auto_enroll      char(1)       default 'Y',
    nodes            text,
    status           char(1)       default '0',
    remark           varchar(500)  default null,
    del_flag         char(1)       default '0',
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);

drop table if exists fu_task;
create table fu_task (
    id               int8    not null,
    patient_id       int8    not null,
    patient_name     varchar(64)   default null,
    org_name         varchar(64)   default null,
    dept_name        varchar(64)   default null,
    diag_name        varchar(128)  default null,
    plan_id          int8    default null,
    form_id          int8    default null,
    node_name        varchar(64)   default null,
    timepoint        varchar(16)   default null,
    channel          varchar(16)   default 'AI_CALL',
    plan_time        timestamp      not null,
    deadline         timestamp      default null,
    status           varchar(16)   default 'PENDING',
    attempts         int4       default 0,
    next_retry_time  timestamp      default null,
    complete_time    timestamp      default null,
    risk_level       varchar(16)   default 'NONE',
    record_id        int8    default null,
    access_token     varchar(64)   default null,
    remark           varchar(500)  default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create unique index uk_fu_task_token on fu_task (access_token);
create index idx_fu_task_dispatch on fu_task (status, plan_time);
create index idx_fu_task_patient on fu_task (patient_id);
create index idx_fu_task_plan on fu_task (plan_id, timepoint);

drop table if exists fu_record;
create table fu_record (
    id               int8    not null,
    task_id          int8    default null,
    patient_id       int8    default null,
    form_id          int8    not null,
    form_version     int4       default null,
    channel          varchar(16)   default null,
    state            varchar(16)   default 'ACTIVE',
    cur_item         varchar(64)   default null,
    retry_count      int4       default 0,
    transcript       text,
    answers          text,
    total_score      decimal(10,2) default null,
    risk_level       varchar(16)   default 'NONE',
    sentiment        varchar(16)   default null,
    summary          varchar(2000) default null,
    start_time       timestamp      default null,
    end_time         timestamp      default null,
    audio_url        varchar(500)  default null,
    operator_name    varchar(64)   default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_record_task on fu_record (task_id);
create index idx_fu_record_patient on fu_record (patient_id);

drop table if exists fu_alert;
create table fu_alert (
    id               int8    not null,
    patient_id       int8    default null,
    patient_name     varchar(64)   default null,
    org_name         varchar(64)   default null,
    dept_name        varchar(64)   default null,
    task_id          int8    default null,
    record_id        int8    default null,
    alert_level      varchar(16)   not null,
    alert_type       varchar(16)   not null,
    item_code        varchar(64)   default null,
    content          varchar(500)  default null,
    evidence         varchar(1000) default null,
    suggestion       varchar(500)  default null,
    status           varchar(16)   default 'OPEN',
    due_time         timestamp      default null,
    handler_name     varchar(64)   default null,
    handle_time      timestamp      default null,
    handle_result    varchar(1000) default null,
    merged_count     int4       default 1,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_alert_status on fu_alert (status, alert_level);
create index idx_fu_alert_record on fu_alert (record_id);


drop table if exists fu_answer;
create table fu_answer (
    id               int8    not null,
    record_id        int8    not null,
    task_id          int8    default null,
    patient_id       int8    default null,
    form_id          int8    default null,
    form_version     int4       default null,
    timepoint        varchar(16)   default null,
    item_code        varchar(64)   not null,
    var_code         varchar(64)   default null,
    answer_value     varchar(500)  default null,
    answer_label     varchar(500)  default null,
    answer_number    decimal(12,3) default null,
    score            decimal(10,2) default null,
    abnormal         varchar(16)   default null,
    source           varchar(16)   default null,
    confidence       decimal(5,3)  default null,
    raw              varchar(500)  default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_answer_record on fu_answer (record_id);
create index idx_fu_answer_var on fu_answer (form_id, var_code);

drop table if exists fu_education;
create table fu_education (
    id               int8    not null,
    title            varchar(200)  not null,
    category         varchar(32)   default null,
    diag_codes       varchar(255)  default null,
    summary          varchar(500)  default null,
    content          text,
    status           char(1)       default '0',
    pmt_dimension    varchar(32)   default null,
    surgery_types    varchar(255)  default null,
    phase            varchar(8)    default null,
    day_from         int4       default null,
    day_to           int4       default null,
    content_type     varchar(16)   default 'ARTICLE',
    media_url        varchar(500)  default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);

drop table if exists fu_risk_model;
create table fu_risk_model (
    id               int8    not null,
    model_name       varchar(100)  not null,
    description      varchar(1000) default null,
    trigger_form_ids varchar(500)  default null,
    intercept        decimal(12,6) default 0,
    variables        text,
    cut_medium       decimal(6,4)  default null,
    cut_high         decimal(6,4)  default null,
    plan_low         int8    default null,
    plan_medium      int8    default null,
    plan_high        int8    default null,
    auto_refer_high  char(1)       default 'N',
    refer_to_org     varchar(100)  default null,
    refer_to_dept    varchar(100)  default null,
    status           char(1)       default '0',
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);

drop table if exists fu_risk_assessment;
create table fu_risk_assessment (
    id               int8    not null,
    patient_id       int8    not null,
    patient_name     varchar(64)   default null,
    org_name         varchar(64)   default null,
    model_id         int8    default null,
    model_name       varchar(100)  default null,
    record_id        int8    default null,
    linear_predictor decimal(12,4) default null,
    probability      decimal(6,4)  default null,
    risk_level       varchar(16)   default null,
    detail           text,
    missing_vars     varchar(500)  default null,
    action_taken     varchar(500)  default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_risk_patient on fu_risk_assessment (patient_id);

drop table if exists fu_referral;
create table fu_referral (
    id               int8    not null,
    patient_id       int8    not null,
    patient_name     varchar(64)   default null,
    direction        varchar(8)    not null,
    green_channel    char(1)       default 'N',
    from_org         varchar(100)  default null,
    from_dept        varchar(64)   default null,
    to_org           varchar(100)  default null,
    to_dept          varchar(64)   default null,
    indication       varchar(200)  default null,
    reason           varchar(1000) default null,
    handover         text,
    assessment_id    int8    default null,
    source           varchar(16)   default 'MANUAL',
    status           varchar(16)   default 'PENDING',
    applicant_name   varchar(64)   default null,
    apply_time       timestamp      default null,
    receiver_name    varchar(64)   default null,
    receive_time     timestamp      default null,
    visit_time       timestamp      default null,
    visit_result     varchar(1000) default null,
    follow_advice    varchar(1000) default null,
    follow_plan_id   int8    default null,
    close_time       timestamp      default null,
    reject_reason    varchar(500)  default null,
    timeline         text,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_referral_patient on fu_referral (patient_id);
create index idx_fu_referral_status on fu_referral (status, direction);

drop table if exists fu_consult;
create table fu_consult (
    id               int8    not null,
    patient_id       int8    default null,
    patient_name     varchar(64)   default null,
    referral_id      int8    default null,
    consult_type     varchar(16)   default null,
    expert_name      varchar(64)   default null,
    expert_org       varchar(100)  default null,
    org_name         varchar(100)  default null,
    consult_time     timestamp      default null,
    opinion          varchar(2000) default null,
    hours            decimal(5,1)  default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_consult_patient on fu_consult (patient_id);

drop table if exists fu_checkin;
create table fu_checkin (
    id                  int8    not null,
    patient_id          int8    not null,
    checkin_type        varchar(16)   not null,
    score               decimal(5,1)  default null,
    done                char(1)       default null,
    note                varchar(200)  default null,
    hours_after_surgery int4       default null,
    checkin_time        timestamp      default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_checkin_patient on fu_checkin (patient_id, checkin_type);

drop table if exists fu_chat_log;
create table fu_chat_log (
    id                  int8    not null,
    patient_id          int8    not null,
    question            varchar(500)  default null,
    answer              varchar(2000) default null,
    source_ids          varchar(500)  default null,
    pmt_dimensions      varchar(200)  default null,
    followups           varchar(1000) default null,
    mode                varchar(16)   default null,
    helpful             char(1)       default null,
    hours_after_surgery int4       default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_chat_patient on fu_chat_log (patient_id);

drop table if exists fu_education_record;
create table fu_education_record (
    id               int8    not null,
    education_id     int8    not null,
    title            varchar(200)  default null,
    patient_id       int8    default null,
    patient_name     varchar(64)   default null,
    task_id          int8    default null,
    source           varchar(16)   default null,
    reason           varchar(500)  default null,
    access_token     varchar(64)   default null,
    send_time        timestamp      default null,
    read_time        timestamp      default null,
    read_count       int4       default 0,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create unique index uk_fu_edu_token on fu_education_record (access_token);
create index idx_fu_edu_patient on fu_education_record (patient_id);

drop table if exists fu_qc;
create table fu_qc (
    id               int8    not null,
    record_id        int8    not null,
    task_id          int8    default null,
    patient_name     varchar(64)   default null,
    channel          varchar(16)   default null,
    batch_no         varchar(32)   default null,
    status           varchar(16)   default 'PENDING',
    item_total       int4       default null,
    item_correct     int4       default null,
    accuracy         decimal(5,1)  default null,
    missed_abnormal  char(1)       default '0',
    detail           text,
    comment          varchar(1000) default null,
    reviewer_name    varchar(64)   default null,
    review_time      timestamp      default null,
    create_dept int8 default null,
    create_by int8 default null,
    create_time timestamp,
    update_by int8 default null,
    update_time timestamp,
    primary key (id)
);
create index idx_fu_qc_record on fu_qc (record_id);


-- ---------------- 预置话术 ----------------
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000101, '通用出院随访', 'FOLLOWUP', '', '您好，这里是{hospital}{dept}随访中心，我是智能随访助手。为保证服务质量，本次通话将被录音。', '本次随访就到这里，感谢您的配合，祝您早日康复，再见！', '[{"code": "recovery", "title": "出院后总体恢复情况", "type": "SINGLE", "varCode": "general_recovery", "ask": "您出院以后，总体感觉恢复得怎么样？是很好、比较好、一般，还是比较差？", "options": [{"value": "5", "label": "很好", "keywords": ["很好", "非常好", "挺好", "特别好", "好多了", "都好了", "蛮好", "好得很", "没事人", "跟没事"], "score": 5}, {"value": "4", "label": "较好", "keywords": ["比较好", "还行", "还可以", "挺不错", "不错", "还好", "慢慢在好", "在恢复"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "凑合", "马马虎虎", "老样子", "差不多", "没啥变化", "没变化"], "score": 3}, {"value": "2", "label": "较差", "keywords": ["比较差", "不太好", "不怎么好", "差一些", "不太行", "不咋地", "不咋样", "没劲", "没力气"], "score": 2, "abnormal": "LOW", "tip": "自评恢复较差，建议护士回访了解原因"}, {"value": "1", "label": "很差", "keywords": ["很差", "非常差", "越来越差", "更严重", "加重", "差远了", "更差了"], "score": 1, "abnormal": "MEDIUM", "tip": "自评恢复很差/加重，需医生评估"}], "scored": false}, {"code": "fever", "title": "出院后是否发热", "type": "YESNO", "varCode": "fever", "ask": "出院后有没有发过烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热", "烧了", "有烧", "烧过", "发过烧", "低烧", "高烧"], "abnormal": "MEDIUM", "tip": "出院后发热，需排查感染"}, {"value": "0", "label": "否/没有", "keywords": ["没烧", "没发烧", "不烧", "体温正常"], "jump": "pain"}]}, {"code": "fever_max", "title": "最高体温", "type": "NUMBER", "varCode": "fever_max_temp", "ask": "最高烧到多少度？", "unit": "℃", "min": 35, "max": 38.5, "abnormalLevel": "MEDIUM", "abnormalTip": "体温超过 38.5℃，需评估感染风险", "dependsOn": "fever", "dependsValues": ["1"]}, {"code": "pain", "title": "目前疼痛评分（NRS 0-10）", "type": "SCALE", "varCode": "pain_nrs", "ask": "现在身上疼痛的程度，用 0 到 10 分说的话大概几分？0 分是不疼，10 分是疼得受不了。", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "NRS≥7 重度疼痛，需评估镇痛方案", "scored": false}, {"code": "wound", "title": "伤口/穿刺点情况", "type": "SINGLE", "varCode": "wound_status", "ask": "伤口或者穿刺的地方现在怎么样？长得好吗，有没有红肿、渗液？", "options": [{"value": "1", "label": "愈合良好", "keywords": ["长好了", "愈合了", "挺好", "没问题", "好了", "正常", "结痂", "长得好", "愈合"]}, {"value": "2", "label": "红肿", "keywords": ["红肿", "有点红", "肿了", "发红", "肿", "红"], "abnormal": "LOW", "tip": "伤口红肿，建议观察或门诊换药"}, {"value": "3", "label": "渗液/流脓/裂开", "keywords": ["渗液", "流水", "流脓", "化脓", "裂开", "渗血", "渗水", "渗", "脓", "冒水"], "abnormal": "HIGH", "tip": "伤口渗液/感染迹象，需尽快就诊处理"}, {"value": "9", "label": "无伤口", "keywords": ["没有伤口", "没做手术", "没伤口", "不适用", "没开刀", "没动手术", "保守治疗"]}]}, {"code": "med", "title": "是否遵医嘱按时服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，每天都有按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "按医生说的", "天天吃", "一顿没落", "没落下", "没断过"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "没按时", "有时候忘", "不想吃", "会忘", "减了", "减量", "少吃", "没怎么吃"], "abnormal": "MEDIUM", "tip": "用药依从性差或断药，需药学/医生干预", "educationIds": ["1890000000000000301"]}]}, {"code": "revisit", "title": "是否知晓并按时复诊", "type": "YESNO", "varCode": "revisit_aware", "ask": "医生交代的复诊时间您还记得吗？会按时回来复查吗？", "options": [{"value": "1", "label": "知晓/已复诊", "keywords": ["记得", "知道", "会来", "已经复查", "复查过了", "约好了"]}, {"value": "0", "label": "不清楚/未复诊", "keywords": ["不记得", "忘了", "不知道", "没约", "不来"], "abnormal": "LOW", "tip": "不清楚复诊安排，需护士告知复诊时间"}]}, {"code": "satisfaction", "title": "对住院期间医疗护理服务满意度", "type": "SINGLE", "varCode": "satisfaction", "ask": "对这次住院期间医生护士的服务，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意", "特别满意", "太好了", "非常好", "特别好", "感谢"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺满意", "还不错", "可以"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行", "凑合"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意", "不好"], "score": 2, "abnormal": "LOW", "tip": "服务不满意，转医患关系办回访"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很不满意", "太差", "很差"], "score": 1, "abnormal": "MEDIUM", "tip": "服务非常不满意，24 小时内回访"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有没有其他不舒服，或者需要我们帮忙的地方？", "required": false}]', 1, '0', '适用于各科室出院后 7 天常规随访，含满意度', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000102, '急性心梗 PCI 术后随访（科研版）', 'FOLLOWUP', 'I21,I22,I25', '您好，这里是{hospital}心血管内科随访中心，我是智能随访助手。为保证服务质量，本次通话将被录音。', '感谢您的配合。请继续坚持服药、按时复查，祝您早日康复，再见！', '[{"code": "chest_pain", "title": "出院后是否再发胸痛/胸闷", "type": "YESNO", "varCode": "chest_pain", "ask": "出院以后，有没有再出现胸口疼或者胸闷的情况？", "options": [{"value": "1", "label": "是/有", "keywords": ["胸痛", "胸口疼", "胸闷", "心口疼", "压着", "憋得慌"], "abnormal": "HIGH", "tip": "再发胸痛，警惕支架内血栓/再梗，需立即评估"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "没疼", "不疼", "没闷"]}]}, {"code": "dyspnea", "title": "活动后气短程度", "type": "SINGLE", "varCode": "dyspnea_nyha", "ask": "平时走路、上楼梯的时候，会不会觉得喘不上气？", "options": [{"value": "1", "label": "无气短", "keywords": ["不喘", "没有", "不会", "正常", "上楼也行", "没问题", "上楼没事"]}, {"value": "2", "label": "剧烈活动后气短", "keywords": ["爬楼喘", "快走喘", "剧烈运动", "跑步才喘"]}, {"value": "3", "label": "轻微活动即气短", "keywords": ["走几步就喘", "稍微动一下就喘", "穿衣服都喘"], "abnormal": "MEDIUM", "tip": "轻微活动即气短，评估心衰"}, {"value": "4", "label": "休息时也气短", "keywords": ["躺着也喘", "坐着也喘", "休息也喘", "晚上憋醒", "躺不平", "躺不下", "坐着都", "气不够", "喘不上气"], "abnormal": "HIGH", "tip": "静息呼吸困难，警惕急性心衰"}]}, {"code": "dapt", "title": "双联抗血小板药物（阿司匹林+替格瑞洛/氯吡格雷）是否坚持", "type": "SINGLE", "varCode": "dapt_adherence", "ask": "阿司匹林和替格瑞洛（或者氯吡格雷）这两种抗血小板的药，每天都在吃吗？", "options": [{"value": "1", "label": "两种都坚持", "keywords": ["都在吃", "两个都吃", "每天都吃", "一直吃", "按时吃", "都吃着", "两种都吃", "一天不落", "一顿没落"]}, {"value": "2", "label": "只吃一种", "keywords": ["只吃一种", "只吃阿司匹林", "只吃一个", "停了一个", "贵的停了", "一个停了", "另一个停了", "停了一种"], "abnormal": "HIGH", "tip": "DAPT 中断，支架血栓高危，需医生立即评估", "educationIds": ["1890000000000000301"]}, {"value": "3", "label": "都停了", "keywords": ["都停了", "不吃了", "都没吃", "停药了", "没吃"], "abnormal": "HIGH", "tip": "DAPT 完全中断，支架血栓高危，需医生立即评估"}]}, {"code": "bleeding", "title": "是否有出血情况", "type": "YESNO", "varCode": "bleeding", "ask": "有没有出现牙龈出血、鼻子出血、黑便或者皮肤青紫这些情况？", "options": [{"value": "1", "label": "是/有", "keywords": ["出血", "牙龈出血", "流鼻血", "黑便", "青紫", "淤青", "尿血", "发黑", "黑色", "出血点"], "abnormal": "MEDIUM", "tip": "抗栓治疗相关出血，需评估 BARC 分级"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "sbp", "title": "最近收缩压（高压）", "type": "NUMBER", "varCode": "sbp", "ask": "最近量的血压，高压大概是多少？", "unit": "mmHg", "min": 90, "max": 150, "abnormalLevel": "MEDIUM", "abnormalTip": "收缩压异常，需调整降压方案"}, {"code": "hr", "title": "最近静息心率", "type": "NUMBER", "varCode": "heart_rate", "ask": "安静的时候心跳一分钟大概多少下？", "unit": "次/分", "min": 50, "max": 100, "abnormalLevel": "MEDIUM", "abnormalTip": "心率异常，评估β受体阻滞剂剂量"}, {"code": "smoking", "title": "吸烟情况", "type": "SINGLE", "varCode": "smoking_status", "ask": "您现在还抽烟吗？", "options": [{"value": "0", "label": "从不吸烟", "keywords": ["从来不抽", "不抽烟", "从不", "没抽过"]}, {"value": "1", "label": "已戒烟", "keywords": ["戒了", "戒掉了", "不抽了", "已经戒"]}, {"value": "2", "label": "仍在吸烟", "keywords": ["还在抽", "抽", "每天抽", "少抽点", "偶尔抽"], "abnormal": "LOW", "tip": "仍在吸烟，转戒烟门诊干预"}]}, {"code": "readmit", "title": "出院后是否因心血管原因再住院", "type": "YESNO", "varCode": "readmission_cv", "ask": "出院以后，有没有因为心脏的问题又住过院或者去过急诊？", "options": [{"value": "1", "label": "是/有", "keywords": ["住院", "又住", "急诊", "去医院", "抢救", "住了", "进了医院"], "abnormal": "MEDIUM", "tip": "MACE 事件：再住院，需补录住院信息"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "没住"]}]}, {"code": "phq1", "title": "PHQ-2 ①做事提不起劲或没有兴趣", "type": "SINGLE", "varCode": "phq2_interest", "ask": "最近两周，您有没有觉得做什么事情都提不起劲、没兴趣？", "options": [{"value": "0", "label": "完全没有", "keywords": ["没有", "完全没有", "不会", "有劲", "挺好", "还好"], "score": 0}, {"value": "1", "label": "有几天", "keywords": ["有几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上时间", "keywords": ["一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天", "一直", "几乎每天"], "score": 3}], "scored": true}, {"code": "phq2", "title": "PHQ-2 ②感到心情低落、沮丧或绝望", "type": "SINGLE", "varCode": "phq2_mood", "ask": "最近两周，您有没有觉得心情低落、沮丧，或者觉得没有希望？", "options": [{"value": "0", "label": "完全没有", "keywords": ["没有", "完全没有", "不会", "还行", "挺好", "不错", "开心"], "score": 0}, {"value": "1", "label": "有几天", "keywords": ["有几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上时间", "keywords": ["一半", "经常", "挺多"], "score": 2, "abnormal": "LOW", "tip": "PHQ-2 阳性倾向，建议心理评估"}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天", "一直", "几乎每天"], "score": 3, "abnormal": "MEDIUM", "tip": "PHQ-2 阳性，建议双心门诊评估"}], "scored": true}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有没有其他不舒服，或者想问医生的问题？我会转告给医生。", "required": false}]', 1, '0', 'PCI 术后 MACE、DAPT 依从性、危险因素控制与 PHQ-2 心理筛查，变量可直接用于队列研究', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000103, '出院患者满意度调查', 'SATISFACTION', '', '您好，这里是{hospital}患者服务中心，想占用您一分钟做个满意度回访。', '感谢您的宝贵意见，祝您身体健康，再见！', '[{"code": "s_doctor", "title": "对医生服务的满意度", "type": "SINGLE", "varCode": "sat_doctor", "ask": "对住院期间医生的诊疗和沟通，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2, "abnormal": "LOW", "tip": "对医生服务不满意"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1, "abnormal": "MEDIUM", "tip": "对医生服务非常不满意"}], "scored": true}, {"code": "s_nurse", "title": "对护士服务的满意度", "type": "SINGLE", "varCode": "sat_nurse", "ask": "对护士的护理和态度满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2, "abnormal": "LOW", "tip": "对护理服务不满意"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1, "abnormal": "MEDIUM", "tip": "对护理服务非常不满意"}], "scored": true}, {"code": "s_env", "title": "对病房环境的满意度", "type": "SINGLE", "varCode": "sat_env", "ask": "病房的环境、卫生和饭菜，您满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好", "不错"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意", "不太满意"], "score": 2}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差", "太差"], "score": 1}], "scored": true}, {"code": "s_recommend", "title": "是否愿意推荐亲友来本院就医", "type": "YESNO", "varCode": "sat_recommend", "ask": "如果亲戚朋友需要看病，您愿意推荐他们来我们医院吗？", "options": [{"value": "1", "label": "愿意", "keywords": ["愿意", "会推荐", "会的", "当然"]}, {"value": "0", "label": "不愿意", "keywords": ["不愿意", "不推荐", "不会"]}]}, {"code": "s_advice", "title": "意见和建议", "type": "TEXT", "varCode": "sat_advice", "ask": "您对我们医院还有什么意见或建议吗？", "required": false}]', 1, '0', '国家卫健委满意度评价口径简化版', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000104, '脑卒中出院随访', 'FOLLOWUP', 'I63,I61,I60,I64', '您好，这里是{hospital}神经内科随访中心，我是智能随访助手。本次通话将被录音。', '请继续坚持服药和康复锻炼，如出现嘴歪、说话不清、肢体无力请立即拨打 120。再见！', '[{"code": "weakness", "title": "肢体无力/麻木是否加重", "type": "SINGLE", "varCode": "limb_weakness_change", "ask": "出院以后，手脚没力气或者发麻的情况，是好转了、差不多，还是更重了？", "options": [{"value": "1", "label": "好转", "keywords": ["好多了", "好转", "有力气了", "恢复"]}, {"value": "2", "label": "无变化", "keywords": ["差不多", "老样子", "没变化", "一样"]}, {"value": "3", "label": "加重", "keywords": ["更重了", "加重", "更没力气", "更麻"], "abnormal": "HIGH", "tip": "神经功能症状加重，警惕卒中复发，立即评估"}]}, {"code": "new_symptom", "title": "是否新发口角歪斜/言语不清/视物模糊", "type": "YESNO", "varCode": "new_neuro_symptom", "ask": "有没有新出现嘴歪、说话不清楚、看东西模糊或者突然头晕走不稳？", "options": [{"value": "1", "label": "是/有", "keywords": ["嘴歪", "说话不清", "看不清", "重影", "走不稳", "头晕"], "abnormal": "HIGH", "tip": "疑似卒中复发，指导立即拨打120"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "med", "title": "是否按医嘱服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，现在每天都按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "天天吃", "一顿没落", "没断过"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "有时候忘", "自己减了", "会忘", "减了", "减量", "没怎么吃"], "abnormal": "MEDIUM", "tip": "服药依从性差，需药学/医生干预", "educationIds": ["1890000000000000301"]}]}, {"code": "sbp", "title": "最近收缩压", "type": "NUMBER", "varCode": "sbp", "ask": "最近量的血压，高压是多少？", "unit": "mmHg", "min": 90, "max": 140, "abnormalLevel": "MEDIUM", "abnormalTip": "血压控制不达标，需调整方案"}, {"code": "rehab", "title": "是否坚持康复训练", "type": "SINGLE", "varCode": "rehab_adherence", "ask": "医生教的康复锻炼，平时有在做吗？", "options": [{"value": "1", "label": "每天坚持", "keywords": ["每天", "天天", "坚持", "一直做"]}, {"value": "2", "label": "偶尔做", "keywords": ["偶尔", "有时候", "不太规律"], "abnormal": "LOW", "tip": "康复训练依从性差"}, {"value": "3", "label": "没有做", "keywords": ["没做", "不做", "没时间", "不会做"], "abnormal": "LOW", "tip": "未进行康复训练，建议康复科随访", "educationIds": ["1890000000000000302"]}]}, {"code": "adl", "title": "日常生活自理程度", "type": "SINGLE", "varCode": "adl_level", "ask": "吃饭、穿衣、上厕所这些，现在能自己完成吗？", "options": [{"value": "1", "label": "完全自理", "keywords": ["自己能", "都能自己", "没问题"]}, {"value": "2", "label": "部分需要帮助", "keywords": ["要人帮", "有时要扶", "一部分"]}, {"value": "3", "label": "完全依赖", "keywords": ["全靠人", "都要人", "不能自己"], "abnormal": "LOW", "tip": "生活依赖，评估照护与康复需求"}]}, {"code": "swallow", "title": "进食饮水是否呛咳", "type": "YESNO", "varCode": "dysphagia", "ask": "吃饭喝水的时候会不会呛着、咳嗽？", "options": [{"value": "1", "label": "是/有", "keywords": ["呛", "咳", "噎"], "abnormal": "MEDIUM", "tip": "吞咽障碍，误吸风险，建议吞咽评估"}, {"value": "0", "label": "否/没有", "keywords": ["不呛", "没有"]}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '二级预防依从性、复发预警、康复与生活自理', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000105, '2型糖尿病随访', 'FOLLOWUP', 'E11', '您好，这里是{hospital}内分泌科随访中心，我是智能随访助手。本次通话将被录音。', '控糖贵在坚持，祝您身体健康，再见！', '[{"code": "fbg", "title": "最近空腹血糖", "type": "NUMBER", "varCode": "fasting_glucose", "ask": "最近早上空腹测的血糖大概多少？", "unit": "mmol/L", "min": 3.9, "max": 7.0, "abnormalLevel": "MEDIUM", "abnormalTip": "空腹血糖不达标"}, {"code": "hypo", "title": "是否出现低血糖症状", "type": "YESNO", "varCode": "hypoglycemia", "ask": "有没有出现过心慌、手抖、出冷汗、特别饿这种低血糖的感觉？", "options": [{"value": "1", "label": "有", "keywords": ["心慌", "手抖", "出汗", "冷汗", "头晕", "低血糖"], "abnormal": "MEDIUM", "tip": "低血糖事件，评估降糖方案", "educationIds": ["1890000000000000303"]}, {"value": "0", "label": "没有", "keywords": ["没有", "不会"]}]}, {"code": "insulin", "title": "胰岛素/降糖药使用情况", "type": "SINGLE", "varCode": "antidiabetic_adherence", "ask": "降糖的药或者胰岛素，有没有按时用？", "options": [{"value": "1", "label": "按时使用", "keywords": ["按时", "每天", "一直"]}, {"value": "2", "label": "偶尔漏用", "keywords": ["偶尔", "有时候忘", "漏了"], "abnormal": "LOW", "tip": "偶有漏用"}, {"value": "3", "label": "已自行停用", "keywords": ["停了", "不用了", "不打了"], "abnormal": "MEDIUM", "tip": "自行停用降糖治疗"}]}, {"code": "foot", "title": "足部是否有破溃/麻木", "type": "SINGLE", "varCode": "foot_problem", "ask": "脚上有没有破皮、伤口不好愈合，或者发麻、发凉？", "options": [{"value": "1", "label": "无异常", "keywords": ["没有", "挺好", "正常"]}, {"value": "2", "label": "麻木发凉", "keywords": ["麻", "凉", "没感觉"], "abnormal": "LOW", "tip": "周围神经/血管病变可能"}, {"value": "3", "label": "破溃伤口", "keywords": ["破", "伤口", "烂", "溃疡", "发黑"], "abnormal": "HIGH", "tip": "糖尿病足风险，尽快足病门诊就诊", "educationIds": ["1890000000000000304"]}]}, {"code": "diet", "title": "饮食控制情况", "type": "SINGLE", "varCode": "diet_control", "ask": "平时饮食控制得怎么样？", "options": [{"value": "1", "label": "严格控制", "keywords": ["严格", "控制得好", "按要求"]}, {"value": "2", "label": "基本控制", "keywords": ["基本", "还行", "差不多"]}, {"value": "3", "label": "没有控制", "keywords": ["没控制", "想吃就吃", "管不住"], "abnormal": "LOW", "tip": "饮食控制差，营养科干预"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '血糖、低血糖事件、用药依从、糖尿病足筛查', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000106, '高血压随访', 'FOLLOWUP', 'I10,I11,I12,I13,I15', '您好，这里是{hospital}随访中心，我是智能随访助手。本次通话将被录音。', '请坚持服药、低盐饮食、规律测量血压，再见！', '[{"code": "sbp", "title": "最近收缩压", "type": "NUMBER", "varCode": "sbp", "ask": "最近量的血压，高压大概多少？", "unit": "mmHg", "min": 90, "max": 140, "abnormalLevel": "MEDIUM", "abnormalTip": "收缩压不达标"}, {"code": "dbp", "title": "最近舒张压", "type": "NUMBER", "varCode": "dbp", "ask": "低压大概多少？", "unit": "mmHg", "min": 60, "max": 90, "abnormalLevel": "LOW", "abnormalTip": "舒张压不达标"}, {"code": "home_bp", "title": "是否在家规律测血压", "type": "YESNO", "varCode": "home_bp_monitor", "ask": "您在家里有没有经常量血压？", "options": [{"value": "1", "label": "规律测量", "keywords": ["每天", "经常", "有量", "天天"]}, {"value": "0", "label": "很少测量", "keywords": ["很少", "没量", "不量", "没有血压计"], "abnormal": "LOW", "tip": "未进行家庭血压监测", "educationIds": ["1890000000000000305"]}]}, {"code": "med", "title": "是否按医嘱服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，现在每天都按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "天天吃", "一顿没落", "没断过"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "有时候忘", "自己减了", "会忘", "减了", "减量", "没怎么吃"], "abnormal": "MEDIUM", "tip": "服药依从性差，需药学/医生干预", "educationIds": ["1890000000000000305"]}]}, {"code": "headache", "title": "是否头晕头痛", "type": "YESNO", "varCode": "dizziness", "ask": "最近有没有头晕、头痛、脖子发紧的情况？", "options": [{"value": "1", "label": "是/有", "keywords": ["头晕", "头痛", "头疼", "发紧"], "abnormal": "LOW", "tip": "血压相关症状"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "salt", "title": "每日食盐摄入", "type": "SINGLE", "varCode": "salt_intake", "ask": "平时吃饭口味咸不咸？", "options": [{"value": "1", "label": "清淡", "keywords": ["清淡", "不咸", "少盐"]}, {"value": "2", "label": "一般", "keywords": ["一般", "正常"]}, {"value": "3", "label": "偏咸", "keywords": ["咸", "重口", "爱吃咸菜"], "abnormal": "LOW", "tip": "高盐饮食"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '血压达标、家庭血压监测、依从性与生活方式', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000107, '慢性心力衰竭随访', 'FOLLOWUP', 'I50', '您好，这里是{hospital}心血管内科随访中心，我是智能随访助手。本次通话将被录音。', '请每天称体重、控制饮水，有气喘加重请及时就医。再见！', '[{"code": "weight", "title": "体重较出院时变化", "type": "SINGLE", "varCode": "weight_change", "ask": "这几天体重有变化吗？三天内有没有一下子涨了两斤以上？", "options": [{"value": "1", "label": "稳定", "keywords": ["没变", "稳定", "差不多"]}, {"value": "2", "label": "下降", "keywords": ["瘦了", "降了", "轻了"]}, {"value": "3", "label": "3天增加≥1kg", "keywords": ["涨了", "重了", "胖了", "增加"], "abnormal": "HIGH", "tip": "体重快速增加，警惕心衰加重/水钠潴留"}]}, {"code": "dyspnea", "title": "气短程度", "type": "SINGLE", "varCode": "dyspnea_nyha", "ask": "平时走路、上楼会喘吗？晚上能平躺睡觉吗？", "options": [{"value": "1", "label": "无气短", "keywords": ["不喘", "没有", "正常"]}, {"value": "2", "label": "较重活动后气短", "keywords": ["爬楼喘", "快走喘"]}, {"value": "3", "label": "轻微活动即气短", "keywords": ["走几步就喘", "动一下就喘"], "abnormal": "MEDIUM", "tip": "心功能恶化"}, {"value": "4", "label": "不能平卧/夜间憋醒", "keywords": ["不能平躺", "躺不下", "憋醒", "坐着睡"], "abnormal": "HIGH", "tip": "端坐呼吸/夜间阵发性呼吸困难，急诊评估"}]}, {"code": "edema", "title": "下肢水肿", "type": "SINGLE", "varCode": "edema", "ask": "脚踝、小腿有没有肿？", "options": [{"value": "1", "label": "无", "keywords": ["没肿", "没有", "不肿"]}, {"value": "2", "label": "轻度", "keywords": ["有点肿", "一点"], "abnormal": "LOW"}, {"value": "3", "label": "明显加重", "keywords": ["很肿", "肿得厉害", "按下去一个坑"], "abnormal": "MEDIUM", "tip": "水肿加重"}]}, {"code": "med", "title": "是否按医嘱服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，现在每天都按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "天天吃", "一顿没落", "没断过"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "有时候忘", "自己减了", "会忘", "减了", "减量", "没怎么吃"], "abnormal": "MEDIUM", "tip": "服药依从性差，需药学/医生干预", "educationIds": ["1890000000000000306"]}]}, {"code": "fluid", "title": "是否限制饮水", "type": "YESNO", "varCode": "fluid_restriction", "ask": "每天喝水有没有按医生要求控制量？", "options": [{"value": "1", "label": "有控制", "keywords": ["有", "控制", "按要求"]}, {"value": "0", "label": "未控制", "keywords": ["没控制", "想喝就喝", "不知道要控制"], "abnormal": "LOW", "tip": "未限液"}]}, {"code": "readmit", "title": "是否再住院/急诊", "type": "YESNO", "varCode": "readmission_cv", "ask": "出院后有没有因为心脏问题又住院或者去急诊？", "options": [{"value": "1", "label": "是/有", "keywords": ["住院", "急诊", "抢救"], "abnormal": "MEDIUM", "tip": "心衰再入院事件"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '体重/水肿/气短自我监测，早期识别失代偿与再入院', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000108, '慢阻肺出院随访', 'FOLLOWUP', 'J44', '您好，这里是{hospital}呼吸内科随访中心，我是智能随访助手。本次通话将被录音。', '请坚持规范吸入治疗，注意保暖防感冒，再见！', '[{"code": "cough", "title": "咳嗽咳痰较出院时", "type": "SINGLE", "varCode": "cough_change", "ask": "咳嗽咳痰比出院的时候好一些了吗？", "options": [{"value": "1", "label": "好转", "keywords": ["好多了", "好转", "少了"]}, {"value": "2", "label": "差不多", "keywords": ["差不多", "一样"]}, {"value": "3", "label": "加重/痰变黄脓", "keywords": ["加重", "黄痰", "脓痰", "痰多了"], "abnormal": "MEDIUM", "tip": "急性加重可能"}]}, {"code": "breath", "title": "气促程度（mMRC）", "type": "SINGLE", "varCode": "mmrc", "ask": "走路的时候气喘吗？大概能走多远？", "options": [{"value": "0", "label": "仅剧烈运动时气短", "keywords": ["剧烈运动", "跑步才"], "score": 0}, {"value": "1", "label": "快走或上坡气短", "keywords": ["快走", "上坡", "爬楼"], "score": 1}, {"value": "2", "label": "平地走得比同龄人慢", "keywords": ["走得慢", "比别人慢"], "score": 2}, {"value": "3", "label": "平地走100米需停下", "keywords": ["一百米", "走一会就停"], "score": 3, "abnormal": "LOW"}, {"value": "4", "label": "穿衣也气短不能出门", "keywords": ["穿衣服都喘", "出不了门"], "score": 4, "abnormal": "MEDIUM", "tip": "重度气促"}]}, {"code": "inhaler", "title": "吸入剂使用", "type": "SINGLE", "varCode": "inhaler_adherence", "ask": "吸入的药每天都有用吗？会用吗？", "options": [{"value": "1", "label": "规律正确使用", "keywords": ["每天", "会用", "一直用"]}, {"value": "2", "label": "不规律或不会用", "keywords": ["不会用", "偶尔", "忘了", "停了"], "abnormal": "LOW", "tip": "吸入装置使用问题", "educationIds": ["1890000000000000307"]}]}, {"code": "oxygen", "title": "家庭氧疗时长", "type": "NUMBER", "varCode": "home_oxygen_hours", "ask": "如果在家吸氧，每天大概吸几个小时？不吸就说零。", "unit": "小时"}, {"code": "fever", "title": "是否发热", "type": "YESNO", "varCode": "fever", "ask": "有没有发烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热"], "abnormal": "MEDIUM", "tip": "感染征象"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不烧"]}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '急性加重识别、mMRC 气促分级、吸入剂依从、家庭氧疗', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000109, '关节置换术后随访', 'FOLLOWUP', 'M16,M17,Z96.6', '您好，这里是{hospital}骨科随访中心，我是智能随访助手。本次通话将被录音。', '请坚持功能锻炼，按时复查，再见！', '[{"code": "pain", "title": "关节疼痛评分", "type": "SCALE", "varCode": "pain_nrs", "ask": "手术的关节现在疼得厉害吗？0 到 10 分，您打几分？", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "重度疼痛，评估镇痛"}, {"code": "wound", "title": "切口情况", "type": "SINGLE", "varCode": "wound_status", "ask": "切口长得怎么样？有没有红肿、渗液？", "options": [{"value": "1", "label": "愈合良好", "keywords": ["长好了", "愈合", "挺好", "正常"]}, {"value": "2", "label": "红肿", "keywords": ["红", "肿"], "abnormal": "LOW", "tip": "切口红肿"}, {"value": "3", "label": "渗液/发热", "keywords": ["渗液", "流水", "流脓", "化脓"], "abnormal": "HIGH", "tip": "假体周围感染风险，尽快就诊"}]}, {"code": "calf", "title": "小腿是否肿痛", "type": "YESNO", "varCode": "calf_swelling", "ask": "小腿有没有一边特别肿、发紧或者疼？", "options": [{"value": "1", "label": "是/有", "keywords": ["肿", "发紧", "小腿疼"], "abnormal": "HIGH", "tip": "警惕下肢深静脉血栓"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "rom", "title": "屈膝/活动范围", "type": "NUMBER", "varCode": "knee_flexion", "ask": "膝盖现在大概能弯多少度？说不准就估一个。", "unit": "度", "min": 90, "abnormalLevel": "LOW", "abnormalTip": "关节活动度不足，加强康复"}, {"code": "anticoag", "title": "抗凝药使用", "type": "YESNO", "varCode": "anticoag_adherence", "ask": "预防血栓的药有在按时用吗？", "options": [{"value": "1", "label": "按时", "keywords": ["按时", "在吃", "在打"]}, {"value": "0", "label": "未按时", "keywords": ["停了", "没吃", "忘了"], "abnormal": "MEDIUM", "tip": "抗凝中断，血栓风险"}]}, {"code": "walk", "title": "行走能力", "type": "SINGLE", "varCode": "walking", "ask": "现在走路需要辅助吗？", "options": [{"value": "1", "label": "独立行走", "keywords": ["自己走", "不用拐"]}, {"value": "2", "label": "拐杖/助行器", "keywords": ["拐", "助行器", "扶着"]}, {"value": "3", "label": "无法行走", "keywords": ["走不了", "不能走"], "abnormal": "LOW"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '疼痛、切口感染、DVT 预警、关节活动度与行走能力', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000110, '产后随访', 'FOLLOWUP', 'O80,O82,Z39', '您好，这里是{hospital}产科随访中心，我是智能随访助手。本次通话将被录音。', '祝您和宝宝健康平安，有任何不适请及时就医，再见！', '[{"code": "lochia", "title": "恶露情况", "type": "SINGLE", "varCode": "lochia", "ask": "现在恶露量多不多？颜色怎么样，有没有异味？", "options": [{"value": "1", "label": "正常减少", "keywords": ["少了", "正常", "快没了"]}, {"value": "2", "label": "量多/有血块", "keywords": ["量多", "血块", "像月经"], "abnormal": "MEDIUM", "tip": "恶露异常，警惕晚期产后出血"}, {"value": "3", "label": "异味/发热", "keywords": ["臭", "异味", "发烧"], "abnormal": "HIGH", "tip": "产褥感染可能"}]}, {"code": "wound", "title": "伤口情况（剖宫产/侧切）", "type": "SINGLE", "varCode": "wound_status", "ask": "伤口恢复得怎么样？", "options": [{"value": "1", "label": "良好", "keywords": ["长好了", "挺好", "不疼"]}, {"value": "2", "label": "红肿疼痛", "keywords": ["红", "肿", "疼"], "abnormal": "LOW"}, {"value": "3", "label": "渗液裂开", "keywords": ["渗液", "裂开", "流脓"], "abnormal": "HIGH", "tip": "切口感染/裂开"}, {"value": "9", "label": "顺产无伤口", "keywords": ["顺产", "没伤口"]}]}, {"code": "breast", "title": "母乳喂养", "type": "SINGLE", "varCode": "breastfeeding", "ask": "现在是母乳喂养吗？乳房有没有胀痛发红？", "options": [{"value": "1", "label": "纯母乳顺利", "keywords": ["纯母乳", "顺利", "挺好"]}, {"value": "2", "label": "混合喂养", "keywords": ["混合", "加奶粉"]}, {"value": "3", "label": "人工喂养", "keywords": ["奶粉", "没奶"]}, {"value": "4", "label": "乳房红肿热痛", "keywords": ["红肿", "硬块", "发烧", "很疼"], "abnormal": "MEDIUM", "tip": "乳腺炎可能", "educationIds": ["1890000000000000308"]}]}, {"code": "mood1", "title": "近两周情绪低落", "type": "SINGLE", "varCode": "mood_low", "ask": "最近两周，有没有经常觉得心情低落、想哭或者高兴不起来？", "options": [{"value": "0", "label": "没有", "keywords": ["没有", "不会", "挺开心"], "score": 0}, {"value": "1", "label": "偶尔", "keywords": ["偶尔", "有时候"], "score": 1}, {"value": "2", "label": "经常", "keywords": ["经常", "挺多"], "score": 2, "abnormal": "LOW", "tip": "情绪低落，关注产后抑郁"}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天", "一直"], "score": 3, "abnormal": "MEDIUM", "tip": "产后抑郁高风险，建议心理评估"}], "scored": true}, {"code": "mood2", "title": "近两周焦虑担心", "type": "SINGLE", "varCode": "mood_anxiety", "ask": "会不会经常莫名紧张、担心，或者睡不着？", "options": [{"value": "0", "label": "没有", "keywords": ["没有", "不会"], "score": 0}, {"value": "1", "label": "偶尔", "keywords": ["偶尔", "有时候"], "score": 1}, {"value": "2", "label": "经常", "keywords": ["经常", "挺多"], "score": 2, "abnormal": "LOW"}, {"value": "3", "label": "几乎每天", "keywords": ["每天", "天天"], "score": 3, "abnormal": "MEDIUM", "tip": "焦虑明显"}], "scored": true}, {"code": "baby", "title": "新生儿情况", "type": "SINGLE", "varCode": "newborn_status", "ask": "宝宝吃奶、睡觉、黄疸怎么样？", "options": [{"value": "1", "label": "正常", "keywords": ["挺好", "正常", "都好"]}, {"value": "2", "label": "黄疸明显/吃奶差", "keywords": ["黄", "吃奶少", "不爱吃"], "abnormal": "MEDIUM", "tip": "新生儿需儿科评估"}, {"value": "3", "label": "发热/抽搐/精神差", "keywords": ["发烧", "抽", "没精神", "哭不出"], "abnormal": "HIGH", "tip": "新生儿急症，立即就诊"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '恶露、切口、哺乳、产后情绪筛查（自编条目，非 EPDS 原文）、新生儿情况', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000111, '肿瘤化疗后随访', 'FOLLOWUP', 'Z51.1,C', '您好，这里是{hospital}肿瘤科随访中心，我是智能随访助手。本次通话将被录音。', '请按时复查血常规，发热请立即就医，再见！', '[{"code": "fever", "title": "化疗后是否发热", "type": "YESNO", "varCode": "fever", "ask": "这次化疗后有没有发烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热", "烧"], "abnormal": "HIGH", "tip": "化疗后发热，警惕粒缺伴感染，立即就诊"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不烧"]}]}, {"code": "nausea", "title": "恶心呕吐程度", "type": "SINGLE", "varCode": "nausea_vomit", "ask": "恶心呕吐厉害吗？能吃东西吗？", "options": [{"value": "0", "label": "无", "keywords": ["没有", "不恶心"], "score": 0}, {"value": "1", "label": "轻度能进食", "keywords": ["有点恶心", "能吃"], "score": 1}, {"value": "2", "label": "明显影响进食", "keywords": ["吃不下", "吐了几次"], "score": 2, "abnormal": "LOW"}, {"value": "3", "label": "频繁呕吐无法进食", "keywords": ["一直吐", "喝水都吐", "吃不了"], "score": 3, "abnormal": "HIGH", "tip": "重度呕吐，脱水风险"}], "scored": true}, {"code": "diarrhea", "title": "腹泻", "type": "SINGLE", "varCode": "diarrhea", "ask": "大便怎么样，有没有拉肚子？一天几次？", "options": [{"value": "0", "label": "正常", "keywords": ["正常", "没有"], "score": 0}, {"value": "1", "label": "每天少于4次", "keywords": ["两三次", "有点稀"], "score": 1}, {"value": "2", "label": "每天4-6次", "keywords": ["四五次", "好几次"], "score": 2, "abnormal": "MEDIUM"}, {"value": "3", "label": "每天7次以上", "keywords": ["七八次", "止不住", "很多次"], "score": 3, "abnormal": "HIGH", "tip": "重度腹泻"}], "scored": true}, {"code": "mouth", "title": "口腔溃疡", "type": "YESNO", "varCode": "mucositis", "ask": "嘴里有没有起溃疡、疼得吃不下？", "options": [{"value": "1", "label": "是/有", "keywords": ["溃疡", "口腔疼", "嘴烂"], "abnormal": "LOW", "tip": "口腔黏膜炎"}, {"value": "0", "label": "否/没有", "keywords": ["没有"]}]}, {"code": "blood", "title": "血常规复查", "type": "SINGLE", "varCode": "cbc_followup", "ask": "医生交代化疗后查血常规，查了吗？结果怎么样？", "options": [{"value": "1", "label": "已查正常", "keywords": ["正常", "查了没事"]}, {"value": "2", "label": "已查异常", "keywords": ["白细胞低", "血小板低", "不正常"], "abnormal": "MEDIUM", "tip": "骨髓抑制，评估升白/输注"}, {"value": "3", "label": "未复查", "keywords": ["没查", "还没去"], "abnormal": "LOW", "tip": "未按时复查血常规"}]}, {"code": "fatigue", "title": "乏力程度", "type": "SCALE", "varCode": "fatigue_nrs", "ask": "累不累？0 到 10 分打个分。", "min": 0, "max": 6, "abnormalLevel": "LOW"}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '化疗不良反应分级、粒缺发热预警、复查依从', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000112, '儿科出院随访', 'FOLLOWUP', 'J18,J20,J21,A09', '您好，这里是{hospital}儿科随访中心，我是智能随访助手，请问是孩子的家长吗？本次通话将被录音。', '祝宝宝早日康复，再见！', '[{"code": "fever", "title": "出院后是否发热", "type": "YESNO", "varCode": "fever", "ask": "孩子出院后有没有发烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热"], "abnormal": "MEDIUM", "tip": "患儿发热"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不烧"]}]}, {"code": "max_temp", "title": "最高体温", "type": "NUMBER", "varCode": "fever_max_temp", "ask": "最高烧到多少度？", "unit": "℃", "min": 35, "max": 38.5, "abnormalLevel": "MEDIUM", "dependsOn": "fever", "dependsValues": ["1"]}, {"code": "eat", "title": "进食精神", "type": "SINGLE", "varCode": "feeding_spirit", "ask": "孩子吃饭、精神状态怎么样？", "options": [{"value": "1", "label": "正常", "keywords": ["正常", "挺好", "能吃能玩"]}, {"value": "2", "label": "稍差", "keywords": ["不太爱吃", "有点蔫"], "abnormal": "LOW"}, {"value": "3", "label": "明显差/嗜睡", "keywords": ["不吃", "没精神", "一直睡", "叫不醒"], "abnormal": "HIGH", "tip": "患儿精神差，立即就诊"}]}, {"code": "med", "title": "是否按医嘱服药", "type": "YESNO", "varCode": "med_adherence", "ask": "出院带的药，现在每天都按时按量在吃吗？", "options": [{"value": "1", "label": "按时服药", "keywords": ["按时", "一直吃", "每天吃", "吃着呢", "在吃", "都吃了", "天天吃", "一顿没落", "没断过"]}, {"value": "0", "label": "未按时/已停药", "keywords": ["停了", "没吃", "忘了吃", "断了", "吃完了", "不吃", "有时候忘", "自己减了", "会忘", "减了", "减量", "没怎么吃"], "abnormal": "MEDIUM", "tip": "服药依从性差，需药学/医生干预", "educationIds": ["1890000000000000309"]}]}, {"code": "cough", "title": "咳嗽/喘息", "type": "SINGLE", "varCode": "cough", "ask": "还咳嗽或者喘吗？", "options": [{"value": "1", "label": "无", "keywords": ["不咳", "没有", "好了"]}, {"value": "2", "label": "偶有咳嗽", "keywords": ["偶尔", "有点咳"]}, {"value": "3", "label": "咳喘加重", "keywords": ["喘", "呼吸快", "加重"], "abnormal": "MEDIUM", "tip": "呼吸道症状加重"}]}, {"code": "revisit", "title": "是否知晓复诊时间", "type": "YESNO", "varCode": "revisit_aware", "ask": "医生说的复诊时间还记得吗？", "options": [{"value": "1", "label": "记得", "keywords": ["记得", "知道"]}, {"value": "0", "label": "不清楚", "keywords": ["不记得", "忘了"], "abnormal": "LOW", "tip": "告知复诊安排"}]}, {"code": "other", "title": "其他不适或诉求", "type": "TEXT", "varCode": "other_concern", "ask": "最后，您还有什么不舒服，或者想让医生知道的吗？", "required": false}]', 1, '0', '发热、精神进食、用药、呼吸道症状', '0', 1761000000000000103, 1761100000000000001, now());

-- ---------------- 预置宣教（原创内容） ----------------
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000301, '出院后为什么一定要按时吃药', '用药指导', '', '擅自停药或减药是出院后病情反复的常见原因。', '<h3>不要自行停药</h3><p>很多慢病药物需要长期服用，症状好转不代表可以停药。停药后病情可能在几天到几周内反弹，甚至比之前更重。</p><h3>忘记吃药怎么办</h3><p>想起来时如果离下次服药时间还远，可以补服；如果快到下次服药时间，就跳过这一次，<b>不要一次吃两倍剂量</b>。</p><h3>小技巧</h3><ul><li>使用分格药盒，按早中晚分好</li><li>手机设置服药闹钟</li><li>药快吃完前一周预约复诊或开药</li></ul><p>如果因为价格、副作用等原因不想继续吃，请先和医生沟通，医生可以调整方案。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000302, '卒中后居家康复锻炼要点', '康复锻炼', 'I63,I61', '发病后 3–6 个月是康复的黄金期。', '<h3>每天坚持，循序渐进</h3><p>康复训练贵在每天坚持，每次以不感到明显疲劳为宜。</p><ul><li>床上：翻身、桥式运动</li><li>坐位：坐位平衡、上肢够物</li><li>站立与行走：扶稳再练，防跌倒</li></ul><h3>出现以下情况立即就医</h3><p>突然嘴歪、说话不清、一侧肢体无力加重、剧烈头痛——请立即拨打 120。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000303, '低血糖的识别与处理', '疾病知识', 'E11', '心慌、手抖、出冷汗、饥饿感，可能是低血糖。', '<h3>怎么识别</h3><p>心慌、手抖、出冷汗、头晕、强烈饥饿感，严重时意识模糊。</p><h3>怎么处理</h3><ol><li>立即测血糖（低于 3.9 mmol/L 即为低血糖）</li><li>吃 15 克左右的糖：半杯果汁或 3–4 块方糖</li><li>15 分钟后复测，未恢复再重复一次</li></ol><p>反复出现低血糖请尽快就诊，医生需要调整降糖方案。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000304, '糖尿病足的日常护理', '疾病知识', 'E11', '每天看脚、洗脚、擦干，小伤口也要重视。', '<ul><li>每天检查双脚，包括脚趾缝和脚底</li><li>温水洗脚（低于 37℃），洗后擦干</li><li>不要赤脚走路，选择宽松透气的鞋</li><li>剪趾甲平剪，不要剪太深</li></ul><p>发现破皮、水泡、发黑或伤口迟迟不愈合，请尽快到医院就诊。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000305, '家庭血压测量方法', '疾病知识', 'I10', '正确测量才能准确评估降压效果。', '<ul><li>测量前安静坐 5 分钟，30 分钟内不吸烟、不喝咖啡</li><li>袖带与心脏同高，下缘在肘窝上 2–3 厘米</li><li>早晚各测一次，每次测 2 遍取平均</li><li>记录下来，复诊时带给医生</li></ul><p>家庭血压一般应低于 135/85 mmHg，具体目标请遵医嘱。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000306, '心衰患者每日自我监测', '疾病知识', 'I50', '每天称体重是发现心衰加重最简单的方法。', '<h3>每天早上称体重</h3><p>晨起排尿后、早饭前称重。<b>3 天内体重增加 1 公斤（2 斤）以上</b>，可能是体内水分潴留，请联系医生。</p><h3>控制饮水和盐</h3><p>按医生要求限制饮水，少吃咸菜、腌制品。</p><h3>警惕信号</h3><p>夜里憋醒、不能平躺、腿肿加重，请及时就诊。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000307, '吸入装置的正确使用', '用药指导', 'J44,J45', '吸入药用不对，效果会大打折扣。', '<ol><li>先呼气，把肺里的气呼出来（不要对着吸嘴呼）</li><li>含紧吸嘴，按要求快速或缓慢深吸气</li><li>屏气 5–10 秒再慢慢呼出</li><li>含激素的吸入剂用完后要漱口</li></ol><p>不确定自己用得对不对，复诊时可以请医生或药师现场演示。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000308, '哺乳期乳房护理', '康复锻炼', 'O80', '按需哺乳、及时排空，是预防乳腺炎的关键。', '<ul><li>按需哺乳，两侧交替</li><li>宝宝含接要含住大部分乳晕</li><li>乳房胀痛时可以先热敷再哺乳或吸出</li></ul><p>出现乳房红肿、硬块伴发热，请及时到医院就诊。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000309, '儿童用药小贴士', '用药指导', '', '按体重给药，量具要准确。', '<ul><li>使用药物自带的量杯或滴管，不要用家用汤匙</li><li>不要把药混入奶瓶中</li><li>疗程未结束不要自行停药，尤其是抗生素</li></ul><p>如果孩子服药后出现皮疹、呕吐或精神差，请及时联系医生。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, diag_codes, summary, content, status, content_type, create_dept, create_by, create_time) values(1890000000000000310, '出院后饮食建议', '饮食营养', '', '清淡、均衡、少盐少油。', '<p>出院后饮食以清淡、易消化为主，保证优质蛋白（鱼、蛋、奶、豆制品），多吃蔬菜水果，少盐少油少糖，戒烟限酒。有特殊饮食要求的疾病请遵医嘱。</p>', '0', 'ARTICLE', 1761000000000000103, 1761100000000000001, now());

-- ---------------- 围术期疼痛 PMT 知识库（原创科普内容，可按德尔菲结果修订） ----------------
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000401, '术后疼痛没控制好，会带来哪些影响？', '疾病知识', '疼痛不只是“忍一忍”，还会影响恢复。', '<p>术后疼痛如果长时间得不到控制，会让人睡不好、吃不下，不敢咳嗽和下床活动。</p><p>不敢咳嗽，痰排不出来，容易发生肺部感染；长时间卧床，下肢血栓的风险会增加；部分人疼痛持续较久，可能发展为慢性疼痛。</p><p>所以，把疼痛控制好，是顺利康复的重要一环，而不是可有可无。</p>', '0', 'SEVERITY', null, 'ALL', -3, 14, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000402, '术后什么时候最疼？哪些人更容易疼？', '疾病知识', '术后 24～48 小时通常是疼痛最明显的阶段。', '<p>大多数手术后，<b>24～48 小时</b>是疼痛最明显的时候，之后会逐渐减轻。</p><p>以下情况更容易感到明显疼痛：手术创伤较大（如关节置换、开腹、开胸手术）；术前就比较紧张、焦虑；平时就有慢性疼痛；对疼痛比较敏感。</p><p>如果您属于这些情况，更需要提前了解应对方法，并及时告诉医护人员。</p>', '0', 'VULNERABILITY', null, 'ALL', -3, 7, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000403, '按时用止痛药，比“疼得受不了再用”更有效', '用药指导', '规律镇痛可以让疼痛保持在较低水平。', '<p>疼痛一旦变得很剧烈，再用药往往需要更大剂量、更长时间才能压下去。</p><p>按照医生的方案<b>规律、按时</b>使用止痛药，可以让疼痛一直保持在可以接受的水平，睡得好、能活动、恢复更快。</p><p>具体用药种类和剂量由医生决定，请不要自行加量或停药。</p>', '0', 'RESPONSE_EFFICACY', null, 'POST', 0, 14, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000404, '不吃药也能缓解疼痛的小方法', '康复锻炼', '深呼吸、调整体位、转移注意力，都能帮上忙。', '<ul><li><b>缓慢深呼吸</b>：用鼻子慢慢吸气 4 秒，停 2 秒，再用嘴慢慢呼气 6 秒，重复 5～10 次。</li><li><b>调整体位</b>：用枕头垫高或支撑手术部位，减少牵拉。</li><li><b>冷敷</b>：医生允许时，可在伤口周围（不直接接触伤口）冷敷 15～20 分钟。</li><li><b>转移注意力</b>：听音乐、聊天、看视频。</li></ul><p>这些方法可以和止痛药一起使用，效果更好。</p>', '0', 'RESPONSE_EFFICACY', null, 'POST', 0, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000405, '学会给自己的疼痛打分（0～10 分）', '康复锻炼', '准确说出疼痛分数，医护才能更好地帮您。', '<p>0 分表示完全不痛，10 分表示能想象到的最剧烈的疼痛。</p><ul><li>1～3 分：轻度疼痛，不影响睡眠</li><li>4～6 分：中度疼痛，影响睡眠或活动</li><li>7～10 分：重度疼痛，难以忍受</li></ul><p><b>超过 4 分，或者疼痛影响睡觉、咳嗽、下床，就请告诉护士。</b>您也可以在本页面的“疼痛打卡”里每天记录，医护人员能看到变化趋势。</p>', '0', 'SELF_EFFICACY', null, 'ALL', -3, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000406, '镇痛泵怎么用？', '用药指导', '感觉疼痛加重时按一下，设备会自动控制安全剂量。', '<p>如果您使用了自控镇痛泵：</p><ol><li>感觉疼痛开始加重时，按一下按钮；</li><li>按下后需要几分钟起效，不用连续按；</li><li>泵内设置了安全锁定时间，短时间内多按也不会过量。</li></ol><p>如果按了之后仍然很疼，或出现明显恶心、头晕、嗜睡，请及时呼叫护士。</p>', '0', 'SELF_EFFICACY', null, 'POST', 0, 3, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000407, '咳嗽、翻身时怎样保护伤口、减轻疼痛', '康复锻炼', '用手或枕头按住伤口再咳嗽。', '<p><b>咳嗽时</b>：双手或抱一个枕头轻轻按压在伤口上，深吸一口气后用力咳出。</p><p><b>翻身时</b>：先屈膝，再用手扶住床栏，身体整体慢慢转向一侧，不要扭腰。</p><p><b>下床时</b>：先侧身、用手撑起坐在床边，坐稳 1～2 分钟不头晕再站起来，第一次下床请有人陪同。</p>', '0', 'SELF_EFFICACY', null, 'POST', 0, 14, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000408, '止痛药会成瘾吗？', '用药指导', '按医嘱短期用于术后镇痛，成瘾的情况非常少见。', '<p>很多人因为担心“上瘾”而选择忍痛。实际上，在医生指导下、<b>短期用于手术后镇痛</b>，发生成瘾的情况非常少见。</p><p>随着伤口愈合，医生会逐渐减少止痛药。真正需要注意的是：不要自行加量、不要长期自行购买使用。</p><p>忍痛带来的影响（睡不好、不敢活动、恢复慢）往往比合理用药的风险更大。</p>', '0', 'RESPONSE_COST', null, 'ALL', -3, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000409, '用了止痛药恶心、便秘怎么办？', '用药指导', '常见副作用大多可以预防和处理。', '<p><b>恶心</b>：少量多餐，避免油腻；如果明显，请告诉护士，可以使用止吐药。</p><p><b>便秘</b>：多喝水、多吃蔬菜水果，在允许时尽早下床活动；必要时医生会给通便药。</p><p><b>头晕、嗜睡</b>：起身动作放慢，有人陪同；严重时及时告诉护士。</p><p>出现副作用不代表要停止镇痛，告诉医护人员，往往通过调整方案就能解决。</p>', '0', 'RESPONSE_COST', null, 'POST', 0, 14, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000410, '告诉护士“我疼”，不是在添麻烦', '心理支持', '评估和处理疼痛，本来就是护士的重要工作。', '<p>有的患者怕麻烦医护人员，或觉得“男子汉应该忍着”。</p><p>其实，疼痛评估和镇痛是住院期间常规的护理内容，护士需要知道您的真实感受，才能调整方案。</p><p>主动说出“我现在疼，大概 X 分”，是对自己负责，也能帮助医护人员更好地照顾您。</p>', '0', 'RESPONSE_COST', null, 'POST', 0, 7, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000411, '术后早期下床活动：怎么做更安全', '康复锻炼', '在疼痛控制良好的情况下尽早活动，有助于预防并发症。', '<p>在医生允许、疼痛控制在可以接受的范围内时，尽早下床活动能减少血栓和肺部感染，帮助肠道恢复。</p><p>建议在用止痛药起效后（约 30～60 分钟）再进行活动，循序渐进：床上活动 → 床边坐 → 站立 → 室内行走。</p>', '0', 'RESPONSE_EFFICACY', null, 'POST', 0, 7, 'VIDEO', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000412, '关节置换术后：功能锻炼与疼痛管理', '康复锻炼', '锻炼前 30 分钟用药，锻炼后冷敷。', '<p>关节置换术后需要尽早开始功能锻炼。可以在锻炼前约 30 分钟按医嘱使用止痛药，锻炼后冷敷 15～20 分钟，减轻肿胀和疼痛。</p><p>常用动作：踝泵运动、股四头肌收缩、直腿抬高、屈膝练习。每个动作的次数请按康复师的要求逐步增加。</p>', '0', 'SELF_EFFICACY', '骨科', 'POST', 0, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000413, '术前紧张、害怕疼，怎么调整心情？', '心理支持', '了解流程、练习放松，是缓解紧张最有效的方法。', '<p>手术前紧张、睡不好是非常正常的反应。</p><ul><li>提前了解手术和镇痛的流程，未知越少，担心越少；</li><li>每天练习 2～3 次缓慢深呼吸或放松训练；</li><li>把担心的问题写下来，在查房时问医生；</li><li>和家人聊一聊，说出自己的感受。</li></ul><p>现代镇痛方法已经很成熟，大多数术后疼痛都可以被控制在可以接受的范围内。</p>', '0', 'SELF_EFFICACY', null, 'PRE', -7, 0, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000414, '一个患者的故事：从“硬扛”到“会管理”', '心理支持', '学会表达疼痛和规律用药后，恢复明显顺利了。', '<p>王阿姨做完手术第一天，觉得疼是正常的，一直忍着不说，结果整晚没睡，第二天也不敢下床。</p><p>责任护士教她用 0～10 分给疼痛打分，并告诉她按时用药是安全的。之后她每次疼到 4 分就告诉护士，同时练习深呼吸。</p><p>第三天，她已经能在走廊慢慢走几圈了。她说：“原来疼痛是可以管理的，不用硬扛。”</p><p>（本故事为科普改编）</p>', '0', 'SELF_EFFICACY', null, 'POST', 0, 14, 'STORY', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000415, '睡不好会让疼痛更明显：改善睡眠的方法', '心理支持', '疼痛和睡眠互相影响。', '<p>睡眠不足会让人对疼痛更敏感。睡前可以：调暗灯光、减少看手机；做几分钟深呼吸；在睡前按医嘱使用止痛药，避免夜里疼醒。如果连续几晚睡不好，请告诉医生。</p>', '0', 'RESPONSE_EFFICACY', null, 'POST', 0, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, surgery_types, phase, day_from, day_to, content_type, create_dept, create_by, create_time) values(1890000000000000416, '出院后还疼，怎么办？', '用药指导', '出院后疼痛一般会逐渐减轻。', '<p>出院后，伤口疼痛一般会一天比一天轻。请按出院医嘱使用止痛药，并继续每天在本页面记录疼痛分数。</p><p>如果疼痛突然加重、伤口红肿流脓、发热，或者止痛药用了也不缓解，请及时到医院就诊。</p>', '0', 'RESPONSE_EFFICACY', null, 'POST', 2, 30, 'ARTICLE', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000431, '疼到几分需要告诉护士？', '常见问答', null, '<p>一般超过 4 分，或者疼痛影响睡觉、咳嗽、下床时，就应该告诉护士。</p>', '0', 'SELF_EFFICACY', 'ALL', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000432, '镇痛泵按多了会不会过量？', '常见问答', null, '<p>不会。镇痛泵设置了单次剂量和锁定时间，短时间内多次按压不会额外给药，可以放心按需使用。</p>', '0', 'RESPONSE_COST', 'POST', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000433, '术后多久可以下床？', '常见问答', null, '<p>多数手术在医生允许后，术后第 1 天即可在协助下床边站立或行走，具体请遵医嘱。</p>', '0', 'RESPONSE_EFFICACY', 'POST', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000434, '止痛药吃多久会成瘾？', '常见问答', null, '<p>在医生指导下短期用于术后镇痛，成瘾非常少见。随着伤口愈合，医生会逐步减量。</p>', '0', 'RESPONSE_COST', 'ALL', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000435, '咳嗽时伤口疼怎么办？', '常见问答', null, '<p>咳嗽前用双手或枕头按压伤口，深吸气后再咳，可以明显减轻疼痛。</p>', '0', 'SELF_EFFICACY', 'POST', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000436, '不吃止痛药硬扛有什么坏处？', '常见问答', null, '<p>硬扛疼痛会影响睡眠和活动，增加肺部感染、血栓等风险，还可能让恢复变慢。</p>', '0', 'SEVERITY', 'ALL', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000437, '手术前紧张睡不着怎么办？', '常见问答', null, '<p>可以练习缓慢深呼吸、听舒缓音乐；把担心的问题写下来问医生。如果连续失眠，可以告诉医生。</p>', '0', 'SELF_EFFICACY', 'PRE', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_education (id, title, category, summary, content, status, pmt_dimension, phase, content_type, create_dept, create_by, create_time) values(1890000000000000438, '止痛药有哪些副作用？', '常见问答', null, '<p>常见的有恶心、便秘、头晕、嗜睡，大多可以预防和处理。出现不适请告诉护士，通常调整方案即可。</p>', '0', 'RESPONSE_COST', 'POST', 'QA', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000113, '围术期疼痛评估（研究）', 'SCALE', '', '您好，这里是{hospital}疼痛随访，我是智能随访助手。', '感谢您的配合，祝您早日康复！', '[{"code": "nrs_rest", "title": "静息时疼痛（NRS）", "type": "SCALE", "varCode": "nrs_rest", "ask": "现在躺着或坐着不动的时候，疼痛有几分？0 到 10 分。", "min": 0, "max": 3, "abnormalLevel": "MEDIUM", "abnormalTip": "静息疼痛≥4分，评估镇痛方案"}, {"code": "nrs_move", "title": "活动时疼痛（NRS）", "type": "SCALE", "varCode": "nrs_activity", "ask": "咳嗽、翻身或者走动的时候，疼痛有几分？", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "活动痛≥7分，影响康复"}, {"code": "nrs_worst", "title": "过去 24 小时最痛（NRS）", "type": "SCALE", "varCode": "nrs_worst_24h", "ask": "过去 24 小时里，最疼的时候有几分？"}, {"code": "adherence", "title": "镇痛药物使用情况", "type": "SINGLE", "varCode": "analgesic_adherence", "ask": "止痛的药或者镇痛泵，是按医生要求规律用的，还是疼的时候才用？", "options": [{"value": "1", "label": "按医嘱规律使用", "keywords": ["按时", "规律", "按医生说的", "一直在用"]}, {"value": "2", "label": "疼痛时才使用", "keywords": ["疼的时候才", "疼了才用", "忍不住才"], "abnormal": "LOW", "tip": "按需未规律使用，关注镇痛依从性"}, {"value": "3", "label": "基本未使用", "keywords": ["没用", "不用", "不吃", "硬扛", "忍着"], "abnormal": "MEDIUM", "tip": "拒用镇痛药，了解原因并宣教"}]}, {"code": "barrier", "title": "未规律用药的原因", "type": "MULTI", "varCode": "analgesic_barrier", "ask": "没有按时用止痛药，主要是因为什么呢？", "dependsOn": "adherence", "dependsValues": ["2", "3"], "required": false, "options": [{"value": "1", "label": "担心成瘾", "keywords": ["成瘾", "上瘾"]}, {"value": "2", "label": "担心副作用", "keywords": ["副作用", "恶心", "便秘"]}, {"value": "3", "label": "不想麻烦医护", "keywords": ["麻烦", "不好意思"]}, {"value": "4", "label": "觉得能忍", "keywords": ["能忍", "忍得住", "不严重"]}, {"value": "9", "label": "其他", "keywords": ["其他"]}]}, {"code": "side", "title": "镇痛相关不良反应", "type": "MULTI", "varCode": "analgesic_side_effect", "ask": "有没有恶心呕吐、头晕、便秘、皮肤瘙痒这些情况？", "options": [{"value": "0", "label": "无", "keywords": ["没有", "都没有"]}, {"value": "1", "label": "恶心呕吐", "keywords": ["恶心", "吐"]}, {"value": "2", "label": "头晕嗜睡", "keywords": ["头晕", "想睡", "晕"]}, {"value": "3", "label": "便秘", "keywords": ["便秘", "大便不通", "拉不出"]}, {"value": "4", "label": "瘙痒", "keywords": ["痒"]}]}, {"code": "sleep", "title": "疼痛对睡眠的影响", "type": "SCALE", "varCode": "pain_sleep_interference", "ask": "疼痛影响睡觉的程度，0 分是不影响，10 分是完全睡不着，您打几分？", "min": 0, "max": 6, "abnormalLevel": "LOW"}, {"code": "self_eff", "title": "疼痛自我管理信心", "type": "SCALE", "varCode": "pain_self_efficacy", "ask": "您有多大信心自己能把疼痛管理好？0 分完全没信心，10 分非常有信心。"}, {"code": "satisfaction", "title": "对疼痛管理的满意度", "type": "SINGLE", "varCode": "pain_mgmt_satisfaction", "ask": "您对这次住院期间的疼痛管理满意吗？", "options": [{"value": "5", "label": "非常满意", "keywords": ["非常满意", "很满意"], "score": 5}, {"value": "4", "label": "满意", "keywords": ["满意", "挺好"], "score": 4}, {"value": "3", "label": "一般", "keywords": ["一般", "还行"], "score": 3}, {"value": "2", "label": "不满意", "keywords": ["不满意"], "score": 2, "abnormal": "LOW"}, {"value": "1", "label": "非常不满意", "keywords": ["非常不满意", "很差"], "score": 1, "abnormal": "MEDIUM"}], "scored": false}]', 1, '0', 'NRS 静息/活动/最痛、镇痛依从性及原因、不良反应、睡眠影响、自我效能、满意度', '0', 1761000000000000103, 1761100000000000001, now());

-- ---------------- 量表库与慢性腰痛身心共病筛查（PHQ-9/GAD-7 免费使用；红旗征、基线调查为自编条目；ODI 需授权） ----------------
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000114, 'PHQ-9 抑郁筛查量表', 'SCALE', '', null, null, '[{"code": "phq1", "title": "过去两周，做事时提不起劲或没有兴趣", "type": "SINGLE", "varCode": "phq9_1", "ask": "过去两周，您有没有做事时提不起劲或没有兴趣？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq2", "title": "过去两周，感到心情低落、沮丧或绝望", "type": "SINGLE", "varCode": "phq9_2", "ask": "过去两周，您有没有感到心情低落、沮丧或绝望？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq3", "title": "过去两周，入睡困难、睡不安稳或睡眠过多", "type": "SINGLE", "varCode": "phq9_3", "ask": "过去两周，您有没有入睡困难、睡不安稳或睡眠过多？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq4", "title": "过去两周，感觉疲倦或没有活力", "type": "SINGLE", "varCode": "phq9_4", "ask": "过去两周，您有没有感觉疲倦或没有活力？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq5", "title": "过去两周，食欲不振或吃太多", "type": "SINGLE", "varCode": "phq9_5", "ask": "过去两周，您有没有食欲不振或吃太多？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq6", "title": "过去两周，觉得自己很糟，或觉得自己很失败，或让自己或家人失望", "type": "SINGLE", "varCode": "phq9_6", "ask": "过去两周，您有没有觉得自己很糟，或觉得自己很失败，或让自己或家人失望？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq7", "title": "过去两周，对事物专注有困难，例如阅读报纸或看电视时", "type": "SINGLE", "varCode": "phq9_7", "ask": "过去两周，您有没有对事物专注有困难，例如阅读报纸或看电视时？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq8", "title": "过去两周，动作或说话速度缓慢到别人已经察觉？或正好相反——烦躁或坐立不安、动来动去的情况更胜于平常", "type": "SINGLE", "varCode": "phq9_8", "ask": "过去两周，您有没有动作或说话速度缓慢到别人已经察觉？或正好相反——烦躁或坐立不安、动来动去的情况更胜于平常？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq9", "title": "过去两周，有不如死掉或用某种方式伤害自己的念头", "type": "SINGLE", "varCode": "phq9_9", "ask": "过去两周，您有没有有不如死掉或用某种方式伤害自己的念头？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1, "abnormal": "HIGH", "tip": "存在自伤 / 轻生念头，立即评估自杀风险并启动危机干预与绿色通道"}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2, "abnormal": "HIGH", "tip": "存在自伤 / 轻生念头，立即评估自杀风险并启动危机干预与绿色通道"}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3, "abnormal": "HIGH", "tip": "存在自伤 / 轻生念头，立即评估自杀风险并启动危机干预与绿色通道"}], "scored": true}]', '[{"min": 0, "max": 4, "label": "无抑郁症状"}, {"min": 5, "max": 9, "label": "轻度"}, {"min": 10, "max": 14, "label": "中度", "level": "MEDIUM", "tip": "中度抑郁症状，建议综合评估与心理干预"}, {"min": 15, "max": 19, "label": "中重度", "level": "HIGH", "tip": "中重度抑郁症状，建议上转精神心理专科"}, {"min": 20, "max": 27, "label": "重度", "level": "HIGH", "tip": "重度抑郁症状，建议绿色通道上转精神心理专科"}]', 1, '0', 'Kroenke 等编制，免费使用；第 9 题阳性即触发高危预警', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000115, 'GAD-7 焦虑筛查量表', 'SCALE', '', null, null, '[{"code": "gad1", "title": "过去两周，感觉紧张、焦虑或急切", "type": "SINGLE", "varCode": "gad7_1", "ask": "过去两周，您有没有感觉紧张、焦虑或急切？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad2", "title": "过去两周，不能够停止或控制担忧", "type": "SINGLE", "varCode": "gad7_2", "ask": "过去两周，您有没有不能够停止或控制担忧？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad3", "title": "过去两周，对各种各样的事情担忧过多", "type": "SINGLE", "varCode": "gad7_3", "ask": "过去两周，您有没有对各种各样的事情担忧过多？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad4", "title": "过去两周，很难放松下来", "type": "SINGLE", "varCode": "gad7_4", "ask": "过去两周，您有没有很难放松下来？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad5", "title": "过去两周，由于不安而无法静坐", "type": "SINGLE", "varCode": "gad7_5", "ask": "过去两周，您有没有由于不安而无法静坐？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad6", "title": "过去两周，变得容易烦恼或急躁", "type": "SINGLE", "varCode": "gad7_6", "ask": "过去两周，您有没有变得容易烦恼或急躁？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "gad7", "title": "过去两周，感到似乎将有可怕的事情发生而害怕", "type": "SINGLE", "varCode": "gad7_7", "ask": "过去两周，您有没有感到似乎将有可怕的事情发生而害怕？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}]', '[{"min": 0, "max": 4, "label": "无焦虑症状"}, {"min": 5, "max": 9, "label": "轻度"}, {"min": 10, "max": 14, "label": "中度", "level": "MEDIUM", "tip": "中度焦虑症状，建议综合评估与心理干预"}, {"min": 15, "max": 21, "label": "重度", "level": "HIGH", "tip": "重度焦虑症状，建议上转精神心理专科"}]', 1, '0', 'Spitzer 等编制，免费使用', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000116, '腰痛 VAS 评分', 'SCALE', '', null, null, '[{"code": "vas", "title": "腰痛程度（VAS 0-10）", "type": "SCALE", "varCode": "vas_pain", "ask": "过去一周，腰痛平均有多严重？0 分不痛，10 分最痛。", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "重度腰痛，建议专科评估镇痛方案", "scored": true}, {"code": "vas_worst", "title": "过去一周腰痛最严重时（0-10）", "type": "SCALE", "varCode": "vas_worst", "ask": "过去一周最疼的时候有几分？"}, {"code": "duration", "title": "腰痛持续时间", "type": "NUMBER", "varCode": "lbp_duration_month", "ask": "腰痛大概持续多久了？按月算。", "unit": "月"}, {"code": "radiate", "title": "是否伴有下肢放射痛或麻木", "type": "YESNO", "varCode": "radicular", "ask": "腰痛会不会往腿上放射，或者腿发麻？", "options": [{"value": "1", "label": "是/有", "keywords": ["放射", "腿麻", "腿疼", "串到腿"]}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会"]}]}]', null, 1, '0', '视觉模拟评分及腰痛特征', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000117, '腰痛红旗征筛查', 'FOLLOWUP', '', null, null, '[{"code": "rf_night", "title": "夜间痛或休息时疼痛不缓解", "type": "YESNO", "varCode": "rf_night_pain", "ask": "晚上睡觉或者躺着休息的时候，腰会不会一直疼、不能缓解？", "options": [{"value": "1", "label": "是/有", "keywords": ["会", "疼", "睡不着"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_weight", "title": "近期不明原因体重明显下降", "type": "YESNO", "varCode": "rf_weight_loss", "ask": "最近几个月有没有不明原因瘦了很多？", "options": [{"value": "1", "label": "是/有", "keywords": ["瘦了", "掉秤", "体重下降"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_fever", "title": "伴有发热", "type": "YESNO", "varCode": "rf_fever", "ask": "腰痛的同时有没有发烧？", "options": [{"value": "1", "label": "是/有", "keywords": ["发烧", "发热"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_cancer", "title": "既往恶性肿瘤病史", "type": "YESNO", "varCode": "rf_cancer_history", "ask": "以前得过肿瘤或癌症吗？", "options": [{"value": "1", "label": "是/有", "keywords": ["肿瘤", "癌", "做过化疗"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_trauma", "title": "近期明显外伤（如跌倒、撞击）", "type": "YESNO", "varCode": "rf_trauma", "ask": "最近有没有摔倒或者受过外伤？", "options": [{"value": "1", "label": "是/有", "keywords": ["摔", "撞", "外伤", "跌倒"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_cauda", "title": "会阴部麻木或大小便控制障碍", "type": "YESNO", "varCode": "rf_cauda_equina", "ask": "有没有屁股周围发麻，或者大小便控制不住、解不出来？", "options": [{"value": "1", "label": "是/有", "keywords": ["麻", "控制不住", "失禁", "解不出"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_weak", "title": "下肢进行性无力", "type": "YESNO", "varCode": "rf_progressive_weakness", "ask": "腿是不是越来越没力气，走路越来越困难？", "options": [{"value": "1", "label": "是/有", "keywords": ["没力气", "无力", "走不动"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}, {"code": "rf_steroid", "title": "长期使用激素或免疫抑制剂", "type": "YESNO", "varCode": "rf_steroid", "ask": "有没有长期吃激素或者免疫抑制的药？", "options": [{"value": "1", "label": "是/有", "keywords": ["激素", "强的松", "免疫抑制"], "abnormal": "HIGH", "tip": "腰痛红旗征，需排除严重脊柱病变，建议绿色通道上转专科"}, {"value": "0", "label": "否/没有", "keywords": ["没有", "不会", "无"]}]}]', null, 1, '0', '任一阳性即提示严重脊柱病变风险，触发绿色通道', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000118, '慢性腰痛基线调查（生物-心理-社会）', 'FOLLOWUP', '', null, null, '[{"code": "height", "title": "身高", "type": "NUMBER", "varCode": "height_cm", "ask": "您身高多少厘米？", "unit": "cm"}, {"code": "weight", "title": "体重", "type": "NUMBER", "varCode": "weight_kg", "ask": "体重多少公斤？", "unit": "kg"}, {"code": "live_alone", "title": "是否独居", "type": "YESNO", "varCode": "live_alone", "ask": "您现在是一个人住吗？", "options": [{"value": "1", "label": "独居", "keywords": ["一个人", "独居", "自己住"]}, {"value": "0", "label": "与家人同住", "keywords": ["和家人", "老伴", "孩子", "一起住"]}]}, {"code": "support", "title": "遇到困难时能获得家人朋友帮助的程度", "type": "SINGLE", "varCode": "social_support", "ask": "遇到困难的时候，家人朋友能帮上忙吗？", "options": [{"value": "1", "label": "很少或没有", "keywords": ["没人", "很少", "没有"], "score": 1}, {"value": "2", "label": "有一些", "keywords": ["有一些", "偶尔"], "score": 2}, {"value": "3", "label": "比较多", "keywords": ["比较多", "挺多"], "score": 3}, {"value": "4", "label": "非常多", "keywords": ["非常多", "随叫随到", "很多"], "score": 4}]}, {"code": "sleep", "title": "近一个月睡眠质量", "type": "SINGLE", "varCode": "sleep_quality", "ask": "最近一个月睡眠怎么样？", "options": [{"value": "1", "label": "很好", "keywords": ["很好", "挺好"], "score": 1}, {"value": "2", "label": "较好", "keywords": ["还行", "较好"], "score": 2}, {"value": "3", "label": "较差", "keywords": ["不太好", "较差"], "score": 3}, {"value": "4", "label": "很差", "keywords": ["很差", "整夜睡不着", "失眠"], "score": 4}]}, {"code": "exercise", "title": "规律运动（每周≥3次、每次≥30分钟）", "type": "YESNO", "varCode": "regular_exercise", "ask": "平时每周会运动三次以上、每次半小时以上吗？", "options": [{"value": "1", "label": "是/有", "keywords": ["会", "有", "每天走"]}, {"value": "0", "label": "否/没有", "keywords": ["不", "没有", "很少"]}]}, {"code": "chronic", "title": "合并慢病数量（高血压、糖尿病等）", "type": "NUMBER", "varCode": "chronic_count", "ask": "除了腰痛，还有几种慢性病，比如高血压、糖尿病？"}, {"code": "analgesic", "title": "规律使用止痛药", "type": "YESNO", "varCode": "analgesic_use", "ask": "平时会经常吃止痛药吗？", "options": [{"value": "1", "label": "是/有", "keywords": ["吃", "经常", "每天"]}, {"value": "0", "label": "否/没有", "keywords": ["不吃", "没有", "很少"]}]}, {"code": "work", "title": "腰痛对日常活动的影响", "type": "SINGLE", "varCode": "activity_limit", "ask": "腰痛对做家务、出门等日常活动影响大吗？", "options": [{"value": "1", "label": "没有影响", "keywords": ["没影响", "不影响"], "score": 1}, {"value": "2", "label": "轻微影响", "keywords": ["有点", "轻微"], "score": 2}, {"value": "3", "label": "明显影响", "keywords": ["明显", "挺大"], "score": 3}, {"value": "4", "label": "无法进行", "keywords": ["干不了", "没法做", "不能"], "score": 4}]}]', null, 1, '0', '人口学、生活方式、社会支持、睡眠等建模候选变量（自编条目，可按课题调查表修改）', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000119, '慢性腰痛身心共病随访', 'FOLLOWUP', '', null, null, '[{"code": "vas", "title": "腰痛程度（VAS 0-10）", "type": "SCALE", "varCode": "vas_pain", "ask": "过去一周，腰痛平均有多严重？0 分不痛，10 分最痛。", "min": 0, "max": 6, "abnormalLevel": "MEDIUM", "abnormalTip": "重度腰痛，建议专科评估镇痛方案", "scored": true}, {"code": "func", "title": "腰痛对日常活动的影响", "type": "SINGLE", "varCode": "activity_limit", "ask": "最近腰痛对日常活动影响大吗？", "options": [{"value": "1", "label": "没有影响", "keywords": ["没影响", "不影响"], "score": 1}, {"value": "2", "label": "轻微影响", "keywords": ["有点", "轻微"], "score": 2}, {"value": "3", "label": "明显影响", "keywords": ["明显", "挺大"], "score": 3}, {"value": "4", "label": "无法进行", "keywords": ["干不了", "没法做", "不能"], "score": 4}]}, {"code": "phq1", "title": "过去两周，做事时提不起劲或没有兴趣", "type": "SINGLE", "varCode": "phq9_1", "ask": "过去两周，您有没有做事时提不起劲或没有兴趣？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "phq2", "title": "过去两周，感到心情低落、沮丧或绝望", "type": "SINGLE", "varCode": "phq9_2", "ask": "过去两周，您有没有感到心情低落、沮丧或绝望？是完全不会、好几天、一半以上的天数，还是几乎每天？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "anx", "title": "过去两周，感觉紧张、焦虑或无法停止担忧", "type": "SINGLE", "varCode": "gad2_any", "ask": "过去两周会不会经常紧张、担心停不下来？", "options": [{"value": "0", "label": "完全不会", "keywords": ["完全不会", "没有", "不会", "从来没有"], "score": 0}, {"value": "1", "label": "好几天", "keywords": ["好几天", "几天", "偶尔", "有时候"], "score": 1}, {"value": "2", "label": "一半以上的天数", "keywords": ["一半以上", "一半", "经常", "挺多"], "score": 2}, {"value": "3", "label": "几乎每天", "keywords": ["几乎每天", "每天", "天天", "一直"], "score": 3}], "scored": true}, {"code": "visit", "title": "是否按要求就诊或康复治疗", "type": "YESNO", "varCode": "treatment_adherence", "ask": "有没有按医生要求复诊或者做康复？", "options": [{"value": "1", "label": "是", "keywords": ["有", "去了", "按时"]}, {"value": "0", "label": "否", "keywords": ["没去", "没有", "没做"], "abnormal": "LOW", "tip": "未按要求复诊 / 康复"}]}, {"code": "other", "title": "其他需求", "type": "TEXT", "varCode": "other_concern", "ask": "还有什么需要我们帮忙的吗？", "required": false}]', null, 1, '0', '低 / 中风险人群社区随访：VAS、功能、PHQ-2、焦虑、依从性', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_form (id, form_name, form_type, diag_codes, opening_text, closing_text, items, score_rules, version, status, remark, del_flag, create_dept, create_by, create_time) values(1890000000000000120, 'ODI 功能障碍指数（待录入授权版本）', 'SCALE', '', null, null, '[{"code": "odi_note", "title": "（请按授权版本录入 ODI 10 个条目，每题 0-5 分，并开启“计入总分”）", "type": "TEXT", "varCode": "odi_note", "required": false}]', '[{"min": 0, "max": 20, "label": "轻度功能障碍"}, {"min": 21, "max": 40, "label": "中度功能障碍"}, {"min": 41, "max": 60, "label": "重度功能障碍", "level": "MEDIUM"}, {"min": 61, "max": 80, "label": "极重度功能障碍", "level": "HIGH"}, {"min": 81, "max": 100, "label": "卧床或功能严重受限", "level": "HIGH"}]', 1, '1', 'ODI 有版权，请取得授权后在设计器录入条目；分级规则已预置（按百分制）', '0', 1761000000000000103, 1761100000000000001, now());
insert into fu_risk_model (id, model_name, description, trigger_form_ids, intercept, variables, cut_medium, cut_high, plan_low, plan_medium, plan_high, auto_refer_high, refer_to_org, refer_to_dept, status, create_dept, create_by, create_time) values(1890000000000000501, '慢性腰痛焦虑抑郁共病风险模型（示例系数）', '【示例】系数仅用于演示流程，请替换为课题 LASSO-Logistic 建模结果与内部验证确定的截断值。触发：PHQ-9 或 GAD-7 完成后自动计算。', '1890000000000000114,1890000000000000115', -6.2, '[{"label": "PHQ-9 总分", "source": "FORM_SCORE", "formId": "1890000000000000114", "transform": "VALUE", "coef": 0.18}, {"label": "GAD-7 总分", "source": "FORM_SCORE", "formId": "1890000000000000115", "transform": "VALUE", "coef": 0.15}, {"label": "腰痛 VAS", "source": "ANSWER", "varCode": "vas_pain", "transform": "VALUE", "coef": 0.22}, {"label": "睡眠质量差（≥3）", "source": "ANSWER", "varCode": "sleep_quality", "transform": "GTE", "param": "3", "coef": 0.65}, {"label": "独居", "source": "ANSWER", "varCode": "live_alone", "transform": "EQUALS", "param": "1", "coef": 0.48}, {"label": "社会支持（1-4）", "source": "ANSWER", "varCode": "social_support", "transform": "VALUE", "coef": -0.35}, {"label": "年龄", "source": "AGE", "transform": "VALUE", "coef": 0.012}, {"label": "女性", "source": "GENDER_FEMALE", "transform": "VALUE", "coef": 0.3}]', 0.3, 0.6, 1890000000000000209, 1890000000000000210, 1890000000000000211, 'Y', '首都医科大学附属北京朝阳医院', '骨科 / 心理科', '0', 1761000000000000103, 1761100000000000001, now());

-- ---------------- 预置随访计划 ----------------
insert into fu_plan values(1890000000000000201, '全院通用出院随访', '', '', 'Y', '[{"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 7, "formId": "1890000000000000101", "channel": "AI_CALL"}, {"name": "出院后30天满意度", "timepoint": "D30", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000103", "channel": "SMS_FORM"}]', '0', '所有出院患者自动入组', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000202, '急性心梗 PCI 术后队列', '心血管内科', 'I21,I22,I25', 'Y', '[{"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 5, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后6个月", "timepoint": "M6", "offsetDays": 180, "windowDays": 21, "formId": "1890000000000000102", "channel": "AI_CALL"}, {"name": "出院后12个月", "timepoint": "M12", "offsetDays": 365, "windowDays": 30, "formId": "1890000000000000102", "channel": "AI_CALL"}]', '0', '心内科 I21/I22/I25 患者自动入组；时间点与 MACE 研究常用随访窗对齐', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000209, '腰痛共病·低风险社区随访', '', '', 'N', '[{"name": "1个月随访", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000119", "channel": "AI_CALL"}, {"name": "3个月复评", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000114", "channel": "MANUAL"}, {"name": "6个月随访", "timepoint": "M6", "offsetDays": 180, "windowDays": 21, "formId": "1890000000000000119", "channel": "AI_CALL"}]', '0', '风险模型低风险自动入组：家庭医生常态化随访', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000210, '腰痛共病·中风险强化管理', '', '', 'N', '[{"name": "2周强化评估", "timepoint": "W2", "offsetDays": 14, "windowDays": 7, "formId": "1890000000000000119", "channel": "MANUAL"}, {"name": "1个月复评", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000114", "channel": "MANUAL"}, {"name": "3个月随访", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000119", "channel": "AI_CALL"}]', '0', '风险模型中风险自动入组：强化综合评估，必要时联合会诊', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000211, '腰痛共病·转诊后社区接续管理', '', '', 'N', '[{"name": "下转后2周", "timepoint": "W2", "offsetDays": 14, "windowDays": 7, "formId": "1890000000000000119", "channel": "AI_CALL"}, {"name": "下转后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000119", "channel": "MANUAL"}, {"name": "下转后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000114", "channel": "MANUAL"}]', '0', '专科就诊后下转 / 回转社区，接续慢病管理', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000208, '围术期疼痛 PMT 干预研究', '', '', 'N', '[{"name": "术前1天（基线）", "timepoint": "T0", "anchor": "SURGERY", "offsetHours": -24, "windowHours": 20, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "术后6小时", "timepoint": "H6", "anchor": "SURGERY", "offsetHours": 6, "windowHours": 3, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "术后12小时", "timepoint": "H12", "anchor": "SURGERY", "offsetHours": 12, "windowHours": 3, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "术后24小时", "timepoint": "H24", "anchor": "SURGERY", "offsetHours": 24, "windowHours": 4, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "术后48小时", "timepoint": "H48", "anchor": "SURGERY", "offsetHours": 48, "windowHours": 6, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "出院时", "timepoint": "DC", "offsetDays": 0, "windowDays": 1, "formId": "1890000000000000113", "channel": "MANUAL"}, {"name": "术后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 7, "formId": "1890000000000000113", "channel": "AI_CALL"}]', '0', '手动入组（研究对象需知情同意并分组）；时间点：术前1天、术后6/12/24/48h、出院时、术后1个月。QoR-15、HADS 等需授权量表请在表单设计器中按授权文本自行录入', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000203, '脑卒中二级预防随访', '神经内科', 'I63,I61,I60', 'Y', '[{"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 5, "formId": "1890000000000000104", "channel": "AI_CALL"}, {"name": "出院后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 10, "formId": "1890000000000000104", "channel": "AI_CALL"}, {"name": "出院后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000104", "channel": "AI_CALL"}, {"name": "出院后6个月", "timepoint": "M6", "offsetDays": 180, "windowDays": 21, "formId": "1890000000000000104", "channel": "AI_CALL"}]', '0', '卒中复发预警与康复随访', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000204, '糖尿病慢病管理', '内分泌科', 'E11', 'Y', '[{"name": "出院后14天", "timepoint": "D14", "offsetDays": 14, "windowDays": 7, "formId": "1890000000000000105", "channel": "AI_CALL"}, {"name": "出院后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000105", "channel": "AI_CALL"}, {"name": "出院后6个月", "timepoint": "M6", "offsetDays": 180, "windowDays": 21, "formId": "1890000000000000105", "channel": "AI_CALL"}]', '0', '血糖与并发症筛查', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000205, '心衰出院易损期管理', '心血管内科', 'I50', 'Y', '[{"name": "出院后3天", "timepoint": "D3", "offsetDays": 3, "windowDays": 2, "formId": "1890000000000000107", "channel": "AI_CALL"}, {"name": "出院后7天", "timepoint": "D7", "offsetDays": 7, "windowDays": 3, "formId": "1890000000000000107", "channel": "AI_CALL"}, {"name": "出院后1个月", "timepoint": "M1", "offsetDays": 30, "windowDays": 7, "formId": "1890000000000000107", "channel": "AI_CALL"}, {"name": "出院后3个月", "timepoint": "M3", "offsetDays": 90, "windowDays": 14, "formId": "1890000000000000107", "channel": "AI_CALL"}]', '0', '出院后 90 天易损期密集随访，降低再入院', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000206, '关节置换术后随访', '骨科', 'M16,M17', 'Y', '[{"name": "出院后3天", "timepoint": "D3", "offsetDays": 3, "windowDays": 2, "formId": "1890000000000000109", "channel": "AI_CALL"}, {"name": "出院后14天", "timepoint": "D14", "offsetDays": 14, "windowDays": 5, "formId": "1890000000000000109", "channel": "AI_CALL"}, {"name": "出院后6周", "timepoint": "W6", "offsetDays": 42, "windowDays": 10, "formId": "1890000000000000109", "channel": "AI_CALL"}]', '0', 'DVT/感染早期预警与功能恢复', '0', 1761000000000000103, 1761100000000000001, now(), null, null);
insert into fu_plan values(1890000000000000207, '产后随访', '产科', 'O80,O82', 'Y', '[{"name": "出院后3天", "timepoint": "D3", "offsetDays": 3, "windowDays": 3, "formId": "1890000000000000110", "channel": "AI_CALL"}, {"name": "出院后14天", "timepoint": "D14", "offsetDays": 14, "windowDays": 5, "formId": "1890000000000000110", "channel": "AI_CALL"}, {"name": "出院后42天", "timepoint": "D42", "offsetDays": 42, "windowDays": 7, "formId": "1890000000000000110", "channel": "SMS_FORM"}]', '0', '产后 42 天健康管理', '0', 1761000000000000103, 1761100000000000001, now(), null, null);

-- ---------------- 菜单 ----------------
insert into sys_menu values(1890000000000001000, 'AI随访', 0, 2, 'followup', null, '', 'N', 'Y', 'M', '0', '0', '', 'phone', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, 'AI 智能随访目录');
insert into sys_menu values(1890000000000001010, '随访看板', 1890000000000001000, 1, 'dashboard', 'followup/dashboard/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dashboard:view', 'chart', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001020, '随访患者', 1890000000000001000, 2, 'patient', 'followup/patient/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patient:list', 'peoples', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001021, '随访患者查询', 1890000000000001020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001022, '随访患者新增', 1890000000000001020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001023, '随访患者修改', 1890000000000001020, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001024, '随访患者删除', 1890000000000001020, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001030, '随访任务', 1890000000000001000, 3, 'task', 'followup/task/index', '', 'N', 'Y', 'C', '0', '0', 'followup:task:list', 'list', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001031, '随访任务查询', 1890000000000001030, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001032, '随访任务新增', 1890000000000001030, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001033, '随访任务执行/改期', 1890000000000001030, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:task:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001040, '异常工单', 1890000000000001000, 4, 'alert', 'followup/alert/index', '', 'N', 'Y', 'C', '0', '0', 'followup:alert:list', 'bug', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001041, '异常工单处置', 1890000000000001040, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alert:handle', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001050, '随访表单', 1890000000000001000, 5, 'form', 'followup/form/index', '', 'N', 'Y', 'C', '0', '0', 'followup:form:list', 'form', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001051, '随访表单查询', 1890000000000001050, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001052, '随访表单新增', 1890000000000001050, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001053, '随访表单修改', 1890000000000001050, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001054, '随访表单删除', 1890000000000001050, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001060, '随访计划', 1890000000000001000, 6, 'plan', 'followup/plan/index', '', 'N', 'Y', 'C', '0', '0', 'followup:plan:list', 'date-range', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001061, '随访计划查询', 1890000000000001060, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001062, '随访计划新增', 1890000000000001060, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001063, '随访计划修改', 1890000000000001060, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001064, '随访计划删除', 1890000000000001060, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:plan:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001070, '话术调试台', 1890000000000001000, 7, 'dialog', 'followup/dialog/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dialog:use', 'message', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001080, '科研数据', 1890000000000001000, 8, 'research', 'followup/research/index', '', 'N', 'Y', 'C', '0', '0', 'followup:research:view', 'education', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001081, '科研数据导出', 1890000000000001080, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:research:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001090, '健康宣教', 1890000000000001000, 9, 'education', 'followup/education/index', '', 'N', 'Y', 'C', '0', '0', 'followup:education:list', 'documentation', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001091, '健康宣教维护', 1890000000000001090, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:education:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001092, '健康宣教推送', 1890000000000001090, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:education:push', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001100, '质控抽检', 1890000000000001000, 10, 'qc', 'followup/qc/index', '', 'N', 'Y', 'C', '0', '0', 'followup:qc:list', 'checkbox', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001101, '质控抽检复核', 1890000000000001100, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:qc:review', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001110, '满意度分析', 1890000000000001000, 11, 'satisfaction', 'followup/satisfaction/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dashboard:view', 'star', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001120, '风险模型', 1890000000000001000, 12, 'risk', 'followup/risk/index', '', 'N', 'Y', 'C', '0', '0', 'followup:risk:list', 'monitor', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001121, '风险模型维护', 1890000000000001120, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:risk:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001122, '风险模型评估', 1890000000000001120, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:risk:assess', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001130, '双向转诊', 1890000000000001000, 13, 'referral', 'followup/referral/index', '', 'N', 'Y', 'C', '0', '0', 'followup:referral:list', 'guide', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001131, '双向转诊发起', 1890000000000001130, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:referral:apply', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001132, '双向转诊处理', 1890000000000001130, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:referral:handle', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_menu values(1890000000000001140, '工作量统计', 1890000000000001000, 14, 'workload', 'followup/workload/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dashboard:view', 'job', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '');

-- ---------------- 字典 ----------------
insert into sys_dict_type values(1890000000000002001, '随访任务状态', 'fu_task_status', 1761000000000000103, 1761100000000000001, now(), null, null, '随访任务状态');
insert into sys_dict_data values(1890000000000003001, 1, '待执行', 'PENDING', 'fu_task_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003002, 2, '外呼中', 'CALLING', 'fu_task_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003003, 3, '已完成', 'COMPLETED', 'fu_task_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003004, 4, '未接通', 'NO_ANSWER', 'fu_task_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003005, 5, '已发短信', 'SMS_SENT', 'fu_task_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003006, 6, '已转人工', 'ESCALATED', 'fu_task_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003007, 7, '已取消', 'CANCELLED', 'fu_task_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003008, 8, '失访', 'LOST', 'fu_task_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002002, '风险等级', 'fu_risk_level', 1761000000000000103, 1761100000000000001, now(), null, null, '风险等级');
insert into sys_dict_data values(1890000000000003009, 1, '无', 'NONE', 'fu_risk_level', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003010, 2, '低', 'LOW', 'fu_risk_level', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003011, 3, '中', 'MEDIUM', 'fu_risk_level', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003012, 4, '高', 'HIGH', 'fu_risk_level', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002003, '随访通道', 'fu_channel', 1761000000000000103, 1761100000000000001, now(), null, null, '随访通道');
insert into sys_dict_data values(1890000000000003013, 1, 'AI电话', 'AI_CALL', 'fu_channel', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003014, 2, '短信自填', 'SMS_FORM', 'fu_channel', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003015, 3, '人工', 'MANUAL', 'fu_channel', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003016, 4, '提醒', 'REMIND', 'fu_channel', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003017, 5, '调试', 'SIMULATION', 'fu_channel', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002004, '异常类型', 'fu_alert_type', 1761000000000000103, 1761100000000000001, now(), null, null, '异常类型');
insert into sys_dict_data values(1890000000000003018, 1, '症状', 'SYMPTOM', 'fu_alert_type', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003019, 2, '安全', 'SAFETY', 'fu_alert_type', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003020, 3, '咨询', 'CONSULT', 'fu_alert_type', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003021, 4, '情绪', 'EMOTION', 'fu_alert_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003022, 5, '失联', 'NO_CONTACT', 'fu_alert_type', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003023, 6, '投诉', 'COMPLAINT', 'fu_alert_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003024, 7, '结局事件', 'OUTCOME', 'fu_alert_type', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003025, 8, '风险模型', 'RISK', 'fu_alert_type', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002005, '工单状态', 'fu_alert_status', 1761000000000000103, 1761100000000000001, now(), null, null, '工单状态');
insert into sys_dict_data values(1890000000000003026, 1, '待处理', 'OPEN', 'fu_alert_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003027, 2, '处理中', 'PROCESSING', 'fu_alert_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003028, 3, '已关闭', 'CLOSED', 'fu_alert_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002006, '表单类型', 'fu_form_type', 1761000000000000103, 1761100000000000001, now(), null, null, '表单类型');
insert into sys_dict_data values(1890000000000003029, 1, '随访', 'FOLLOWUP', 'fu_form_type', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003030, 2, '满意度', 'SATISFACTION', 'fu_form_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003031, 3, '量表', 'SCALE', 'fu_form_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002007, '宣教分类', 'fu_edu_category', 1761000000000000103, 1761100000000000001, now(), null, null, '宣教分类');
insert into sys_dict_data values(1890000000000003032, 1, '疾病知识', '疾病知识', 'fu_edu_category', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003033, 2, '用药指导', '用药指导', 'fu_edu_category', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003034, 3, '康复锻炼', '康复锻炼', 'fu_edu_category', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003035, 4, '饮食营养', '饮食营养', 'fu_edu_category', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003036, 5, '复诊须知', '复诊须知', 'fu_edu_category', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003037, 6, '心理支持', '心理支持', 'fu_edu_category', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003038, 7, '常见问答', '常见问答', 'fu_edu_category', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002008, 'PMT维度', 'fu_pmt_dimension', 1761000000000000103, 1761100000000000001, now(), null, null, 'PMT维度');
insert into sys_dict_data values(1890000000000003039, 1, '严重性', 'SEVERITY', 'fu_pmt_dimension', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003040, 2, '易感性', 'VULNERABILITY', 'fu_pmt_dimension', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003041, 3, '反应效能', 'RESPONSE_EFFICACY', 'fu_pmt_dimension', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003042, 4, '自我效能', 'SELF_EFFICACY', 'fu_pmt_dimension', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003043, 5, '反应成本', 'RESPONSE_COST', 'fu_pmt_dimension', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002009, '研究分组', 'fu_study_group', 1761000000000000103, 1761100000000000001, now(), null, null, '研究分组');
insert into sys_dict_data values(1890000000000003044, 1, '干预组', 'INTERVENTION', 'fu_study_group', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003045, 2, '对照组', 'CONTROL', 'fu_study_group', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002010, '转诊状态', 'fu_referral_status', 1761000000000000103, 1761100000000000001, now(), null, null, '转诊状态');
insert into sys_dict_data values(1890000000000003046, 1, '待接收', 'PENDING', 'fu_referral_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003047, 2, '已接收', 'ACCEPTED', 'fu_referral_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003048, 3, '已就诊', 'VISITED', 'fu_referral_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003049, 4, '已闭环', 'CLOSED', 'fu_referral_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003050, 5, '已拒绝', 'REJECTED', 'fu_referral_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003051, 6, '已撤销', 'CANCELLED', 'fu_referral_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002011, '会诊类型', 'fu_consult_type', 1761000000000000103, 1761100000000000001, now(), null, null, '会诊类型');
insert into sys_dict_data values(1890000000000003052, 1, '下沉会诊', 'ONSITE', 'fu_consult_type', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003053, 2, '线上会诊', 'ONLINE', 'fu_consult_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003054, 3, '病例研讨', 'CASE', 'fu_consult_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003055, 4, '带教', 'TEACH', 'fu_consult_type', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_type values(1890000000000002012, '患者随访状态', 'fu_patient_status', 1761000000000000103, 1761100000000000001, now(), null, null, '患者随访状态');
insert into sys_dict_data values(1890000000000003056, 1, '随访中', '0', 'fu_patient_status', '', 'primary', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003057, 2, '已结案', '1', 'fu_patient_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003058, 3, '失访', '2', 'fu_patient_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
insert into sys_dict_data values(1890000000000003059, 4, '死亡', '3', 'fu_patient_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, now(), null, null, '');
