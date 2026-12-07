-- ============================================================
-- 食刻外卖点餐系统 - 本地自测库结构（开发环境用）
-- 说明：本文件为本地联调自测脚本，不强制纳入版本库
-- ============================================================
DROP DATABASE IF EXISTS shike_db;
CREATE DATABASE shike_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE shike_db;

-- 1. 用户表
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY COMMENT '用户ID（雪花ID）',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '账号状态：0禁用 1正常',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删 1已删'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY,
    role_code VARCHAR(30) NOT NULL UNIQUE COMMENT 'USER/MERCHANT/ADMIN',
    role_name VARCHAR(30) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 用户角色关联表
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 4. 店铺表
CREATE TABLE shop (
    id BIGINT PRIMARY KEY,
    merchant_user_id BIGINT NOT NULL COMMENT '所属商家账号ID',
    shop_name VARCHAR(60) NOT NULL,
    shop_avatar VARCHAR(255) DEFAULT NULL,
    start_delivery_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '起送价',
    delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '配送费',
    shop_intro VARCHAR(500) DEFAULT NULL,
    business_status TINYINT DEFAULT 1 COMMENT '营业状态：0打烊 1营业中',
    shop_status TINYINT DEFAULT 1 COMMENT '平台审核：0禁用 1正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    KEY idx_merchant (merchant_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

-- 5. 菜品分类表
CREATE TABLE dish_category (
    id BIGINT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    category_name VARCHAR(30) NOT NULL,
    sort INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    KEY idx_shop (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 6. 菜品表
CREATE TABLE dish (
    id BIGINT PRIMARY KEY,
    shop_id BIGINT NOT NULL,
    category_id BIGINT DEFAULT NULL,
    dish_name VARCHAR(60) NOT NULL,
    dish_img VARCHAR(255) DEFAULT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    dish_desc VARCHAR(500) DEFAULT NULL,
    is_sale TINYINT DEFAULT 1 COMMENT '上下架：0下架 1上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    KEY idx_shop (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 7. 购物车表
CREATE TABLE shopping_cart (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    dish_id BIGINT NOT NULL,
    dish_num INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 8. 收货地址表
CREATE TABLE user_address (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(30) NOT NULL COMMENT '收货人',
    receiver_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    address_detail VARCHAR(200) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 9. 订单主表
CREATE TABLE `order` (
    id BIGINT PRIMARY KEY,
    order_no VARCHAR(40) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    address_id BIGINT DEFAULT NULL,
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '菜品总额',
    delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '配送费',
    pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    pay_status TINYINT DEFAULT 0 COMMENT '0待支付 1已支付',
    order_status TINYINT DEFAULT 1 COMMENT '1待接单 2已接单 3配送中 4已完成 5已取消',
    refuse_reason VARCHAR(255) DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL COMMENT '下单备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    pay_time DATETIME DEFAULT NULL,
    accept_time DATETIME DEFAULT NULL,
    finish_time DATETIME DEFAULT NULL,
    KEY idx_user (user_id),
    KEY idx_shop (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 10. 订单明细表
CREATE TABLE order_detail (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    dish_id BIGINT NOT NULL,
    dish_name VARCHAR(60) NOT NULL,
    dish_img VARCHAR(255) DEFAULT NULL,
    dish_price DECIMAL(10,2) NOT NULL,
    dish_num INT NOT NULL,
    sub_amount DECIMAL(10,2) NOT NULL,
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 11. 订单评价表
CREATE TABLE order_evaluate (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE COMMENT '一个订单只能评价一次',
    shop_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    star_level TINYINT NOT NULL COMMENT '星级 1~5',
    evaluate_content VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_shop (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- ============================================================
-- 测试数据
-- ============================================================
INSERT INTO sys_role (id, role_code, role_name) VALUES
 (1, 'USER', '普通用户'), (2, 'MERCHANT', '商家'), (3, 'ADMIN', '管理员');

-- 密码统一为 123456 的 BCrypt 值
INSERT INTO sys_user (id, username, password, nickname, avatar, phone, status, is_deleted) VALUES
 (1000000000000000001, 'testuser', '$2a$10$N.ZOn9G6szWDLQhvzJKB0eJ1F6zF5z4UqQ1jBqBLvXGkKvYIhVJ4K', '小食', NULL, '13800000001', 1, 0),
 (1000000000000000002, 'merchant', '$2a$10$N.ZOn9G6szWDLQhvzJKB0eJ1F6zF5z4UqQ1jBqBLvXGkKvYIhVJ4K', '老王', NULL, '13800000002', 1, 0),
 (1000000000000000003, 'admin', '$2a$10$N.ZOn9G6szWDLQhvzJKB0eJ1F6zF5z4UqQ1jBqBLvXGkKvYIhVJ4K', '管理员', NULL, '13800000003', 1, 0);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES
 (1, 1000000000000000001, 1),
 (2, 1000000000000000002, 2),
 (3, 1000000000000000003, 3);

INSERT INTO shop (id, merchant_user_id, shop_name, shop_avatar, start_delivery_price, delivery_fee, shop_intro, business_status, shop_status, is_deleted) VALUES
 (2000000000000000001, 1000000000000000002, '舌尖小馆', NULL, 15.00, 3.00, '家常小炒，干净实惠', 1, 1, 0);

INSERT INTO dish_category (id, shop_id, category_name, sort, is_deleted) VALUES
 (3000000000000000001, 2000000000000000001, '主食', 1, 0),
 (3000000000000000002, 2000000000000000001, '小菜', 2, 0),
 (3000000000000000003, 2000000000000000001, '饮料', 3, 0);

INSERT INTO dish (id, shop_id, category_id, dish_name, dish_img, price, stock, dish_desc, is_sale, is_deleted) VALUES
 (4000000000000000001, 2000000000000000001, 3000000000000000001, '黄焖鸡米饭', NULL, 26.00, 100, '招牌黄焖鸡', 1, 0),
 (4000000000000000002, 2000000000000000001, 3000000000000000001, '番茄牛腩饭', NULL, 32.00, 80, '慢炖牛腩', 1, 0),
 (4000000000000000003, 2000000000000000001, 3000000000000000002, '凉拌黄瓜', NULL, 8.00, 50, '爽口小菜', 1, 0),
 (4000000000000000004, 2000000000000000001, 3000000000000000003, '冰镇可乐', NULL, 5.00, 200, '330ml', 1, 0),
 (4000000000000000005, 2000000000000000001, 3000000000000000002, '下架测试菜', NULL, 10.00, 10, '用于测试下架校验', 0, 0);

INSERT INTO user_address (id, user_id, receiver_name, receiver_phone, address_detail, is_default, is_deleted) VALUES
 (5000000000000000001, 1000000000000000001, '张小食', '13800000001', '浙江省杭州市西湖区文一西路 100 号 3 幢 502', 1, 0);
