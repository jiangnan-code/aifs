-- 随访平台增量升级（已部署过 ry_followup.sql 的库执行；全新安装直接执行 ry_followup.sql 即可）

-- 1. 表单变量：显示条件、计算公式
alter table fu_form_variable add column show_if varchar(1000) default null comment '显示条件(SpEL)' after regex;
alter table fu_form_variable add column formula varchar(1000) default null comment '计算公式(SpEL)' after show_if;

-- 2. 健康方案配置菜单
insert into sys_menu values(3103, '健康方案配置', 3000, 1, 'scheme', 'followup/scheme/index', '', 'N', 'Y', 'C', '0', '0', 'followup:projectGroup:list', 'tree', '', '', 1761000000000000103, 1761100000000000001, sysdate(), null, null, '按项目组别配置随访/宣教/用药/运动/饮食方案');
insert into sys_role_menu select 30, 3103 from dual where not exists (select 1 from sys_role_menu where role_id = 30 and menu_id = 3103);

-- 3. 医生角色：增加项目查询权限，不授予方案配置菜单
insert into sys_role_menu select 31, menu_id from sys_menu
 where perms in ('followup:project:list', 'followup:project:query')
   and menu_id not in (select menu_id from (select menu_id from sys_role_menu where role_id = 31) t);
delete from sys_role_menu where role_id = 31 and menu_id = 3103;
