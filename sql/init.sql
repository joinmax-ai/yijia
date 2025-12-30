-- ============================================================
-- 宜家电子商城数据库初始化脚本
-- 生成时间: 2025-12-22
-- 更新时间: 2025-12-23 (添加DROP TABLE, 更新admin密码)
-- ============================================================

-- ============================================================
-- 删除所有表（按依赖顺序，先删除关联表）
-- ============================================================

-- 删除关联表
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `sys_role_menu`;

-- 删除系统管理表
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_menu`;
DROP TABLE IF EXISTS `sys_notice`;
DROP TABLE IF EXISTS `sys_dict_data`;
DROP TABLE IF EXISTS `sys_dict_type`;
DROP TABLE IF EXISTS `sys_config`;

-- 删除业务关联表
DROP TABLE IF EXISTS `t_seckill_order`;
DROP TABLE IF EXISTS `t_seckill_product`;
DROP TABLE IF EXISTS `t_seckill_activity`;
DROP TABLE IF EXISTS `t_member_coupon`;
DROP TABLE IF EXISTS `t_member_points`;
DROP TABLE IF EXISTS `t_member_address`;
DROP TABLE IF EXISTS `t_member_favorite`;
DROP TABLE IF EXISTS `t_cart_item`;
DROP TABLE IF EXISTS `t_return_apply`;
DROP TABLE IF EXISTS `t_order_item`;
DROP TABLE IF EXISTS `t_order`;
DROP TABLE IF EXISTS `t_product_message`;
DROP TABLE IF EXISTS `t_product_sku`;
DROP TABLE IF EXISTS `t_product`;
DROP TABLE IF EXISTS `t_category`;
DROP TABLE IF EXISTS `t_member`;
DROP TABLE IF EXISTS `t_region`;
DROP TABLE IF EXISTS `t_brand`;
DROP TABLE IF EXISTS `t_advertisement`;
DROP TABLE IF EXISTS `t_coupon`;
DROP TABLE IF EXISTS `t_finance_record`;
DROP TABLE IF EXISTS `t_member_level`;
DROP TABLE IF EXISTS `t_help_article`;
DROP TABLE IF EXISTS `t_help_category`;
DROP TABLE IF EXISTS `t_promotion`;
DROP TABLE IF EXISTS `t_message`;

-- ----------------------------
-- 1. 系统管理表 (sys_*)
-- ----------------------------


-- 系统参数配置表
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_name` VARCHAR(100) DEFAULT NULL COMMENT '参数名称',
    `config_key` VARCHAR(100) DEFAULT NULL COMMENT '参数键名',
    `config_value` VARCHAR(500) DEFAULT NULL COMMENT '参数键值',
    `config_type` TINYINT DEFAULT 0 COMMENT '是否系统内置：0否 1是',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数配置表';

-- 字典类型表
CREATE TABLE IF NOT EXISTS `sys_dict_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dict_name` VARCHAR(100) DEFAULT NULL COMMENT '字典名称',
    `dict_type` VARCHAR(100) DEFAULT NULL COMMENT '字典类型',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典类型表';

-- 字典数据表
CREATE TABLE IF NOT EXISTS `sys_dict_data` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dict_type` VARCHAR(100) DEFAULT NULL COMMENT '字典类型',
    `dict_label` VARCHAR(100) DEFAULT NULL COMMENT '字典标签',
    `dict_value` VARCHAR(100) DEFAULT NULL COMMENT '字典键值',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `css_class` VARCHAR(100) DEFAULT NULL COMMENT 'CSS样式',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典数据表';

-- 菜单权限表
CREATE TABLE IF NOT EXISTS `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `menu_name` VARCHAR(50) DEFAULT NULL COMMENT '菜单名称',
    `menu_type` CHAR(1) DEFAULT 'M' COMMENT '菜单类型：M目录 C菜单 F按钮',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    `component` VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    `perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见：0隐藏 1显示',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';

-- 通知公告表
CREATE TABLE IF NOT EXISTS `sys_notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `notice_title` VARCHAR(200) DEFAULT NULL COMMENT '公告标题',
    `notice_type` TINYINT DEFAULT 1 COMMENT '公告类型：1通知 2公告',
    `notice_content` TEXT COMMENT '公告内容',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0关闭 1正常',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';

-- 后台角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_name` VARCHAR(30) DEFAULT NULL COMMENT '角色名称',
    `role_key` VARCHAR(100) DEFAULT NULL COMMENT '角色标识',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台角色表';

-- 角色与菜单关联表
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色与菜单关联表';

-- 后台用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(30) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(30) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台用户表（管理员）';

-- 用户与角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户与角色关联表';

-- ----------------------------
-- 2. 业务表 (t_*)
-- ----------------------------

-- 品目信息表（商品分类）
CREATE TABLE IF NOT EXISTS `t_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(50) DEFAULT NULL COMMENT '品目代码',
    `name` VARCHAR(100) DEFAULT NULL COMMENT '品目名称',
    `parent_code` VARCHAR(50) DEFAULT NULL COMMENT '父级代码',
    `level` INT DEFAULT 1 COMMENT '层级',
    `has_child` TINYINT(1) DEFAULT 0 COMMENT '是否有子级',
    `icon` VARCHAR(500) DEFAULT NULL COMMENT '分类图标URL',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_code` (`parent_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品目信息表（商品分类）';

