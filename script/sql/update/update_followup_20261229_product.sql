-- 随访平台产品化：菜单按业务流程拆分、停用与产品无关的框架菜单、清理框架演示数据
-- 已部署过的库执行本脚本；全新安装时 ry_followup.sql 末尾已包含同样内容。可重复执行。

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
