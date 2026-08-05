# -- force utf8mb4 connection charset to avoid mojibake
# SET NAMES utf8mb4;
#
# -- =====================================================
# -- 注册码管理：sys_menu 菜单 + 按钮权限 + 角色授权
# -- 说明：注册码本身存储于 Redis（db 8，key 前缀 register:code:），无需建业务表。
# -- 执行前请确认：sys_menu 无 menu_id 冲突、目标角色 role_id 正确。
# -- 超级管理员（role_id=1）通常无需授权即可看到全部菜单；
# -- 若使用其他角色登录，请将下面 sys_role_menu 的 role_id 改为对应角色。
# -- =====================================================
#
# -- 1. 注册码管理菜单（C，挂在"系统管理" parent_id=1 下）
# INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
# VALUES ('注册码管理', 1, 2000, 'registration_code', 'system/registration_code/index', '', '', 1, 0, 'C', '0', '0', 'system:registration_code:list', 'code', 'admin', sysdate(), '', null, '注册码管理菜单');
#
# -- 记录新菜单 ID
# SET @menuId = LAST_INSERT_ID();
#
# -- 2. 按钮权限（F）
# INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) VALUES
# ('注册码查询', @menuId, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'system:registration_code:query',  '#', 'admin', sysdate(), '', null, ''),
# ('注册码新增', @menuId, 2, '', '', '', '', 1, 0, 'F', '0', '0', 'system:registration_code:add',    '#', 'admin', sysdate(), '', null, ''),
# ('注册码修改', @menuId, 3, '', '', '', '', 1, 0, 'F', '0', '0', 'system:registration_code:edit',   '#', 'admin', sysdate(), '', null, ''),
# ('注册码删除', @menuId, 4, '', '', '', '', 1, 0, 'F', '0', '0', 'system:registration_code:remove', '#', 'admin', sysdate(), '', null, '');
#
