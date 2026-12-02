-- =============================================
-- JZone-Boot 数据库初始化脚本（对齐 JZone-Fast 表结构规范）
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 系统用户表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_user`;
CREATE TABLE `jz_sys_user` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(64)     NOT NULL COMMENT '用户名',
    `password`    VARCHAR(128)    NOT NULL COMMENT '密码(BCrypt)',
    `nickname`    VARCHAR(64)              DEFAULT NULL COMMENT '昵称',
    `email`       VARCHAR(128)             DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)              DEFAULT NULL COMMENT '手机号',
    `avatar`      VARCHAR(255)             DEFAULT NULL COMMENT '头像地址',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `dept_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT '部门ID',
    `remark`      VARCHAR(500)             DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ----------------------------
-- 系统角色表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_role`;
CREATE TABLE `jz_sys_role` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_name`   VARCHAR(64)     NOT NULL COMMENT '角色名称',
    `role_code`   VARCHAR(64)     NOT NULL COMMENT '角色编码',
    `sort`        INT             NOT NULL DEFAULT 0 COMMENT '排序',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `remark`      VARCHAR(256)             DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_user_role`;
CREATE TABLE `jz_sys_user_role` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `role_id`     BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色关联表';

-- ----------------------------
-- 菜单权限表 (统一目录、菜单、按钮树)
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_menu`;
CREATE TABLE `jz_sys_menu` (
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父菜单ID',
    `menu_name`       VARCHAR(64)     NOT NULL COMMENT '菜单名称',
    `menu_type`       TINYINT         NOT NULL DEFAULT 1 COMMENT '菜单类型 1目录 2菜单 3按钮',
    `path`            VARCHAR(256)             DEFAULT NULL COMMENT '路由路径',
    `component`       VARCHAR(256)             DEFAULT NULL COMMENT '组件路径',
    `permission_code` VARCHAR(128)             DEFAULT NULL COMMENT '关联权限标识',
    `icon`            VARCHAR(64)              DEFAULT NULL COMMENT '图标',
    `sort`            INT             NOT NULL DEFAULT 0 COMMENT '排序',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `hidden`          TINYINT         NOT NULL DEFAULT 0 COMMENT '0显示 1隐藏',
    `keep_alive`      TINYINT         NOT NULL DEFAULT 0 COMMENT '0不缓存 1缓存',
    `create_time`     DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time`     DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`       VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`       VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统菜单权限表';

-- ----------------------------
-- 角色菜单关联表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_role_menu`;
CREATE TABLE `jz_sys_role_menu` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_id`     BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `menu_id`     BIGINT UNSIGNED NOT NULL COMMENT '菜单/权限ID',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色菜单关联表';

-- ----------------------------
-- 字典类型表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_dict_type`;
CREATE TABLE `jz_sys_dict_type` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dict_name`   VARCHAR(64)     NOT NULL COMMENT '字典名称',
    `dict_type`   VARCHAR(64)     NOT NULL COMMENT '字典类型',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `remark`      VARCHAR(256)             DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典类型表';

-- ----------------------------
-- 字典项表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_dict_item`;
CREATE TABLE `jz_sys_dict_item` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dict_type`   VARCHAR(64)     NOT NULL COMMENT '字典类型',
    `item_label`  VARCHAR(64)     NOT NULL COMMENT '字典标签',
    `item_value`  VARCHAR(64)     NOT NULL COMMENT '字典值',
    `sort`        INT             NOT NULL DEFAULT 0 COMMENT '排序',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `remark`      VARCHAR(256)             DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`   VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典项表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `jz_sys_oper_log`;
CREATE TABLE `jz_sys_oper_log` (
    `oper_id`        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `title`          VARCHAR(50)              DEFAULT '' COMMENT '模块标题',
    `oper_name`      VARCHAR(50)              DEFAULT '' COMMENT '操作人员',
    `oper_url`       VARCHAR(255)             DEFAULT '' COMMENT '请求URL',
    `oper_ip`        VARCHAR(128)             DEFAULT '' COMMENT '操作IP',
    `request_method` VARCHAR(10)              DEFAULT '' COMMENT '请求方式',
    `oper_param`     VARCHAR(2000)            DEFAULT '' COMMENT '请求参数',
    `json_result`    VARCHAR(2000)            DEFAULT '' COMMENT '返回参数',
    `status`         TINYINT         NOT NULL DEFAULT 0 COMMENT '操作状态：0-正常，1-异常',
    `error_msg`      VARCHAR(2000)            DEFAULT '' COMMENT '错误消息',
    `oper_time`      DATETIME                 DEFAULT NULL COMMENT '操作时间',
    `cost_time`      BIGINT                   DEFAULT 0 COMMENT '消耗时间（ms）',
    PRIMARY KEY (`oper_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

-- ----------------------------
-- 示例商品表
-- ----------------------------
DROP TABLE IF EXISTS `jz_demo_product`;
CREATE TABLE `jz_demo_product` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_name` VARCHAR(100)    NOT NULL COMMENT '商品名称',
    `product_code` VARCHAR(50)     NOT NULL COMMENT '商品编号',
    `category`     VARCHAR(50)              DEFAULT NULL COMMENT '分类',
    `price`        DECIMAL(10, 2)           DEFAULT NULL COMMENT '价格',
    `stock`        INT                      DEFAULT NULL COMMENT '库存数量',
    `status`       TINYINT         NOT NULL DEFAULT 1 COMMENT '状态 1上架 0下架',
    `remark`       VARCHAR(500)             DEFAULT NULL COMMENT '备注',
    `create_time`  DATETIME                 DEFAULT NULL COMMENT '创建时间',
    `update_time`  DATETIME                 DEFAULT NULL COMMENT '更新时间',
    `create_by`    VARCHAR(64)              DEFAULT NULL COMMENT '创建人',
    `update_by`    VARCHAR(64)              DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_code` (`product_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品表(示例)';

-- =============================================
-- 初始化数据
-- =============================================

-- 超级管理员（密码：admin123，BCrypt 加密）
INSERT INTO `jz_sys_user` (`id`, `username`, `password`, `nickname`, `status`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 1, NOW(), NOW(), 'system', 'system');

-- 超级管理员角色
INSERT INTO `jz_sys_role` (`id`, `role_name`, `role_code`, `sort`, `status`, `remark`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES (1, '超级管理员', 'admin', 1, 1, '系统内置超级管理员', NOW(), NOW(), 'system', 'system');

-- 用户角色关联
INSERT INTO `jz_sys_user_role` (`user_id`, `role_id`, `create_time`, `create_by`)
VALUES (1, 1, NOW(), 'system');

-- 系统菜单与权限数据（menu_type: 1目录, 2菜单, 3按钮）
INSERT INTO `jz_sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `permission_code`, `icon`, `sort`, `status`, `hidden`, `keep_alive`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES
(100, 0,   '系统管理', 1, '/system',      NULL,                 NULL,                  'Setting',     10, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(101, 100, '用户管理', 2, '/system/user', 'system/user/index',  'sys:user:query',      'User',         1, 1, 0, 1, NOW(), NOW(), 'system', 'system'),
(102, 101, '用户查询', 3, NULL,           NULL,                 'sys:user:query',      NULL,           1, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(103, 101, '用户新增', 3, NULL,           NULL,                 'sys:user:create',     NULL,           2, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(104, 101, '用户编辑', 3, NULL,           NULL,                 'sys:user:update',     NULL,           3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(105, 101, '用户删除', 3, NULL,           NULL,                 'sys:user:delete',     NULL,           4, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(110, 100, '角色管理', 2, '/system/role', 'system/role/index',  'sys:role:query',      'UserFilled',   2, 1, 0, 1, NOW(), NOW(), 'system', 'system'),
(111, 110, '角色查询', 3, NULL,           NULL,                 'sys:role:query',      NULL,           1, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(112, 110, '角色新增', 3, NULL,           NULL,                 'sys:role:create',     NULL,           2, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(113, 110, '角色编辑', 3, NULL,           NULL,                 'sys:role:update',     NULL,           3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(114, 110, '角色删除', 3, NULL,           NULL,                 'sys:role:delete',     NULL,           4, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(120, 100, '菜单管理', 2, '/system/menu', 'system/menu/index',  'sys:menu:query',      'Menu',         3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(121, 120, '菜单查询', 3, NULL,           NULL,                 'sys:menu:query',      NULL,           1, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(122, 120, '菜单新增', 3, NULL,           NULL,                 'sys:menu:create',     NULL,           2, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(123, 120, '菜单编辑', 3, NULL,           NULL,                 'sys:menu:update',     NULL,           3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(124, 120, '菜单删除', 3, NULL,           NULL,                 'sys:menu:delete',     NULL,           4, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(130, 100, '字典管理', 2, '/system/dict', 'system/dict/index',  'sys:dict:query',      'Collection',   4, 1, 0, 1, NOW(), NOW(), 'system', 'system'),
(131, 130, '字典查询', 3, NULL,           NULL,                 'sys:dict:query',      NULL,           1, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(132, 130, '字典新增', 3, NULL,           NULL,                 'sys:dict:create',     NULL,           2, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(133, 130, '字典编辑', 3, NULL,           NULL,                 'sys:dict:update',     NULL,           3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(134, 130, '字典删除', 3, NULL,           NULL,                 'sys:dict:delete',     NULL,           4, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(200, 0,   '示例模块', 1, '/demo',        NULL,                 NULL,                  'GoodsFilled', 20, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(201, 200, '商品管理', 2, '/demo/product','demo/product/index', 'demo:product:query',  'Goods',        1, 1, 0, 1, NOW(), NOW(), 'system', 'system'),
(202, 201, '商品查询', 3, NULL,           NULL,                 'demo:product:query',  NULL,           1, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(203, 201, '商品新增', 3, NULL,           NULL,                 'demo:product:create', NULL,           2, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(204, 201, '商品编辑', 3, NULL,           NULL,                 'demo:product:update', NULL,           3, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(205, 201, '商品删除', 3, NULL,           NULL,                 'demo:product:delete', NULL,           4, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(206, 201, '商品导入', 3, NULL,           NULL,                 'demo:product:import', NULL,           5, 1, 0, 0, NOW(), NOW(), 'system', 'system'),
(207, 201, '商品导出', 3, NULL,           NULL,                 'demo:product:export', NULL,           6, 1, 0, 0, NOW(), NOW(), 'system', 'system');

-- 管理员角色菜单关联
INSERT INTO `jz_sys_role_menu` (`role_id`, `menu_id`, `create_time`, `create_by`)
SELECT 1, `id`, NOW(), 'system' FROM `jz_sys_menu`;

-- 示例商品数据
INSERT INTO `jz_demo_product`
(`id`, `product_name`, `product_code`, `category`, `price`, `stock`, `status`, `remark`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES
(1, '机械键盘 K8 Pro', 'KB-001', '数码外设', 599.00, 120, 1, '无线/有线双模', NOW(), NOW(), 'system', 'system'),
(2, '罗技 G502 鼠标', 'MS-002', '数码外设', 299.00, 80, 1, '游戏鼠标', NOW(), NOW(), 'system', 'system'),
(3, 'Dell U2723QE 显示器', 'MN-003', '显示设备', 3999.00, 25, 1, '4K 60Hz', NOW(), NOW(), 'system', 'system'),
(4, 'Sony WH-1000XM5', 'HP-004', '音频设备', 2299.00, 45, 1, '头戴降噪耳机', NOW(), NOW(), 'system', 'system'),
(5, 'Apple Magic Trackpad', 'TP-005', '输入设备', 999.00, 30, 0, '已下架示例', NOW(), NOW(), 'system', 'system'),
(6, '海康 C2000 Pro 1TB', 'HD-006', '存储设备', 459.00, 200, 1, 'NVMe 固态硬盘', NOW(), NOW(), 'system', 'system'),
(7, '海盗船 DDR5 16G', 'MM-007', '内存', 499.00, 150, 1, 'DDR5 5600MHz', NOW(), NOW(), 'system', 'system'),
(8, '绿联 Type-C 扩展坞', 'HB-008', '配件', 199.00, 300, 1, '7合1扩展坞', NOW(), NOW(), 'system', 'system');

-- 基础字典：用户状态
INSERT INTO `jz_sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `remark`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES (1, '用户状态', 'sys_user_status', 1, '用户状态字典', NOW(), NOW(), 'system', 'system');

INSERT INTO `jz_sys_dict_item` (`id`, `dict_type`, `item_label`, `item_value`, `sort`, `status`, `create_time`, `update_time`, `create_by`, `update_by`)
VALUES
(1, 'sys_user_status', '启用', '1', 1, 1, NOW(), NOW(), 'system', 'system'),
(2, 'sys_user_status', '禁用', '0', 2, 1, NOW(), NOW(), 'system', 'system');

SET FOREIGN_KEY_CHECKS = 1;