-- 前台用户表（会员）
CREATE TABLE IF NOT EXISTS `t_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `open_id` VARCHAR(64) DEFAULT NULL COMMENT '微信openId',
    `union_id` VARCHAR(64) DEFAULT NULL COMMENT '微信unionId',
    `username` VARCHAR(30) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `nickname` VARCHAR(30) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `birthday` VARCHAR(20) DEFAULT NULL COMMENT '生日',
    `points` INT DEFAULT 0 COMMENT '积分',
    `growth_value` INT DEFAULT 0 COMMENT '成长值',
    `level_id` BIGINT DEFAULT NULL COMMENT '会员等级ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_open_id` (`open_id`),
    KEY `idx_union_id` (`union_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_level_id` (`level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='前台用户表（会员）';

-- 订单表
DROP TABLE IF EXISTS `t_order`;
CREATE TABLE IF NOT EXISTS `t_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` VARCHAR(64) NOT NULL COMMENT '电商订单号',
    `mall_order_id` VARCHAR(64) DEFAULT NULL COMMENT '电子卖场订单号',
    `member_id` BIGINT DEFAULT NULL COMMENT '会员ID',
    `status` TINYINT DEFAULT 1 COMMENT '订单状态：0待支付 1已支付 2已接单 3已发货 4已完成 5已取消 6退款中 7已退款',
    `order_time` DATETIME DEFAULT NULL COMMENT '下单时间',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '订单总金额',
    `pay_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '实付金额',
    `freight` DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费',
    `buyer_name` VARCHAR(200) DEFAULT NULL COMMENT '采购单位名称',
    `buyer_code` VARCHAR(50) DEFAULT NULL COMMENT '采购单位统一社会信用代码',
    `consignee_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人姓名',
    `consignee_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货人电话',
    `province_code` VARCHAR(20) DEFAULT NULL COMMENT '省代码',
    `province_name` VARCHAR(50) DEFAULT NULL COMMENT '省名称',
    `city_code` VARCHAR(20) DEFAULT NULL COMMENT '市代码',
    `city_name` VARCHAR(50) DEFAULT NULL COMMENT '市名称',
    `district_code` VARCHAR(20) DEFAULT NULL COMMENT '区县代码',
    `district_name` VARCHAR(50) DEFAULT NULL COMMENT '区县名称',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `zip_code` VARCHAR(10) DEFAULT NULL COMMENT '邮编',
    `invoice_type` TINYINT DEFAULT 1 COMMENT '发票类型：1专票 2普票 3电子普票',
    `invoice_title` VARCHAR(200) DEFAULT NULL COMMENT '发票抬头',
    `invoice_tax_no` VARCHAR(50) DEFAULT NULL COMMENT '税号',
    `invoice_bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
    `invoice_bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `invoice_address` VARCHAR(200) DEFAULT NULL COMMENT '发票地址',
    `invoice_phone` VARCHAR(20) DEFAULT NULL COMMENT '发票电话',
    `invoice_email` VARCHAR(100) DEFAULT NULL COMMENT '发票邮箱',
    `logistics_company` VARCHAR(50) DEFAULT NULL COMMENT '物流公司',
    `logistics_company_code` VARCHAR(50) DEFAULT NULL COMMENT '物流公司代码',
    `logistics_tracking_no` VARCHAR(50) DEFAULT NULL COMMENT '物流单号',
    `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '签收时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `required_delivery_date` VARCHAR(50) DEFAULT NULL COMMENT '要求送达日期',
    `pay_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：wechat微信 alipay支付宝',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '交易流水号',
    `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_mall_order_id` (`mall_order_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_status` (`status`),
    KEY `idx_order_time` (`order_time`),
    KEY `idx_member_status` (`member_id`, `status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `t_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` VARCHAR(64) NOT NULL COMMENT '电商订单号',
    `sku` VARCHAR(64) DEFAULT NULL COMMENT '商品SKU',
    `name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '小计金额',
    `tax_rate` DECIMAL(5,4) DEFAULT 0.0000 COMMENT '税率',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_sku` (`sku`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- 商品表
CREATE TABLE IF NOT EXISTS `t_product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sku` VARCHAR(64) NOT NULL COMMENT '商品编码（唯一）',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `brand_id` VARCHAR(50) DEFAULT NULL COMMENT '品牌ID',
    `model` VARCHAR(100) DEFAULT NULL COMMENT '型号',
    `category_code` VARCHAR(50) DEFAULT NULL COMMENT '电子卖场品目代码',
    `category_name` VARCHAR(100) DEFAULT NULL COMMENT '品目名称',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售价（含税）',
    `market_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '市场价',
    `tax_rate` DECIMAL(5,4) DEFAULT 0.0000 COMMENT '税率',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '计量单位',
    `weight` DECIMAL(10,3) DEFAULT 0.000 COMMENT '重量(kg)',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1上架 0下架',
    `main_image` VARCHAR(500) DEFAULT NULL COMMENT '主图URL',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '商品简介/描述',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku` (`sku`),
    KEY `idx_category_code` (`category_code`),
    KEY `idx_status` (`status`),
    KEY `idx_brand_status` (`brand_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 商品SKU表
CREATE TABLE IF NOT EXISTS `t_product_sku` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_code` VARCHAR(64) DEFAULT NULL COMMENT 'SKU编码',
    `sku_name` VARCHAR(200) DEFAULT NULL COMMENT 'SKU名称',
    `spec_values` TEXT COMMENT '规格属性JSON',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格',
    `original_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '原价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `image` VARCHAR(500) DEFAULT NULL COMMENT 'SKU图片',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_sku_code` (`sku_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';

-- 商品变更消息表
CREATE TABLE IF NOT EXISTS `t_product_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sku` VARCHAR(64) DEFAULT NULL COMMENT '商品SKU',
    `type` TINYINT DEFAULT 1 COMMENT '变更类型：1新增 2价格变更 3库存变更 4状态变更 5信息变更',
    `content` TEXT COMMENT '变更内容(JSON)',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_sku` (`sku`),
    KEY `idx_type` (`type`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品变更消息表';

-- 地区信息表
CREATE TABLE IF NOT EXISTS `t_region` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(20) NOT NULL COMMENT '地区代码',
    `name` VARCHAR(50) DEFAULT NULL COMMENT '地区名称',
    `parent_code` VARCHAR(20) DEFAULT NULL COMMENT '父级代码',
    `level` TINYINT DEFAULT 1 COMMENT '层级：1省 2市 3区县',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_code` (`parent_code`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地区信息表';

-- 购物车项表
CREATE TABLE IF NOT EXISTS `t_cart_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `sku` VARCHAR(64) NOT NULL COMMENT '商品SKU',
    `name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '商品价格',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `main_image` VARCHAR(500) DEFAULT NULL COMMENT '商品主图',
    `checked` TINYINT DEFAULT 1 COMMENT '是否选中：0否 1是',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_sku` (`member_id`, `sku`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车项表';

-- 会员收货地址表
CREATE TABLE IF NOT EXISTS `t_member_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `province_code` VARCHAR(20) DEFAULT NULL COMMENT '省份代码',
    `province_name` VARCHAR(50) DEFAULT NULL COMMENT '省份名称',
    `city_code` VARCHAR(20) DEFAULT NULL COMMENT '城市代码',
    `city_name` VARCHAR(50) DEFAULT NULL COMMENT '城市名称',
    `district_code` VARCHAR(20) DEFAULT NULL COMMENT '区县代码',
    `district_name` VARCHAR(50) DEFAULT NULL COMMENT '区县名称',
    `address` VARCHAR(200) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：0否 1是',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员收货地址表';

-- 会员收藏表
CREATE TABLE IF NOT EXISTS `t_member_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_sku` VARCHAR(64) DEFAULT NULL COMMENT '商品SKU',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    `product_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '商品价格',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_product` (`member_id`, `product_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员收藏表';

-- 退货申请表
CREATE TABLE IF NOT EXISTS `t_return_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` VARCHAR(64) NOT NULL COMMENT '订单ID',
    `order_item_id` BIGINT DEFAULT NULL COMMENT '订单项ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `sku` VARCHAR(64) DEFAULT NULL COMMENT '商品SKU',
    `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称',
    `quantity` INT DEFAULT 1 COMMENT '退货数量',
    `reason` VARCHAR(200) DEFAULT NULL COMMENT '退货原因',
    `description` TEXT COMMENT '问题描述',
    `images` TEXT COMMENT '图片JSON',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0待审核 1审核通过 2审核拒绝 3退货完成',
    `refund_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    `logistics_company` VARCHAR(50) DEFAULT NULL COMMENT '物流公司',
    `logistics_no` VARCHAR(50) DEFAULT NULL COMMENT '物流单号',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `handle_note` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退货申请表';

-- ----------------------------
-- 3. 初始化字典数据
-- ----------------------------

-- 初始化字典类型
INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`) VALUES
('用户性别', 'sys_user_sex', 1, '用户性别列表'),
('系统开关', 'sys_normal_disable', 1, '系统开关列表'),
('公告类型', 'sys_notice_type', 1, '通知公告类型'),
('订单状态', 'order_status', 1, '订单状态列表'),
('商品状态', 'product_status', 1, '商品状态列表'),
('发票类型', 'invoice_type', 1, '发票类型列表'),
('商品变更类型', 'product_change_type', 1, '商品变更类型列表');

-- 初始化字典数据
INSERT INTO `sys_dict_data` (`dict_type`, `dict_label`, `dict_value`, `sort`, `status`, `is_default`) VALUES
('sys_user_sex', '未知', '0', 1, 1, 1),
('sys_user_sex', '男', '1', 2, 1, 0),
('sys_user_sex', '女', '2', 3, 1, 0),
('sys_normal_disable', '启用', '1', 1, 1, 1),
('sys_normal_disable', '禁用', '0', 2, 1, 0),
('sys_notice_type', '通知', '1', 1, 1, 1),
('sys_notice_type', '公告', '2', 2, 1, 0),
('order_status', '待发货', '1', 1, 1, 0),
('order_status', '已接单', '2', 2, 1, 0),
('order_status', '已发货', '3', 3, 1, 0),
('order_status', '已签收', '4', 4, 1, 0),
('order_status', '已取消', '5', 5, 1, 0),
('order_status', '退货中', '6', 6, 1, 0),
('order_status', '已退货', '7', 7, 1, 0),
('product_status', '下架', '0', 1, 1, 0),
('product_status', '上架', '1', 2, 1, 1),
('invoice_type', '专票', '1', 1, 1, 0),
('invoice_type', '普票', '2', 2, 1, 0),
('invoice_type', '电子普票', '3', 3, 1, 0),
('product_change_type', '新增', '1', 1, 1, 0),
('product_change_type', '价格变更', '2', 2, 1, 0),
('product_change_type', '库存变更', '3', 3, 1, 0),
('product_change_type', '状态变更', '4', 4, 1, 0),
('product_change_type', '信息变更', '5', 5, 1, 0);

-- 初始化站点配置 (包括协议)
INSERT INTO `sys_config` (`config_name`, `config_key`, `config_value`, `config_type`, `remark`) VALUES 
('隐私政策', 'site.privacy_policy', '<h3>隐私政策</h3><p>欢迎您使用宜家商城！我们非常重视您的隐私保护...</p>', 1, '已启用的隐私政策'),
('用户协议', 'site.user_agreement', '<h3>用户协议</h3><p>欢迎您注册宜家商城账号！请仔细阅读以下条款...</p>', 1, '已启用的用户协议');


-- ----------------------------
-- 品牌表
-- ----------------------------
DROP TABLE IF EXISTS `t_brand`;
CREATE TABLE `t_brand` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
    `name` VARCHAR(100) NOT NULL COMMENT '品牌名称',
    `logo` VARCHAR(500) DEFAULT NULL COMMENT '品牌Logo',
    `first_letter` VARCHAR(1) DEFAULT NULL COMMENT '首字母',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    KEY `idx_first_letter` (`first_letter`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌表';

-- ----------------------------
-- 广告表（首页轮播图等）
-- ----------------------------
DROP TABLE IF EXISTS `t_advertisement`;
CREATE TABLE `t_advertisement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '广告ID',
    `name` VARCHAR(100) NOT NULL COMMENT '广告名称',
    `position` VARCHAR(50) NOT NULL COMMENT '广告位置：home_banner首页轮播',
    `image` VARCHAR(500) NOT NULL COMMENT '图片URL',
    `link` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `link_type` TINYINT DEFAULT 0 COMMENT '链接类型：0无链接 1商品 2分类 3外部链接',
    `link_value` VARCHAR(200) DEFAULT NULL COMMENT '链接值（商品SKU/分类Code/URL）',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_position` (`position`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告表';

-- ----------------------------
-- 优惠券表
-- ----------------------------
DROP TABLE IF EXISTS `t_coupon`;
CREATE TABLE `t_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` TINYINT DEFAULT 1 COMMENT '类型：1满减 2折扣 3直减',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '优惠金额/折扣率',
    `min_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `total_count` INT DEFAULT 0 COMMENT '发放总量（0无限）',
    `receive_count` INT DEFAULT 0 COMMENT '已领取数量',
    `use_count` INT DEFAULT 0 COMMENT '已使用数量',
    `per_limit` INT DEFAULT 1 COMMENT '每人限领数量',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用 2已过期',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_time` (`start_time`, `end_time`),
    KEY `idx_status_endtime` (`status`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- ----------------------------
-- 会员优惠券表
-- ----------------------------
DROP TABLE IF EXISTS `t_member_coupon`;
CREATE TABLE `t_member_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0未使用 1已使用 2已过期',
    `order_id` VARCHAR(50) DEFAULT NULL COMMENT '使用订单号',
    `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员优惠券表';

-- ----------------------------
-- 财务流水表
-- ----------------------------
DROP TABLE IF EXISTS `t_finance_record`;
CREATE TABLE `t_finance_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `trade_no` VARCHAR(50) NOT NULL COMMENT '流水号',
    `order_id` VARCHAR(50) DEFAULT NULL COMMENT '关联订单号',
    `type` TINYINT NOT NULL COMMENT '类型：1收入 2支出 3退款',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
    `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    `pay_method` TINYINT DEFAULT NULL COMMENT '支付方式：1支付宝 2微信 3银行卡 4线下',
    `counter_account` VARCHAR(100) DEFAULT NULL COMMENT '对方账户',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0待确认 1已确认 2已取消',
    `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_trade_no` (`trade_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='财务流水表';

-- ----------------------------
-- 会员积分记录表
-- ----------------------------
DROP TABLE IF EXISTS `t_member_points`;
CREATE TABLE `t_member_points` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `type` TINYINT NOT NULL COMMENT '类型：1获取 2消费 3过期',
    `points` INT NOT NULL COMMENT '积分数',
    `balance` INT DEFAULT 0 COMMENT '积分余额',
    `source` VARCHAR(50) DEFAULT NULL COMMENT '来源：order订单 sign签到 activity活动',
    `order_id` VARCHAR(50) DEFAULT NULL COMMENT '关联订单号',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_type` (`type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分记录表';

-- ----------------------------
-- 会员等级表
-- ----------------------------
DROP TABLE IF EXISTS `t_member_level`;
CREATE TABLE `t_member_level` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `code` VARCHAR(20) NOT NULL COMMENT '等级代码',
    `name` VARCHAR(50) NOT NULL COMMENT '等级名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '等级图标',
    `growth_value` INT DEFAULT 0 COMMENT '所需成长值',
    `discount_rate` DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率',
    `free_shipping_threshold` DECIMAL(10,2) DEFAULT NULL COMMENT '包邮门槛',
    `points_multiplier` DECIMAL(3,1) DEFAULT 1.0 COMMENT '积分倍率',
    `exclusive_service` TINYINT DEFAULT 0 COMMENT '专属客服 0否 1是',
    `priority_shipping` TINYINT DEFAULT 0 COMMENT '优先发货 0否 1是',
    `birthday_gift` TINYINT DEFAULT 0 COMMENT '生日礼包 0否 1是',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_growth_value` (`growth_value`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员等级表';

-- 初始化会员等级数据
INSERT INTO `t_member_level` (`code`, `name`, `growth_value`, `discount_rate`, `free_shipping_threshold`, `points_multiplier`, `exclusive_service`, `priority_shipping`, `birthday_gift`, `sort`, `status`) VALUES
('NORMAL', '普通会员', 0, 1.00, NULL, 1.0, 0, 0, 0, 1, 1),
('SILVER', '白银会员', 1000, 0.98, 99.00, 1.2, 0, 0, 0, 2, 1),
('GOLD', '黄金会员', 5000, 0.95, 49.00, 1.5, 1, 0, 1, 3, 1),
('PLATINUM', '铂金会员', 20000, 0.92, 0.00, 2.0, 1, 1, 1, 4, 1),
('DIAMOND', '钻石会员', 50000, 0.88, 0.00, 3.0, 1, 1, 1, 5, 1);

-- ----------------------------
-- 帮助中心分类表
-- ----------------------------
DROP TABLE IF EXISTS `t_help_category`;
CREATE TABLE `t_help_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帮助中心分类表';

-- ----------------------------
-- 帮助中心文章表
-- ----------------------------
DROP TABLE IF EXISTS `t_help_article`;
CREATE TABLE `t_help_article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帮助中心文章表';

-- ----------------------------
-- 促销活动表
-- ----------------------------
DROP TABLE IF EXISTS `t_promotion`;
CREATE TABLE `t_promotion` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `type` VARCHAR(30) NOT NULL COMMENT '类型：FULL_REDUCTION满减 DISCOUNT折扣 FLASH_SALE限时特价',
    `rules` TEXT COMMENT '活动规则JSON',
    `scope` VARCHAR(20) DEFAULT 'all' COMMENT '适用范围：all全场 category分类 product商品',
    `scope_value` VARCHAR(500) DEFAULT NULL COMMENT '适用范围值',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `discount` DECIMAL(10,2) DEFAULT NULL COMMENT '优惠金额/折扣值',
    `min_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
    `use_limit` INT DEFAULT 0 COMMENT '使用次数限制(0不限)',
    `used_count` INT DEFAULT 0 COMMENT '已使用次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    `description` TEXT COMMENT '活动描述',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='促销活动表';

-- 初始化帮助中心分类
INSERT INTO `t_help_category` (`name`, `icon`, `sort`, `status`) VALUES
('新手指南', 'guide', 1, 1),
('购物流程', 'shopping', 2, 1),
('支付问题', 'payment', 3, 1),
('配送说明', 'delivery', 4, 1),
('售后服务', 'service', 5, 1),
('账户安全', 'security', 6, 1);

-- 初始化促销活动示例
INSERT INTO `t_promotion` (`name`, `type`, `rules`, `scope`, `start_time`, `end_time`, `status`) VALUES
('满100减10', 'full_reduce', '[{"threshold": 100, "reduce": 10}, {"threshold": 200, "reduce": 25}, {"threshold": 300, "reduce": 50}]', 'all', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
('全场9折', 'discount', '{"discount": 0.9, "maxReduce": 100}', 'all', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 0);

-- ----------------------------
-- 秒杀活动表
-- ----------------------------
DROP TABLE IF EXISTS `t_seckill_activity`;
CREATE TABLE `t_seckill_activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `image` VARCHAR(255) DEFAULT NULL COMMENT '活动图片',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0未开始 1进行中 2已结束',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀活动表';

-- ----------------------------
-- 秒杀商品表
-- ----------------------------
DROP TABLE IF EXISTS `t_seckill_product`;
CREATE TABLE `t_seckill_product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
    `seckill_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `stock` INT NOT NULL COMMENT '秒杀库存',
    `sold_count` INT DEFAULT 0 COMMENT '已售数量',
    `limit_count` INT DEFAULT 0 COMMENT '限购数量(0不限)',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀商品表';

-- ----------------------------
-- 秒杀订单表
-- ----------------------------
DROP TABLE IF EXISTS `t_seckill_order`;
CREATE TABLE `t_seckill_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id` VARCHAR(50) NOT NULL COMMENT '订单号',
    `member_id` BIGINT NOT NULL COMMENT '会员ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `seckill_product_id` BIGINT NOT NULL COMMENT '秒杀商品ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `seckill_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态 0待支付 1已支付 2已取消',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_activity_id` (`activity_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀订单表';

-- ----------------------------
-- 消息通知表
-- ----------------------------
DROP TABLE IF EXISTS `t_message`;
CREATE TABLE `t_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `receiver_id` BIGINT DEFAULT 0 COMMENT '接收者ID (0表示全体)',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：system系统 order订单 promotion促销 logistics物流',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `related_id` VARCHAR(50) DEFAULT NULL COMMENT '关联ID',
    `send_time` DATETIME NOT NULL COMMENT '发送时间',
    `read_status` TINYINT DEFAULT 0 COMMENT '已读 0未读 1已读',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_type` (`type`),
    KEY `idx_read_status` (`read_status`),
    KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `sort`, `status`, `remark`) VALUES
(1, '超级管理员', 'admin', 1, 1, '拥有所有权限'),
(2, '运营人员', 'operator', 2, 1, '商品、订单管理'),
(3, '客服人员', 'service', 3, 1, '订单、售后处理');

-- 初始化管理员用户 (密码由用户提供密码是123456，BCrypt加密)
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `status`) VALUES
(1, 'admin', '$2a$10$mn20RGwCmc5zFwNzbyCBF.MmzU2vFPzwb7hW3uHEJfvihODjiMIIK', '超级管理员', 1);

-- 关联用户和角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 初始化前端会员用户 (密码是123456，BCrypt加密，与admin一致)
INSERT INTO `t_member` (`id`, `username`, `password`, `nickname`, `phone`, `status`) VALUES
(1, 'test', '$2a$10$mn20RGwCmc5zFwNzbyCBF.MmzU2vFPzwb7hW3uHEJfvihODjiMIIK', '测试用户', '13800138000', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort`, `visible`, `status`) VALUES
-- ========== 系统管理 ==========
(1, 0, '系统管理', 'M', '/system', NULL, NULL, 'setting', 8, 1, 1),
(2, 1, '用户管理', 'C', '/system/user', 'system/user/index', 'system:user:list', 'user', 1, 1, 1),
(3, 1, '角色管理', 'C', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 2, 1, 1),
(4, 1, '菜单管理', 'C', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3, 1, 1),
(5, 1, '字典管理', 'C', '/system/dict', 'system/dict/index', 'system:dict:list', 'dict', 4, 1, 1),
(6, 1, '参数设置', 'C', '/system/config', 'system/config/index', 'system:config:list', 'edit', 5, 1, 1),
(7, 1, '通知公告', 'C', '/system/notice', 'system/notice/index', 'system:notice:list', 'message', 6, 1, 1),
-- 用户管理按钮权限
(8, 2, '用户新增', 'F', NULL, NULL, 'system:user:add', NULL, 1, 1, 1),
(9, 2, '用户修改', 'F', NULL, NULL, 'system:user:edit', NULL, 2, 1, 1),
(10, 2, '用户删除', 'F', NULL, NULL, 'system:user:delete', NULL, 3, 1, 1),
(59, 2, '重置密码', 'F', NULL, NULL, 'system:user:resetPwd', NULL, 4, 1, 1),
-- 角色管理按钮权限
(11, 3, '角色新增', 'F', NULL, NULL, 'system:role:add', NULL, 1, 1, 1),
(12, 3, '角色修改', 'F', NULL, NULL, 'system:role:edit', NULL, 2, 1, 1),
(13, 3, '角色删除', 'F', NULL, NULL, 'system:role:delete', NULL, 3, 1, 1),
-- 菜单管理按钮权限
(14, 4, '菜单新增', 'F', NULL, NULL, 'system:menu:add', NULL, 1, 1, 1),
(15, 4, '菜单修改', 'F', NULL, NULL, 'system:menu:edit', NULL, 2, 1, 1),
(16, 4, '菜单删除', 'F', NULL, NULL, 'system:menu:delete', NULL, 3, 1, 1),
-- 字典管理按钮权限
(17, 5, '字典新增', 'F', NULL, NULL, 'system:dict:add', NULL, 1, 1, 1),
(18, 5, '字典修改', 'F', NULL, NULL, 'system:dict:edit', NULL, 2, 1, 1),
(19, 5, '字典删除', 'F', NULL, NULL, 'system:dict:delete', NULL, 3, 1, 1),
-- 参数设置按钮权限
(20, 6, '参数新增', 'F', NULL, NULL, 'system:config:add', NULL, 1, 1, 1),
(21, 6, '参数修改', 'F', NULL, NULL, 'system:config:edit', NULL, 2, 1, 1),
(22, 6, '参数删除', 'F', NULL, NULL, 'system:config:delete', NULL, 3, 1, 1),
-- 通知公告按钮权限
(23, 7, '公告新增', 'F', NULL, NULL, 'system:notice:add', NULL, 1, 1, 1),
(24, 7, '公告修改', 'F', NULL, NULL, 'system:notice:edit', NULL, 2, 1, 1),
(25, 7, '公告删除', 'F', NULL, NULL, 'system:notice:delete', NULL, 3, 1, 1),

-- ========== 商品管理 ==========
(26, 0, '商品管理', 'M', '/product', NULL, NULL, 'shopping', 2, 1, 1),
(27, 26, '商品列表', 'C', '/product/list', 'product/list/index', 'product:list', 'list', 1, 1, 1),
(28, 26, '品目管理', 'C', '/product/category', 'product/category/index', 'product:category:list', 'tree', 2, 1, 1),
(29, 26, '品牌管理', 'C', '/product/brand', 'product/brand/index', 'product:brand:list', 'component', 3, 1, 1),
-- 商品按钮权限
(30, 27, '商品新增', 'F', NULL, NULL, 'product:add', NULL, 1, 1, 1),
(31, 27, '商品修改', 'F', NULL, NULL, 'product:edit', NULL, 2, 1, 1),
(32, 27, '商品删除', 'F', NULL, NULL, 'product:delete', NULL, 3, 1, 1),
-- 品目按钮权限
(33, 28, '品目新增', 'F', NULL, NULL, 'product:category:add', NULL, 1, 1, 1),
(34, 28, '品目修改', 'F', NULL, NULL, 'product:category:edit', NULL, 2, 1, 1),
(35, 28, '品目删除', 'F', NULL, NULL, 'product:category:delete', NULL, 3, 1, 1),
-- 品牌按钮权限
(36, 29, '品牌新增', 'F', NULL, NULL, 'product:brand:add', NULL, 1, 1, 1),
(37, 29, '品牌修改', 'F', NULL, NULL, 'product:brand:edit', NULL, 2, 1, 1),
(38, 29, '品牌删除', 'F', NULL, NULL, 'product:brand:delete', NULL, 3, 1, 1),

-- ========== 订单管理 ==========
(39, 0, '订单管理', 'M', '/order', NULL, NULL, 'documentation', 3, 1, 1),
(40, 39, '订单列表', 'C', '/order/list', 'order/list/index', 'order:list', 'list', 1, 1, 1),
-- 订单按钮权限
(41, 40, '订单发货', 'F', NULL, NULL, 'order:ship', NULL, 1, 1, 1),
(42, 40, '订单取消', 'F', NULL, NULL, 'order:cancel', NULL, 2, 1, 1),

-- ========== 会员管理 ==========
(43, 0, '会员管理', 'M', '/member', NULL, NULL, 'user', 4, 1, 1),
(44, 43, '会员列表', 'C', '/member/list', 'member/list/index', 'member:list', 'list', 1, 1, 1),
-- 会员按钮权限
(45, 44, '会员修改', 'F', NULL, NULL, 'member:edit', NULL, 1, 1, 1),
(46, 44, '会员删除', 'F', NULL, NULL, 'member:delete', NULL, 2, 1, 1),

-- ========== 营销管理 ==========
(47, 0, '营销管理', 'M', '/marketing', NULL, NULL, 'guide', 5, 1, 1),
(48, 47, '优惠券管理', 'C', '/marketing/coupon', 'marketing/coupon/index', 'marketing:coupon:list', 'ticket', 1, 1, 1),
(49, 47, '促销活动', 'C', '/marketing/promotion', 'marketing/promotion/index', 'marketing:promotion:list', 'star', 2, 1, 1),
(50, 47, '秒杀活动', 'C', '/marketing/seckill', 'marketing/seckill/index', 'marketing:seckill:list', 'time', 3, 1, 1),
(51, 47, '广告管理', 'C', '/marketing/advertisement', 'marketing/advertisement/index', 'marketing:ad:list', 'picture', 4, 1, 1),

-- ========== 财务管理 ==========
(52, 0, '财务管理', 'M', '/finance', NULL, NULL, 'money', 6, 1, 1),
(53, 52, '财务流水', 'C', '/finance/record', 'finance/record/index', 'finance:record:list', 'list', 1, 1, 1),

-- ========== 客服管理 ==========
(60, 0, '客服管理', 'M', '/chat', NULL, NULL, 'wechat', 8, 1, 1),
(61, 60, '会话管理', 'C', '/chat/list', 'ChatManagement', 'chat:list', 'message', 1, 1, 1),

-- ========== 内容管理 ==========
(54, 0, '内容管理', 'M', '/content', NULL, NULL, 'education', 7, 1, 1),
(55, 54, '帮助中心', 'M', '/content/help', NULL, 'content:help:list', 'question', 1, 1, 1),
(110, 55, '帮助分类', 'C', '/content/help/category', 'content/help/category', 'content:help:list', 'folder', 1, 1, 1),
(111, 55, '帮助文章', 'C', '/content/help/article', 'content/help/article', 'content:help:list', 'file-text', 2, 1, 1),
(56, 54, '消息通知', 'C', '/content/message', 'content/message/index', 'content:message:list', 'message', 3, 1, 1),


-- ========== 数据概览 ==========
(57, 0, '数据概览', 'C', '/', 'stats/overview/index', 'stats:overview', 'dashboard', 1, 1, 1),

-- ========== 系统监控 ==========
(100, 0, '系统监控', 'M', '/monitor', NULL, NULL, 'monitor', 9, 1, 1),
(101, 100, '在线用户', 'C', '/monitor/online', 'monitor/online/index', 'monitor:online:list', 'peoples', 1, 1, 1),
(102, 101, '踢出用户', 'F', NULL, NULL, 'monitor:online:kick', NULL, 1, 1, 1),
(103, 100, '访问日志', 'C', '/monitor/log', 'monitor/log/index', 'monitor:log:list', 'file-text', 2, 1, 1),
(104, 103, '删除日志', 'F', NULL, NULL, 'monitor:log:delete', NULL, 1, 1, 1),
(105, 103, '清空日志', 'F', NULL, NULL, 'monitor:log:clear', NULL, 2, 1, 1),
(106, 100, '缓存管理', 'C', '/monitor/cache', 'monitor/cache/index', 'monitor:cache:list', 'database', 3, 1, 1),
(107, 106, '刷新缓存', 'F', NULL, NULL, 'monitor:cache:refresh', NULL, 1, 1, 1),
(108, 100, '短信记录', 'C', '/monitor/sms', 'monitor/sms/index', 'monitor:sms:list', 'message', 4, 1, 1);

-- 为超级管理员角色分配所有菜单权限
DELETE FROM `sys_role_menu` WHERE `role_id` = 1;
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu`;

-- ========== 网站基础配置数据 ==========
INSERT INTO `sys_config` (`config_name`, `config_key`, `config_value`, `config_type`, `remark`) VALUES
('网站名称', 'site.name', '商城', 1, '网站显示名称'),
('网站Logo', 'site.logo', '', 1, '网站Logo图片URL'),
('网站描述', 'site.description', '欢迎光临', 1, '网站副标题或描述'),
('版权信息', 'site.copyright', 'Copyright © 2024 All Rights Reserved.', 1, '网站底部版权信息'),
('ICP备案号', 'site.icp', '', 1, '网站ICP备案号'),
('客服电话', 'site.service.phone', '', 1, '客服联系电话'),
('客服邮箱', 'site.service.email', '', 1, '客服联系邮箱'),
('验证码有效期', 'sms.code.expire.seconds', '300', 1, '短信验证码有效期（秒），默认300秒即5分钟'),
('验证码发送间隔', 'sms.code.interval.seconds', '60', 1, '短信验证码发送间隔（秒），默认60秒');

-- ========== 注意：搜索记录存储在MongoDB中 ==========
-- 表名：search_history（搜索记录）
-- 表名：hot_keywords（热搜词统计）
-- 表名：sms_record（短信验证码记录）
-- 使用Redis缓存热搜词，提高查询性能
-- 使用Redis缓存验证码，自动过期更新状态

-- ========== 补充索引已移至各表CREATE TABLE定义中 ==========

-- ============================================================
-- 中国行政区划数据 (省/直辖市、主要城市、区县)
-- ============================================================

-- 省级行政区 (level = 1)
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('110000', '北京市', NULL, 1),
('120000', '天津市', NULL, 1),
('130000', '河北省', NULL, 1),
('140000', '山西省', NULL, 1),
('150000', '内蒙古自治区', NULL, 1),
('210000', '辽宁省', NULL, 1),
('220000', '吉林省', NULL, 1),
('230000', '黑龙江省', NULL, 1),
('310000', '上海市', NULL, 1),
('320000', '江苏省', NULL, 1),
('330000', '浙江省', NULL, 1),
('340000', '安徽省', NULL, 1),
('350000', '福建省', NULL, 1),
('360000', '江西省', NULL, 1),
('370000', '山东省', NULL, 1),
('410000', '河南省', NULL, 1),
('420000', '湖北省', NULL, 1),
('430000', '湖南省', NULL, 1),
('440000', '广东省', NULL, 1),
('450000', '广西壮族自治区', NULL, 1),
('460000', '海南省', NULL, 1),
('500000', '重庆市', NULL, 1),
('510000', '四川省', NULL, 1),
('520000', '贵州省', NULL, 1),
('530000', '云南省', NULL, 1),
('540000', '西藏自治区', NULL, 1),
('610000', '陕西省', NULL, 1),
('620000', '甘肃省', NULL, 1),
('630000', '青海省', NULL, 1),
('640000', '宁夏回族自治区', NULL, 1),
('650000', '新疆维吾尔自治区', NULL, 1),
('710000', '台湾省', NULL, 1),
('810000', '香港特别行政区', NULL, 1),
('820000', '澳门特别行政区', NULL, 1);

-- 市级行政区 (level = 2) - 北京市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('110100', '北京市', '110000', 2);

-- 区县级行政区 (level = 3) - 北京市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('110101', '东城区', '110100', 3),
('110102', '西城区', '110100', 3),
('110105', '朝阳区', '110100', 3),
('110106', '丰台区', '110100', 3),
('110107', '石景山区', '110100', 3),
('110108', '海淀区', '110100', 3),
('110109', '门头沟区', '110100', 3),
('110111', '房山区', '110100', 3),
('110112', '通州区', '110100', 3),
('110113', '顺义区', '110100', 3),
('110114', '昌平区', '110100', 3),
('110115', '大兴区', '110100', 3),
('110116', '怀柔区', '110100', 3),
('110117', '平谷区', '110100', 3),
('110118', '密云区', '110100', 3),
('110119', '延庆区', '110100', 3);

-- 市级行政区 (level = 2) - 上海市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('310100', '上海市', '310000', 2);

-- 区县级行政区 (level = 3) - 上海市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('310101', '黄浦区', '310100', 3),
('310104', '徐汇区', '310100', 3),
('310105', '长宁区', '310100', 3),
('310106', '静安区', '310100', 3),
('310107', '普陀区', '310100', 3),
('310109', '虹口区', '310100', 3),
('310110', '杨浦区', '310100', 3),
('310112', '闵行区', '310100', 3),
('310113', '宝山区', '310100', 3),
('310114', '嘉定区', '310100', 3),
('310115', '浦东新区', '310100', 3),
('310116', '金山区', '310100', 3),
('310117', '松江区', '310100', 3),
('310118', '青浦区', '310100', 3),
('310120', '奉贤区', '310100', 3),
('310151', '崇明区', '310100', 3);

-- 市级行政区 (level = 2) - 广东省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('440100', '广州市', '440000', 2),
('440300', '深圳市', '440000', 2),
('440400', '珠海市', '440000', 2),
('440600', '佛山市', '440000', 2),
('441900', '东莞市', '440000', 2);

-- 区县级行政区 (level = 3) - 广州市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('440103', '荔湾区', '440100', 3),
('440104', '越秀区', '440100', 3),
('440105', '海珠区', '440100', 3),
('440106', '天河区', '440100', 3),
('440111', '白云区', '440100', 3),
('440112', '黄埔区', '440100', 3),
('440113', '番禺区', '440100', 3),
('440114', '花都区', '440100', 3),
('440115', '南沙区', '440100', 3),
('440117', '从化区', '440100', 3),
('440118', '增城区', '440100', 3);

-- 区县级行政区 (level = 3) - 深圳市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('440303', '罗湖区', '440300', 3),
('440304', '福田区', '440300', 3),
('440305', '南山区', '440300', 3),
('440306', '宝安区', '440300', 3),
('440307', '龙岗区', '440300', 3),
('440308', '盐田区', '440300', 3),
('440309', '龙华区', '440300', 3),
('440310', '坪山区', '440300', 3),
('440311', '光明区', '440300', 3);

-- 市级行政区 (level = 2) - 江苏省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('320100', '南京市', '320000', 2),
('320200', '无锡市', '320000', 2),
('320500', '苏州市', '320000', 2);

-- 区县级行政区 (level = 3) - 南京市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('320102', '玄武区', '320100', 3),
('320104', '秦淮区', '320100', 3),
('320105', '建邺区', '320100', 3),
('320106', '鼓楼区', '320100', 3),
('320111', '浦口区', '320100', 3),
('320113', '栖霞区', '320100', 3),
('320114', '雨花台区', '320100', 3),
('320115', '江宁区', '320100', 3),
('320116', '六合区', '320100', 3),
('320117', '溧水区', '320100', 3),
('320118', '高淳区', '320100', 3);

-- 区县级行政区 (level = 3) - 苏州市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('320505', '虎丘区', '320500', 3),
('320506', '吴中区', '320500', 3),
('320507', '相城区', '320500', 3),
('320508', '姑苏区', '320500', 3),
('320509', '吴江区', '320500', 3),
('320581', '常熟市', '320500', 3),
('320582', '张家港市', '320500', 3),
('320583', '昆山市', '320500', 3),
('320585', '太仓市', '320500', 3);

-- 市级行政区 (level = 2) - 浙江省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('330100', '杭州市', '330000', 2),
('330200', '宁波市', '330000', 2),
('330300', '温州市', '330000', 2);

-- 区县级行政区 (level = 3) - 杭州市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('330102', '上城区', '330100', 3),
('330105', '拱墅区', '330100', 3),
('330106', '西湖区', '330100', 3),
('330108', '滨江区', '330100', 3),
('330109', '萧山区', '330100', 3),
('330110', '余杭区', '330100', 3),
('330111', '富阳区', '330100', 3),
('330112', '临安区', '330100', 3),
('330113', '临平区', '330100', 3),
('330114', '钱塘区', '330100', 3);

-- 市级行政区 (level = 2) - 四川省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('510100', '成都市', '510000', 2),
('510700', '绵阳市', '510000', 2);

-- 区县级行政区 (level = 3) - 成都市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('510104', '锦江区', '510100', 3),
('510105', '青羊区', '510100', 3),
('510106', '金牛区', '510100', 3),
('510107', '武侯区', '510100', 3),
('510108', '成华区', '510100', 3),
('510112', '龙泉驿区', '510100', 3),
('510113', '青白江区', '510100', 3),
('510114', '新都区', '510100', 3),
('510115', '温江区', '510100', 3),
('510116', '双流区', '510100', 3),
('510117', '郫都区', '510100', 3),
('510118', '新津区', '510100', 3);

-- 市级行政区 (level = 2) - 湖北省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('420100', '武汉市', '420000', 2);

-- 区县级行政区 (level = 3) - 武汉市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('420102', '江岸区', '420100', 3),
('420103', '江汉区', '420100', 3),
('420104', '硚口区', '420100', 3),
('420105', '汉阳区', '420100', 3),
('420106', '武昌区', '420100', 3),
('420107', '青山区', '420100', 3),
('420111', '洪山区', '420100', 3),
('420112', '东西湖区', '420100', 3),
('420113', '汉南区', '420100', 3),
('420114', '蔡甸区', '420100', 3),
('420115', '江夏区', '420100', 3),
('420116', '黄陂区', '420100', 3),
('420117', '新洲区', '420100', 3);

-- 市级行政区 (level = 2) - 重庆市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('500100', '重庆市', '500000', 2);

-- 区县级行政区 (level = 3) - 重庆市主城区
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('500101', '万州区', '500100', 3),
('500102', '涪陵区', '500100', 3),
('500103', '渝中区', '500100', 3),
('500104', '大渡口区', '500100', 3),
('500105', '江北区', '500100', 3),
('500106', '沙坪坝区', '500100', 3),
('500107', '九龙坡区', '500100', 3),
('500108', '南岸区', '500100', 3),
('500109', '北碚区', '500100', 3),
('500110', '綦江区', '500100', 3),
('500111', '大足区', '500100', 3),
('500112', '渝北区', '500100', 3),
('500113', '巴南区', '500100', 3);

-- 市级行政区 (level = 2) - 天津市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('120100', '天津市', '120000', 2);

-- 区县级行政区 (level = 3) - 天津市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('120101', '和平区', '120100', 3),
('120102', '河东区', '120100', 3),
('120103', '河西区', '120100', 3),
('120104', '南开区', '120100', 3),
('120105', '河北区', '120100', 3),
('120106', '红桥区', '120100', 3),
('120110', '东丽区', '120100', 3),
('120111', '西青区', '120100', 3),
('120112', '津南区', '120100', 3),
('120113', '北辰区', '120100', 3),
('120114', '武清区', '120100', 3),
('120115', '宝坻区', '120100', 3),
('120116', '滨海新区', '120100', 3);

-- 市级行政区 (level = 2) - 山东省主要城市
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('370100', '济南市', '370000', 2),
('370200', '青岛市', '370000', 2);

-- 区县级行政区 (level = 3) - 济南市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('370102', '历下区', '370100', 3),
('370103', '市中区', '370100', 3),
('370104', '槐荫区', '370100', 3),
('370105', '天桥区', '370100', 3),
('370112', '历城区', '370100', 3),
('370113', '长清区', '370100', 3),
('370114', '章丘区', '370100', 3),
('370115', '济阳区', '370100', 3),
('370116', '莱芜区', '370100', 3),
('370117', '钢城区', '370100', 3);

-- 区县级行政区 (level = 3) - 青岛市区县
INSERT INTO `t_region` (`code`, `name`, `parent_code`, `level`) VALUES
('370202', '市南区', '370200', 3),
('370203', '市北区', '370200', 3),
('370211', '黄岛区', '370200', 3),
('370212', '崂山区', '370200', 3),
('370213', '李沧区', '370200', 3),
('370214', '城阳区', '370200', 3),
('370215', '即墨区', '370200', 3);
