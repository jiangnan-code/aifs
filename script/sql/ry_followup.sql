-- 智能患者随访平台 建表与初始化脚本（MySQL）

-- ----------------------------
-- 随访项目表
-- ----------------------------
drop table if exists fu_project;
create table fu_project (
    id                bigint(20)      not null                   comment '主键',
    project_code      varchar(64)     default null comment '项目代码',
    project_name      varchar(128)    default null comment '项目名称',
    company_id        bigint(20)      default null comment '所属单位(合作企业)',
    project_type      varchar(2)      default null comment '项目类型',
    disease_code      varchar(64)     default null comment '病种编码',
    is_public         char(1)         default '0' comment '是否公开(0否 1是)',
    allow_form_adjust char(1)         default '0' comment '允许单患者随访表调整(0否 1是)',
    status            char(1)         default '0' comment '状态(0初始化 1已发布 2已关闭)',
    intro             text            default null comment '项目介绍',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '随访项目表';

-- ----------------------------
-- 项目人员表
-- ----------------------------
drop table if exists fu_project_member;
create table fu_project_member (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    user_id           bigint(20)      default null comment '用户ID',
    member_name       varchar(64)     default null comment '姓名',
    member_type       char(1)         default '0' comment '人员类型(1企业人员 2医生)',
    project_role      varchar(32)     default null comment '项目角色',
    join_status       char(1)         default '0' comment '参与状态(0参与 1退出)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '项目人员表';

-- ----------------------------
-- 项目组别表
-- ----------------------------
drop table if exists fu_project_group;
create table fu_project_group (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_name        varchar(64)     default null comment '组别名称',
    disease_stage     varchar(64)     default null comment '适用病程/严重度',
    auto_assign_rule  varchar(1000)   default null comment '自动分组规则(SpEL)',
    order_num         int(11)         default null comment '显示顺序',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '项目组别表';

-- ----------------------------
-- 合作企业表
-- ----------------------------
drop table if exists fu_company;
create table fu_company (
    id                bigint(20)      not null                   comment '主键',
    name              varchar(128)    default null comment '企业名称',
    intro             varchar(2000)   default null comment '简介',
    website           varchar(255)    default null comment '官方网站',
    contact_name      varchar(64)     default null comment '联系人姓名',
    contact_email     varchar(128)    default null comment '联系电子邮件',
    contact_phone     varchar(32)     default null comment '联系电话号码',
    status            char(1)         default '0' comment '状态(0正常 1停用)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '合作企业表';

-- ----------------------------
-- 企业单位人员表
-- ----------------------------
drop table if exists fu_company_user;
create table fu_company_user (
    id                bigint(20)      not null                   comment '主键',
    company_id        bigint(20)      default null comment '企业ID',
    user_id           bigint(20)      default null comment '系统用户ID',
    name              varchar(64)     default null comment '姓名',
    phone             varchar(32)     default null comment '手机号',
    post              varchar(64)     default null comment '职务',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '企业单位人员表';

-- ----------------------------
-- CRF表单表
-- ----------------------------
drop table if exists fu_form;
create table fu_form (
    id                bigint(20)      not null                   comment '主键',
    form_name         varchar(128)    default null comment '表单名称',
    form_code         varchar(64)     default null comment '表单编码',
    tags              varchar(255)    default null comment '标签',
    status            char(1)         default '0' comment '发布状态(0草稿 1已发布)',
    version           int(11)         default null comment '版本号',
    project_id        bigint(20)      default null comment '所属项目(空为平台表单库)',
    source_form_id    bigint(20)      default null comment '来源表单ID',
    ui_config         text            default null comment '界面设置(JSON)',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = 'CRF表单表';

-- ----------------------------
-- 表单变量表
-- ----------------------------
drop table if exists fu_form_variable;
create table fu_form_variable (
    id                bigint(20)      not null                   comment '主键',
    form_id           bigint(20)      default null comment '表单ID',
    var_code          varchar(64)     default null comment '变量编码',
    var_name          varchar(128)    default null comment '变量名称',
    var_type          varchar(16)     default null comment '变量类型(text/number/radio/checkbox/date/datetime/textarea/file)',
    unit              varchar(32)     default null comment '单位',
    options           varchar(2000)   default null comment '选项(JSON数组)',
    required          char(1)         default '0' comment '是否必填(0否 1是)',
    min_value         decimal(12,2)   default null comment '最小值',
    max_value         decimal(12,2)   default null comment '最大值',
    regex             varchar(255)    default null comment '校验正则',
    show_if           varchar(1000)   default null comment '显示条件(SpEL)',
    formula           varchar(1000)   default null comment '计算公式(SpEL)',
    group_name        varchar(64)     default null comment '分组',
    order_num         int(11)         default null comment '排序',
    remark            varchar(500)    default null comment '说明',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '表单变量表';

-- ----------------------------
-- 表单填写记录表
-- ----------------------------
drop table if exists fu_form_record;
create table fu_form_record (
    id                bigint(20)      not null                   comment '主键',
    form_id           bigint(20)      default null comment '表单ID',
    form_version      int(11)         default null comment '表单版本',
    patient_id        bigint(20)      default null comment '患者ID',
    task_id           bigint(20)      default null comment '随访任务ID',
    project_id        bigint(20)      default null comment '项目ID',
    fill_by           char(1)         default '0' comment '填写人类型(1医生 2患者)',
    filler_id         bigint(20)      default null comment '填写人用户ID',
    status            char(1)         default '0' comment '状态(0暂存 1已提交)',
    submit_time       datetime        default null comment '提交时间',
    data              text            default null comment '表单数据(JSON)',
    valid             char(1)         default '0' comment '是否有效(0否 1是)',
    source            char(1)         default '0' comment '来源(0随访 1导入)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '表单填写记录表';

-- ----------------------------
-- 表单变量值表
-- ----------------------------
drop table if exists fu_form_record_value;
create table fu_form_record_value (
    id                bigint(20)      not null                   comment '主键',
    record_id         bigint(20)      default null comment '记录ID',
    form_id           bigint(20)      default null comment '表单ID',
    patient_id        bigint(20)      default null comment '患者ID',
    var_code          varchar(64)     default null comment '变量编码',
    value_num         decimal(12,2)   default null comment '数值',
    value_text        varchar(2000)   default null comment '文本值',
    value_date        datetime        default null comment '日期值',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '表单变量值表';

-- ----------------------------
-- 用药字典表
-- ----------------------------
drop table if exists fu_dict_drug;
create table fu_dict_drug (
    id                bigint(20)      not null                   comment '主键',
    drug_name         varchar(128)    default null comment '药物名称',
    spec              varchar(128)    default null comment '规格',
    dosage            varchar(64)     default null comment '剂量',
    frequency         varchar(64)     default null comment '频次',
    usage_method      varchar(64)     default null comment '用法',
    status            char(1)         default '0' comment '状态(0正常 1停用)',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '用药字典表';

-- ----------------------------
-- 运动字典表
-- ----------------------------
drop table if exists fu_dict_exercise;
create table fu_dict_exercise (
    id                bigint(20)      not null                   comment '主键',
    exercise_name     varchar(128)    default null comment '运动项目',
    intensity         varchar(32)     default null comment '强度',
    duration          varchar(64)     default null comment '时长',
    frequency         varchar(64)     default null comment '频次',
    status            char(1)         default '0' comment '状态(0正常 1停用)',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '运动字典表';

-- ----------------------------
-- 饮食字典表
-- ----------------------------
drop table if exists fu_dict_diet;
create table fu_dict_diet (
    id                bigint(20)      not null                   comment '主键',
    diet_desc         varchar(500)    default null comment '饮食说明',
    meal_type         varchar(16)     default null comment '餐次',
    calories          varchar(32)     default null comment '热量',
    status            char(1)         default '0' comment '状态(0正常 1停用)',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '饮食字典表';

-- ----------------------------
-- 文章表
-- ----------------------------
drop table if exists fu_article;
create table fu_article (
    id                bigint(20)      not null                   comment '主键',
    title             varchar(255)    default null comment '标题',
    cover             varchar(500)    default null comment '封面',
    content           text            default null comment '内容',
    tags              varchar(255)    default null comment '标签',
    disease_tags      varchar(255)    default null comment '病种标签',
    article_type      char(1)         default '0' comment '文章类型(0平台 1医生)',
    status            char(1)         default '0' comment '状态(0草稿 1待审核 2正式 3驳回)',
    author_id         bigint(20)      default null comment '作者',
    audit_by          bigint(20)      default null comment '审核人',
    audit_time        datetime        default null comment '审核时间',
    audit_remark      varchar(500)    default null comment '审核意见',
    publish_time      datetime        default null comment '发布时间',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '文章表';

-- ----------------------------
-- 随访方案表
-- ----------------------------
drop table if exists fu_plan_followup;
create table fu_plan_followup (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    plan_name         varchar(128)    default null comment '随访名称',
    followup_type     char(1)         default '0' comment '随访类型(1单次 2周期)',
    followup_mode     char(1)         default '0' comment '随访方式(1医生填写 2患者填写)',
    start_offset_days int(11)         default null comment '首次随访距方案开始天数',
    period_days       int(11)         default null comment '周期间隔天数',
    times             int(11)         default null comment '随访次数(0不限)',
    pre_condition     varchar(1000)   default null comment '前置条件(SpEL)',
    effect_condition  varchar(1000)   default null comment '生效条件(SpEL)',
    remind_before_days int(11)         default null comment '提前提醒天数',
    status            char(1)         default '0' comment '生效状态(0生效 1失效)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '随访方案表';

-- ----------------------------
-- 随访方案表单表
-- ----------------------------
drop table if exists fu_plan_followup_form;
create table fu_plan_followup_form (
    id                bigint(20)      not null                   comment '主键',
    plan_id           bigint(20)      default null comment '随访方案ID',
    form_id           bigint(20)      default null comment '表单ID',
    order_num         int(11)         default null comment '排序',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '随访方案表单表';

-- ----------------------------
-- 宣教方案表
-- ----------------------------
drop table if exists fu_plan_education;
create table fu_plan_education (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    article_id        bigint(20)      default null comment '文章ID',
    title             varchar(255)    default null comment '宣教标题',
    tags              varchar(255)    default null comment '标签',
    push_offset_days  int(11)         default null comment '推送时间(方案开始后天数)',
    status            char(1)         default '0' comment '生效状态(0生效 1失效)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '宣教方案表';

-- ----------------------------
-- 用药方案表
-- ----------------------------
drop table if exists fu_plan_drug;
create table fu_plan_drug (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    dict_id           bigint(20)      default null comment '用药字典ID',
    drug_name         varchar(128)    default null comment '药物名称',
    dosage            varchar(64)     default null comment '剂量',
    frequency         varchar(64)     default null comment '频次',
    usage_method      varchar(64)     default null comment '用法',
    remind_time       varchar(64)     default null comment '提醒时间(HH',
    duration_days     int(11)         default null comment '持续天数',
    status            char(1)         default '0' comment '生效状态(0生效 1失效)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '用药方案表';

-- ----------------------------
-- 运动方案表
-- ----------------------------
drop table if exists fu_plan_exercise;
create table fu_plan_exercise (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    dict_id           bigint(20)      default null comment '运动字典ID',
    exercise_name     varchar(128)    default null comment '运动项目',
    intensity         varchar(32)     default null comment '强度',
    duration          varchar(64)     default null comment '时长',
    frequency         varchar(64)     default null comment '频次',
    remind_time       varchar(64)     default null comment '提醒时间(HH',
    status            char(1)         default '0' comment '生效状态(0生效 1失效)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '运动方案表';

-- ----------------------------
-- 饮食方案表
-- ----------------------------
drop table if exists fu_plan_diet;
create table fu_plan_diet (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    dict_id           bigint(20)      default null comment '饮食字典ID',
    diet_desc         varchar(500)    default null comment '饮食说明',
    meal_type         varchar(16)     default null comment '餐次',
    remind_time       varchar(64)     default null comment '提醒时间(HH',
    status            char(1)         default '0' comment '生效状态(0生效 1失效)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '饮食方案表';

-- ----------------------------
-- 医生表
-- ----------------------------
drop table if exists fu_doctor;
create table fu_doctor (
    id                bigint(20)      not null                   comment '主键',
    user_id           bigint(20)      default null comment '系统用户ID',
    name              varchar(64)     default null comment '姓名',
    phone             varchar(32)     default null comment '手机号',
    hospital          varchar(128)    default null comment '医院',
    dept              varchar(64)     default null comment '科室',
    title             varchar(64)     default null comment '职称',
    position          varchar(64)     default null comment '职务',
    center            varchar(128)    default null comment '中心',
    avatar            varchar(500)    default null comment '头像',
    intro             varchar(2000)   default null comment '简介',
    status            char(1)         default '0' comment '状态(0正常 1停用)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '医生表';

-- ----------------------------
-- 患者表
-- ----------------------------
drop table if exists fu_patient;
create table fu_patient (
    id                bigint(20)      not null                   comment '主键',
    user_id           bigint(20)      default null comment '患者账号ID',
    name              varchar(64)     default null comment '姓名',
    gender            char(1)         default '0' comment '性别(0男 1女 2未知)',
    birth_date        date            default null comment '出生日期',
    phone             varchar(32)     default null comment '手机号',
    id_card           varchar(64)     default null comment '身份证号',
    disease_info      varchar(500)    default null comment '疾病信息',
    height            decimal(12,2)   default null comment '身高(cm)',
    weight            decimal(12,2)   default null comment '体重(kg)',
    bmi               decimal(12,2)   default null comment 'BMI',
    address           varchar(255)    default null comment '住址',
    source            char(1)         default '0' comment '来源(1医生新增 2患者注册 3导入)',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '患者表';

-- ----------------------------
-- 健康档案表
-- ----------------------------
drop table if exists fu_patient_archive;
create table fu_patient_archive (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    diagnosis         varchar(500)    default null comment '疾病诊断',
    disease_course    varchar(255)    default null comment '病程',
    complication      varchar(500)    default null comment '并发症',
    allergy           varchar(500)    default null comment '过敏史',
    medical_history   varchar(2000)   default null comment '既往史',
    family_history    varchar(1000)   default null comment '家族史',
    smoking           char(1)         default '0' comment '吸烟(0否 1是)',
    drinking          char(1)         default '0' comment '饮酒(0否 1是)',
    ext_data          text            default null comment '扩展数据(JSON)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '健康档案表';

-- ----------------------------
-- 患者医生绑定表
-- ----------------------------
drop table if exists fu_patient_doctor;
create table fu_patient_doctor (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    doctor_id         bigint(20)      default null comment '医生用户ID',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '组别ID(空为待分配)',
    bind_status       char(1)         default '0' comment '绑定状态(0已绑定 1已解绑)',
    bind_time         datetime        default null comment '绑定时间',
    source            char(1)         default '0' comment '来源(1医生新增 2扫码)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '患者医生绑定表';

-- ----------------------------
-- 就诊人表
-- ----------------------------
drop table if exists fu_patient_relative;
create table fu_patient_relative (
    id                bigint(20)      not null                   comment '主键',
    user_id           bigint(20)      default null comment '账号用户ID',
    patient_id        bigint(20)      default null comment '患者ID',
    relation          varchar(16)     default null comment '关系(self/parent/child/spouse/other)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '就诊人表';

-- ----------------------------
-- 就诊记录表
-- ----------------------------
drop table if exists fu_visit_record;
create table fu_visit_record (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    visit_date        date            default null comment '就诊日期',
    hospital          varchar(128)    default null comment '医院',
    dept              varchar(64)     default null comment '科室',
    doctor_name       varchar(64)     default null comment '医生',
    diagnosis         varchar(500)    default null comment '诊断',
    next_visit_date   date            default null comment '下次复诊日期',
    remark            varchar(500)    default null comment '备注',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '就诊记录表';

-- ----------------------------
-- 患者健康方案表
-- ----------------------------
drop table if exists fu_patient_plan;
create table fu_patient_plan (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '项目组别ID',
    doctor_id         bigint(20)      default null comment '负责医生ID',
    status            char(1)         default '0' comment '状态(0进行中 1已切换 2已取消)',
    start_date        date            default null comment '开始日期',
    end_date          date            default null comment '终止日期',
    prev_plan_id      bigint(20)      default null comment '上一个方案ID',
    cancel_reason     varchar(500)    default null comment '取消/切换原因',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '患者健康方案表';

-- ----------------------------
-- 随访任务表
-- ----------------------------
drop table if exists fu_followup_task;
create table fu_followup_task (
    id                bigint(20)      not null                   comment '主键',
    patient_plan_id   bigint(20)      default null comment '患者健康方案ID',
    plan_followup_id  bigint(20)      default null comment '随访方案ID',
    patient_id        bigint(20)      default null comment '患者ID',
    doctor_id         bigint(20)      default null comment '负责医生ID',
    project_id        bigint(20)      default null comment '项目ID',
    group_id          bigint(20)      default null comment '组别ID',
    task_name         varchar(128)    default null comment '任务名称',
    fill_mode         char(1)         default '0' comment '填写方式(1医生 2患者)',
    seq_no            int(11)         default null comment '第几次',
    plan_time         datetime        default null comment '计划执行时间',
    actual_time       datetime        default null comment '实际执行时间',
    status            char(1)         default '0' comment '状态(0待执行 1已执行 2已取消)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '随访任务表';

-- ----------------------------
-- 任务表单表
-- ----------------------------
drop table if exists fu_task_form;
create table fu_task_form (
    id                bigint(20)      not null                   comment '主键',
    task_id           bigint(20)      default null comment '任务ID',
    form_id           bigint(20)      default null comment '表单ID',
    record_id         bigint(20)      default null comment '填写记录ID',
    status            char(1)         default '0' comment '状态(0未填 1暂存 2已提交)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '任务表单表';

-- ----------------------------
-- 提醒表
-- ----------------------------
drop table if exists fu_remind;
create table fu_remind (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    user_id           bigint(20)      default null comment '接收用户ID',
    remind_type       varchar(16)     default null comment '提醒类型(followup/visit/drug/exercise/diet/education/alert)',
    biz_id            bigint(20)      default null comment '业务ID',
    remind_time       datetime        default null comment '提醒时间',
    title             varchar(128)    default null comment '标题',
    content           varchar(1000)   default null comment '内容',
    send_status       char(1)         default '0' comment '发送状态(0待发送 1已发送 2失败)',
    send_time         datetime        default null comment '发送时间',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '提醒表';

-- ----------------------------
-- 预警规则表
-- ----------------------------
drop table if exists fu_alert_rule;
create table fu_alert_rule (
    id                bigint(20)      not null                   comment '主键',
    project_id        bigint(20)      default null comment '项目ID(空为全部)',
    form_id           bigint(20)      default null comment '表单ID',
    rule_name         varchar(128)    default null comment '规则名称',
    var_code          varchar(64)     default null comment '变量编码',
    operator          varchar(8)      default null comment '比较符(gt/ge/lt/le/eq/ne)',
    threshold         varchar(64)     default null comment '阈值',
    level             char(1)         default '0' comment '级别(1提示 2警告 3危急)',
    status            char(1)         default '0' comment '状态(0启用 1停用)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '预警规则表';

-- ----------------------------
-- 预警记录表
-- ----------------------------
drop table if exists fu_alert_record;
create table fu_alert_record (
    id                bigint(20)      not null                   comment '主键',
    patient_id        bigint(20)      default null comment '患者ID',
    doctor_id         bigint(20)      default null comment '医生ID',
    rule_id           bigint(20)      default null comment '规则ID',
    record_id         bigint(20)      default null comment '表单记录ID',
    rule_name         varchar(128)    default null comment '规则名称',
    var_code          varchar(64)     default null comment '变量编码',
    value             varchar(255)    default null comment '触发值',
    level             char(1)         default '0' comment '级别(1提示 2警告 3危急)',
    handle_status     char(1)         default '0' comment '处理状态(0待处理 1已处理 2忽略)',
    handler_id        bigint(20)      default null comment '处理人',
    handle_time       datetime        default null comment '处理时间',
    handle_note       varchar(500)    default null comment '处理意见',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '预警记录表';

-- ----------------------------
-- 微信账号表
-- ----------------------------
drop table if exists fu_wx_account;
create table fu_wx_account (
    id                bigint(20)      not null                   comment '主键',
    appid             varchar(64)     default null comment '小程序appid',
    openid            varchar(128)    default null comment 'openid',
    unionid           varchar(128)    default null comment 'unionid',
    user_id           bigint(20)      default null comment '系统用户ID',
    account_type      varchar(16)     default null comment '账号类型(doctor/patient)',
    del_flag          char(1)         default '0'                comment '删除标志（0代表存在 1代表删除）',
    create_dept       bigint(20)      default null               comment '创建部门',
    create_by         bigint(20)      default null               comment '创建者',
    create_time       datetime                                   comment '创建时间',
    update_by         bigint(20)      default null               comment '更新者',
    update_time       datetime                                   comment '更新时间',
    primary key (id)
) engine=innodb comment = '微信账号表';

-- ----------------------------
-- 随访平台菜单（一级目录 id 3000）
-- ----------------------------
insert into sys_menu values(3000, '随访平台', 0, 6, 'followup', null, '', 'N', 'Y', 'M', '0', '0', '', 'monitor', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '智能患者随访平台');
insert into sys_menu values(3001, '随访项目', 3000, 2, 'project', 'followup/project/index', '', 'N', 'Y', 'C', '0', '0', 'followup:project:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访项目菜单');
insert into sys_menu values(30010, '随访项目查询', 3001, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:project:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30011, '随访项目新增', 3001, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:project:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30012, '随访项目修改', 3001, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:project:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30013, '随访项目删除', 3001, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:project:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30014, '随访项目导出', 3001, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:project:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3002, '项目人员', 3000, 8, 'projectMember', 'followup/projectMember/index', '', 'N', 'Y', 'C', '0', '0', 'followup:projectMember:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '项目人员菜单');
insert into sys_menu values(30020, '项目人员查询', 3002, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectMember:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30021, '项目人员新增', 3002, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectMember:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30022, '项目人员修改', 3002, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectMember:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30023, '项目人员删除', 3002, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectMember:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30024, '项目人员导出', 3002, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectMember:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3003, '项目组别', 3000, 14, 'projectGroup', 'followup/projectGroup/index', '', 'N', 'Y', 'C', '0', '0', 'followup:projectGroup:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '项目组别菜单');
insert into sys_menu values(30030, '项目组别查询', 3003, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectGroup:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30031, '项目组别新增', 3003, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectGroup:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30032, '项目组别修改', 3003, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectGroup:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30033, '项目组别删除', 3003, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectGroup:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30034, '项目组别导出', 3003, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:projectGroup:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3004, '合作企业', 3000, 20, 'company', 'followup/company/index', '', 'N', 'Y', 'C', '0', '0', 'followup:company:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '合作企业菜单');
insert into sys_menu values(30040, '合作企业查询', 3004, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:company:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30041, '合作企业新增', 3004, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:company:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30042, '合作企业修改', 3004, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:company:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30043, '合作企业删除', 3004, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:company:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30044, '合作企业导出', 3004, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:company:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3005, '企业单位人员', 3000, 26, 'companyUser', 'followup/companyUser/index', '', 'N', 'Y', 'C', '0', '0', 'followup:companyUser:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '企业单位人员菜单');
insert into sys_menu values(30050, '企业单位人员查询', 3005, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:companyUser:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30051, '企业单位人员新增', 3005, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:companyUser:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30052, '企业单位人员修改', 3005, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:companyUser:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30053, '企业单位人员删除', 3005, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:companyUser:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30054, '企业单位人员导出', 3005, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:companyUser:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3006, 'CRF表单', 3000, 32, 'form', 'followup/form/index', '', 'N', 'Y', 'C', '0', '0', 'followup:form:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, 'CRF表单菜单');
insert into sys_menu values(30060, 'CRF表单查询', 3006, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30061, 'CRF表单新增', 3006, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30062, 'CRF表单修改', 3006, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30063, 'CRF表单删除', 3006, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30064, 'CRF表单导出', 3006, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:form:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3007, '表单变量', 3000, 38, 'formVariable', 'followup/formVariable/index', '', 'N', 'Y', 'C', '0', '0', 'followup:formVariable:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '表单变量菜单');
insert into sys_menu values(30070, '表单变量查询', 3007, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30071, '表单变量新增', 3007, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30072, '表单变量修改', 3007, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30073, '表单变量删除', 3007, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30074, '表单变量导出', 3007, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3008, '表单填写记录', 3000, 44, 'formRecord', 'followup/formRecord/index', '', 'N', 'Y', 'C', '0', '0', 'followup:formRecord:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '表单填写记录菜单');
insert into sys_menu values(30080, '表单填写记录查询', 3008, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formRecord:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30081, '表单填写记录新增', 3008, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formRecord:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30082, '表单填写记录修改', 3008, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formRecord:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30083, '表单填写记录删除', 3008, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formRecord:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30084, '表单填写记录导出', 3008, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formRecord:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3009, '用药字典', 3000, 50, 'dictDrug', 'followup/dictDrug/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dictDrug:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '用药字典菜单');
insert into sys_menu values(30090, '用药字典查询', 3009, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDrug:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30091, '用药字典新增', 3009, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDrug:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30092, '用药字典修改', 3009, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDrug:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30093, '用药字典删除', 3009, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDrug:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30094, '用药字典导出', 3009, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDrug:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3010, '运动字典', 3000, 56, 'dictExercise', 'followup/dictExercise/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dictExercise:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '运动字典菜单');
insert into sys_menu values(30100, '运动字典查询', 3010, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictExercise:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30101, '运动字典新增', 3010, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictExercise:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30102, '运动字典修改', 3010, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictExercise:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30103, '运动字典删除', 3010, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictExercise:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30104, '运动字典导出', 3010, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictExercise:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3011, '饮食字典', 3000, 62, 'dictDiet', 'followup/dictDiet/index', '', 'N', 'Y', 'C', '0', '0', 'followup:dictDiet:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '饮食字典菜单');
insert into sys_menu values(30110, '饮食字典查询', 3011, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDiet:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30111, '饮食字典新增', 3011, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDiet:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30112, '饮食字典修改', 3011, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDiet:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30113, '饮食字典删除', 3011, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDiet:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30114, '饮食字典导出', 3011, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:dictDiet:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3012, '文章', 3000, 68, 'article', 'followup/article/index', '', 'N', 'Y', 'C', '0', '0', 'followup:article:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '文章菜单');
insert into sys_menu values(30120, '文章查询', 3012, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30121, '文章新增', 3012, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30122, '文章修改', 3012, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30123, '文章删除', 3012, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30124, '文章导出', 3012, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3013, '随访方案', 3000, 74, 'planFollowup', 'followup/planFollowup/index', '', 'N', 'Y', 'C', '0', '0', 'followup:planFollowup:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访方案菜单');
insert into sys_menu values(30130, '随访方案查询', 3013, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planFollowup:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30131, '随访方案新增', 3013, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planFollowup:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30132, '随访方案修改', 3013, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planFollowup:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30133, '随访方案删除', 3013, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planFollowup:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30134, '随访方案导出', 3013, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planFollowup:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3014, '宣教方案', 3000, 80, 'planEducation', 'followup/planEducation/index', '', 'N', 'Y', 'C', '0', '0', 'followup:planEducation:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '宣教方案菜单');
insert into sys_menu values(30140, '宣教方案查询', 3014, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planEducation:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30141, '宣教方案新增', 3014, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planEducation:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30142, '宣教方案修改', 3014, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planEducation:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30143, '宣教方案删除', 3014, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planEducation:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30144, '宣教方案导出', 3014, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planEducation:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3015, '用药方案', 3000, 86, 'planDrug', 'followup/planDrug/index', '', 'N', 'Y', 'C', '0', '0', 'followup:planDrug:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '用药方案菜单');
insert into sys_menu values(30150, '用药方案查询', 3015, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDrug:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30151, '用药方案新增', 3015, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDrug:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30152, '用药方案修改', 3015, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDrug:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30153, '用药方案删除', 3015, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDrug:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30154, '用药方案导出', 3015, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDrug:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3016, '运动方案', 3000, 92, 'planExercise', 'followup/planExercise/index', '', 'N', 'Y', 'C', '0', '0', 'followup:planExercise:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '运动方案菜单');
insert into sys_menu values(30160, '运动方案查询', 3016, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planExercise:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30161, '运动方案新增', 3016, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planExercise:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30162, '运动方案修改', 3016, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planExercise:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30163, '运动方案删除', 3016, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planExercise:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30164, '运动方案导出', 3016, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planExercise:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3017, '饮食方案', 3000, 98, 'planDiet', 'followup/planDiet/index', '', 'N', 'Y', 'C', '0', '0', 'followup:planDiet:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '饮食方案菜单');
insert into sys_menu values(30170, '饮食方案查询', 3017, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDiet:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30171, '饮食方案新增', 3017, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDiet:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30172, '饮食方案修改', 3017, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDiet:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30173, '饮食方案删除', 3017, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDiet:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30174, '饮食方案导出', 3017, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:planDiet:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3018, '医生', 3000, 104, 'doctor', 'followup/doctor/index', '', 'N', 'Y', 'C', '0', '0', 'followup:doctor:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '医生菜单');
insert into sys_menu values(30180, '医生查询', 3018, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:doctor:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30181, '医生新增', 3018, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:doctor:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30182, '医生修改', 3018, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:doctor:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30183, '医生删除', 3018, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:doctor:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30184, '医生导出', 3018, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:doctor:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3019, '患者', 3000, 110, 'patient', 'followup/patient/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patient:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '患者菜单');
insert into sys_menu values(30190, '患者查询', 3019, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30191, '患者新增', 3019, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30192, '患者修改', 3019, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30193, '患者删除', 3019, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30194, '患者导出', 3019, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patient:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3020, '健康档案', 3000, 116, 'patientArchive', 'followup/patientArchive/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patientArchive:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '健康档案菜单');
insert into sys_menu values(30200, '健康档案查询', 3020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientArchive:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30201, '健康档案新增', 3020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientArchive:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30202, '健康档案修改', 3020, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientArchive:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30203, '健康档案删除', 3020, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientArchive:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30204, '健康档案导出', 3020, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientArchive:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3021, '患者医生绑定', 3000, 122, 'patientDoctor', 'followup/patientDoctor/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patientDoctor:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '患者医生绑定菜单');
insert into sys_menu values(30210, '患者医生绑定查询', 3021, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientDoctor:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30211, '患者医生绑定新增', 3021, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientDoctor:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30212, '患者医生绑定修改', 3021, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientDoctor:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30213, '患者医生绑定删除', 3021, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientDoctor:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30214, '患者医生绑定导出', 3021, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientDoctor:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3022, '就诊记录', 3000, 128, 'visitRecord', 'followup/visitRecord/index', '', 'N', 'Y', 'C', '0', '0', 'followup:visitRecord:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '就诊记录菜单');
insert into sys_menu values(30220, '就诊记录查询', 3022, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:visitRecord:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30221, '就诊记录新增', 3022, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:visitRecord:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30222, '就诊记录修改', 3022, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:visitRecord:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30223, '就诊记录删除', 3022, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:visitRecord:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30224, '就诊记录导出', 3022, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:visitRecord:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3023, '患者健康方案', 3000, 134, 'patientPlan', 'followup/patientPlan/index', '', 'N', 'Y', 'C', '0', '0', 'followup:patientPlan:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '患者健康方案菜单');
insert into sys_menu values(30230, '患者健康方案查询', 3023, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientPlan:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30231, '患者健康方案新增', 3023, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientPlan:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30232, '患者健康方案修改', 3023, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientPlan:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30233, '患者健康方案删除', 3023, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientPlan:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30234, '患者健康方案导出', 3023, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:patientPlan:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3024, '随访任务', 3000, 140, 'followupTask', 'followup/followupTask/index', '', 'N', 'Y', 'C', '0', '0', 'followup:followupTask:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访任务菜单');
insert into sys_menu values(30240, '随访任务查询', 3024, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:followupTask:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30241, '随访任务新增', 3024, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:followupTask:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30242, '随访任务修改', 3024, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:followupTask:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30243, '随访任务删除', 3024, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:followupTask:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30244, '随访任务导出', 3024, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:followupTask:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3025, '提醒', 3000, 146, 'remind', 'followup/remind/index', '', 'N', 'Y', 'C', '0', '0', 'followup:remind:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '提醒菜单');
insert into sys_menu values(30250, '提醒查询', 3025, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:remind:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30251, '提醒新增', 3025, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:remind:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30252, '提醒修改', 3025, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:remind:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30253, '提醒删除', 3025, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:remind:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30254, '提醒导出', 3025, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:remind:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3026, '预警规则', 3000, 152, 'alertRule', 'followup/alertRule/index', '', 'N', 'Y', 'C', '0', '0', 'followup:alertRule:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '预警规则菜单');
insert into sys_menu values(30260, '预警规则查询', 3026, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRule:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30261, '预警规则新增', 3026, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRule:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30262, '预警规则修改', 3026, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRule:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30263, '预警规则删除', 3026, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRule:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30264, '预警规则导出', 3026, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRule:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3027, '预警记录', 3000, 158, 'alertRecord', 'followup/alertRecord/index', '', 'N', 'Y', 'C', '0', '0', 'followup:alertRecord:list', 'list', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '预警记录菜单');
insert into sys_menu values(30270, '预警记录查询', 3027, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRecord:query', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30271, '预警记录新增', 3027, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRecord:add', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30272, '预警记录修改', 3027, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRecord:edit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30273, '预警记录删除', 3027, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRecord:remove', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(30274, '预警记录导出', 3027, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:alertRecord:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');

-- ----------------------------
-- 索引与唯一约束
-- ----------------------------
alter table fu_project add unique index uk_project_code (project_code, del_flag);
alter table fu_project_member add index idx_member_project (project_id, member_type, user_id);
alter table fu_project_group add index idx_group_project (project_id);
alter table fu_form add index idx_form_project (project_id, source_form_id);
alter table fu_form_variable add index idx_var_form (form_id, var_code);
alter table fu_form_record add index idx_record_patient (patient_id, form_id), add index idx_record_task (task_id);
alter table fu_form_record_value add index idx_value_record (record_id), add index idx_value_patient (patient_id, var_code);
alter table fu_plan_followup add index idx_plan_followup_group (group_id);
alter table fu_plan_followup_form add index idx_pff_plan (plan_id);
alter table fu_plan_education add index idx_plan_edu_group (group_id);
alter table fu_plan_drug add index idx_plan_drug_group (group_id);
alter table fu_plan_exercise add index idx_plan_ex_group (group_id);
alter table fu_plan_diet add index idx_plan_diet_group (group_id);
alter table fu_doctor add index idx_doctor_user (user_id), add index idx_doctor_phone (phone);
alter table fu_patient add index idx_patient_user (user_id), add index idx_patient_name_phone (name, phone), add index idx_patient_id_card (id_card);
alter table fu_patient_archive add index idx_archive_patient (patient_id);
alter table fu_patient_doctor add index idx_pd_doctor (doctor_id, bind_status, group_id), add index idx_pd_patient (patient_id);
alter table fu_patient_relative add index idx_relative_user (user_id);
alter table fu_visit_record add index idx_visit_patient (patient_id), add index idx_visit_next (next_visit_date);
alter table fu_patient_plan add index idx_pp_patient (patient_id, status), add index idx_pp_doctor (doctor_id, status);
alter table fu_followup_task add index idx_task_doctor (doctor_id, status, plan_time), add index idx_task_patient (patient_id, plan_time), add index idx_task_plan (patient_plan_id, plan_followup_id);
alter table fu_task_form add index idx_tf_task (task_id);
alter table fu_remind add index idx_remind_send (send_status, remind_time), add index idx_remind_patient (patient_id, remind_type, biz_id);
alter table fu_alert_record add index idx_alert_doctor (doctor_id, handle_status);
alter table fu_wx_account add unique index uk_wx_openid (appid, openid, account_type, del_flag);

-- ----------------------------
-- 额外菜单与按钮权限
-- ----------------------------
insert into sys_menu values(3100, '工作台', 3000, 0, 'dashboard', 'followup/dashboard/index', '', 'N', 'Y', 'C', '0', '0', 'followup:stats:dashboard', 'dashboard', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访工作台');
insert into sys_menu values(31001, '平台概览', 3100, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:stats:overview', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3101, '任务日历', 3000, 30, 'calendar', 'followup/calendar/index', '', 'N', 'Y', 'C', '0', '0', 'followup:followupTask:list', 'date', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '任务日历');
insert into sys_menu values(3102, '数据治理', 3000, 31, 'govern', 'followup/govern/index', '', 'N', 'Y', 'C', '0', '0', 'followup:govern:import', 'upload', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '历史数据导入与科研导出');
insert into sys_menu values(31021, '科研数据导出', 3102, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:govern:export', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(31022, '变量明细导入', 3102, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:formVariable:import', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(31023, '文章审核', 3102, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'followup:article:audit', '#', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_menu values(3103, '健康方案配置', 3000, 1, 'scheme', 'followup/scheme/index', '', 'N', 'Y', 'C', '0', '0', 'followup:projectGroup:list', 'tree', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '按项目组别配置随访/宣教/用药/运动/饮食方案');

-- ----------------------------
-- 角色：随访运营、医生（权限按需在后台调整）
-- ----------------------------
insert into sys_role values(30, '随访运营', 'followup_operator', 30, '1', 1, 1, '0', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访平台运营人员');
insert into sys_role values(31, '随访医生', 'followup_doctor', 31, '1', 1, 1, '0', '0', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '医生 PC 端，数据范围由业务层限定为本人患者');
insert into sys_role_menu select 30, menu_id from sys_menu where menu_id = 3000 or parent_id = 3000 or perms like 'followup:%';
insert into sys_role_menu select 31, menu_id from sys_menu where perms in ('followup:stats:dashboard')
    or perms like 'followup:patient:%' or perms like 'followup:patientArchive:%' or perms like 'followup:patientPlan:%'
    or perms like 'followup:followupTask:%' or perms like 'followup:article:%' or perms like 'followup:visitRecord:%'
    or perms like 'followup:alertRecord:%' or perms in ('followup:projectGroup:list', 'followup:planFollowup:query', 'followup:project:list', 'followup:project:query');
-- 健康方案配置页面复用 projectGroup:list 权限标识，但医生无方案维护权限，不授予该菜单
delete from sys_role_menu where role_id = 31 and menu_id = 3103;
insert into sys_role_menu values (31, 3000);

-- ----------------------------
-- 字典
-- ----------------------------
insert into sys_dict_type values(300, '随访项目状态', 'fu_project_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '初始化->已发布->已关闭->已发布');
insert into sys_dict_type values(301, '随访项目类型', 'fu_project_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(302, '表单发布状态', 'fu_form_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(303, '表单变量类型', 'fu_var_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(304, '随访类型', 'fu_followup_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(305, '随访方式', 'fu_followup_mode', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(306, '方案生效状态', 'fu_effect_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(307, '健康方案状态', 'fu_plan_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(308, '随访任务状态', 'fu_task_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(309, '文章状态', 'fu_article_status', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '草稿->待审核->正式');
insert into sys_dict_type values(310, '预警级别', 'fu_alert_level', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(311, '预警处理状态', 'fu_alert_handle', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(312, '提醒类型', 'fu_remind_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(313, '项目人员类型', 'fu_member_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_type values(314, '餐次', 'fu_meal_type', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');

insert into sys_dict_data values(3000, 1, '初始化', '0', 'fu_project_status', '', 'info', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3001, 2, '已发布', '1', 'fu_project_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3002, 3, '已关闭', '2', 'fu_project_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3003, 1, '临床研究', '1', 'fu_project_type', '', 'primary', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3004, 2, '专病随访', '2', 'fu_project_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3005, 3, '真实世界研究', '3', 'fu_project_type', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3006, 1, '草稿', '0', 'fu_form_status', '', 'info', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3007, 2, '已发布', '1', 'fu_form_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3008, 1, '单行文本', 'text', 'fu_var_type', '', '', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3009, 2, '多行文本', 'textarea', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3010, 3, '数值', 'number', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3011, 4, '单选', 'radio', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3012, 5, '多选', 'checkbox', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3013, 6, '下拉', 'select', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3014, 7, '日期', 'date', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3015, 8, '日期时间', 'datetime', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3016, 9, '附件', 'file', 'fu_var_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3017, 1, '单次随访', '1', 'fu_followup_type', '', 'primary', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3018, 2, '周期随访', '2', 'fu_followup_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3019, 1, '医生填写', '1', 'fu_followup_mode', '', 'primary', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3020, 2, '患者填写', '2', 'fu_followup_mode', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3021, 1, '生效', '0', 'fu_effect_status', '', 'success', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3022, 2, '失效', '1', 'fu_effect_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3023, 1, '进行中', '0', 'fu_plan_status', '', 'success', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3024, 2, '已切换', '1', 'fu_plan_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3025, 3, '已取消', '2', 'fu_plan_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3026, 1, '待执行', '0', 'fu_task_status', '', 'warning', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3027, 2, '已执行', '1', 'fu_task_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3028, 3, '已取消', '2', 'fu_task_status', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3029, 1, '草稿', '0', 'fu_article_status', '', 'info', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3030, 2, '待审核', '1', 'fu_article_status', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3031, 3, '正式', '2', 'fu_article_status', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3032, 4, '驳回', '3', 'fu_article_status', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3033, 1, '提示', '1', 'fu_alert_level', '', 'info', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3034, 2, '警告', '2', 'fu_alert_level', '', 'warning', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3035, 3, '危急', '3', 'fu_alert_level', '', 'danger', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3036, 1, '待处理', '0', 'fu_alert_handle', '', 'warning', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3037, 2, '已处理', '1', 'fu_alert_handle', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3038, 3, '忽略', '2', 'fu_alert_handle', '', 'info', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3039, 1, '随访', 'followup', 'fu_remind_type', '', '', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3040, 2, '复诊', 'visit', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3041, 3, '用药', 'drug', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3042, 4, '运动', 'exercise', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3043, 5, '饮食', 'diet', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3044, 6, '宣教', 'education', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3045, 7, '预警', 'alert', 'fu_remind_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3046, 1, '企业人员', '1', 'fu_member_type', '', 'primary', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3047, 2, '医生', '2', 'fu_member_type', '', 'success', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3048, 1, '早餐', 'breakfast', 'fu_meal_type', '', '', 'Y', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3049, 2, '午餐', 'lunch', 'fu_meal_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3050, 3, '晚餐', 'dinner', 'fu_meal_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');
insert into sys_dict_data values(3051, 4, '加餐', 'snack', 'fu_meal_type', '', '', 'N', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '');

-- ----------------------------
-- 产品化：菜单拆分与框架菜单停用（同 update/update_followup_20261229_product.sql）
-- ----------------------------

-- 1. 业务一级菜单（系统监控、系统管理排在最后）
delete from sys_menu where menu_id in (3200, 3201, 3202, 3203, 3204, 3205);
insert into sys_menu values(3200, '患者中心', 0, 1, 'patient-center', null, '', 'N', 'Y', 'M', '0', '0', '', 'peoples', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '患者档案、健康方案、就诊与填写记录');
insert into sys_menu values(3201, '随访执行', 0, 2, 'followup-work', null, '', 'N', 'Y', 'M', '0', '0', '', 'date', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访任务、日历、预警与提醒');
insert into sys_menu values(3202, '方案配置', 0, 3, 'scheme-config', null, '', 'N', 'Y', 'M', '0', '0', '', 'form', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '健康方案与 CRF 表单');
insert into sys_menu values(3203, '项目与人员', 0, 4, 'project-center', null, '', 'N', 'Y', 'M', '0', '0', '', 'tree', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '随访项目、医生与合作企业');
insert into sys_menu values(3204, '知识库与字典', 0, 5, 'knowledge', null, '', 'N', 'Y', 'M', '0', '0', '', 'education', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '宣教文章与用药、运动、饮食字典');
insert into sys_menu values(3205, '规则与数据', 0, 6, 'rule-data', null, '', 'N', 'Y', 'M', '0', '0', '', 'chart', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '预警规则与数据治理');

-- 2. 业务页面归入新的一级菜单（菜单 ID、权限标识、组件路径不变）
update sys_menu set parent_id = 3200, order_num = 1 where menu_id = 3019; -- 患者
update sys_menu set parent_id = 3200, order_num = 2 where menu_id = 3020; -- 健康档案
update sys_menu set parent_id = 3200, order_num = 3 where menu_id = 3023; -- 患者健康方案
update sys_menu set parent_id = 3200, order_num = 4 where menu_id = 3022; -- 就诊记录
update sys_menu set parent_id = 3200, order_num = 5 where menu_id = 3021; -- 患者医生绑定
update sys_menu set parent_id = 3200, order_num = 6 where menu_id = 3008; -- 表单填写记录
update sys_menu set parent_id = 3201, order_num = 0, visible = '1' where menu_id = 3100; -- 工作台（已并入首页，菜单隐藏、路由保留）
update sys_menu set parent_id = 3201, order_num = 1 where menu_id = 3024; -- 随访任务
update sys_menu set parent_id = 3201, order_num = 2 where menu_id = 3101; -- 任务日历
update sys_menu set parent_id = 3201, order_num = 3 where menu_id = 3027; -- 预警记录
update sys_menu set parent_id = 3201, order_num = 4 where menu_id = 3025; -- 提醒
update sys_menu set parent_id = 3202, order_num = 1 where menu_id = 3103; -- 健康方案配置
update sys_menu set parent_id = 3202, order_num = 2 where menu_id = 3013; -- 随访方案
update sys_menu set parent_id = 3202, order_num = 3 where menu_id = 3014; -- 宣教方案
update sys_menu set parent_id = 3202, order_num = 4 where menu_id = 3015; -- 用药方案
update sys_menu set parent_id = 3202, order_num = 5 where menu_id = 3016; -- 运动方案
update sys_menu set parent_id = 3202, order_num = 6 where menu_id = 3017; -- 饮食方案
update sys_menu set parent_id = 3202, order_num = 7 where menu_id = 3006; -- CRF表单
update sys_menu set parent_id = 3202, order_num = 8 where menu_id = 3007; -- 表单变量
update sys_menu set parent_id = 3203, order_num = 1 where menu_id = 3001; -- 随访项目
update sys_menu set parent_id = 3203, order_num = 2 where menu_id = 3003; -- 项目组别
update sys_menu set parent_id = 3203, order_num = 3 where menu_id = 3002; -- 项目人员
update sys_menu set parent_id = 3203, order_num = 4 where menu_id = 3018; -- 医生
update sys_menu set parent_id = 3203, order_num = 5 where menu_id = 3004; -- 合作企业
update sys_menu set parent_id = 3203, order_num = 6 where menu_id = 3005; -- 企业单位人员
update sys_menu set parent_id = 3204, order_num = 1 where menu_id = 3012; -- 文章
update sys_menu set parent_id = 3204, order_num = 2 where menu_id = 3009; -- 用药字典
update sys_menu set parent_id = 3204, order_num = 3 where menu_id = 3010; -- 运动字典
update sys_menu set parent_id = 3204, order_num = 4 where menu_id = 3011; -- 饮食字典
update sys_menu set parent_id = 3205, order_num = 1 where menu_id = 3026; -- 预警规则
update sys_menu set parent_id = 3205, order_num = 2 where menu_id = 3102; -- 数据治理
-- 原“随访平台”目录已无子菜单，停用
update sys_menu set status = '1' where menu_id = 3000;

-- 3. 角色授权：有任一子菜单权限的角色同时获得所属一级菜单
delete from sys_role_menu where menu_id in (3200, 3201, 3202, 3203, 3204, 3205);
insert into sys_role_menu (role_id, menu_id)
select distinct rm.role_id, m.parent_id from sys_role_menu rm join sys_menu m on m.menu_id = rm.menu_id
 where m.parent_id in (3200, 3201, 3202, 3203, 3204, 3205);

-- 4. 系统监控、系统管理放在业务菜单之后；停用与产品无关的框架菜单（停用可在菜单管理里重新启用）
update sys_menu set order_num = 98 where menu_id = 1761400000000000002; -- 系统监控
update sys_menu set order_num = 99 where menu_id = 1761400000000000001; -- 系统管理
update sys_menu set status = '1' where menu_id in (
  1761400000000000003, -- 系统工具（代码生成等开发工具）
  1761400000000000005, -- 测试菜单
  1761400000000011616, -- 工作流
  1761400000000011618, -- 我的任务
  1761400000000000008, -- AI会话
  1761400000000000004  -- PLUS官网
);

-- 5. 框架演示数据：默认管理员昵称、示例通知公告
update sys_user set nick_name = '系统管理员' where user_id = 1761100000000000001 and nick_name = '疯狂的狮子Li';
update sys_notice set status = '1' where notice_id in (1761800000000000001, 1761800000000000002);
