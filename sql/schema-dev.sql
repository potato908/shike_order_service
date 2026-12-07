-- ============================================================
-- 食刻外卖点餐系统 - 数据库建表脚本（shike_db）
-- 来源：组内统一建表脚本 sys.sql，本文件与其保持一致
-- 变更：仅新增 order.remark 一列（用户端下单备注功能需要）
-- ============================================================

-- 1. 创建数据库，名称 takeaway_db，utf8mb4 支持emoji
CREATE DATABASE IF NOT EXISTS shike_db DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;
USE shike_db;

-- 角色表
CREATE TABLE sys_role (
    id BIGINT NOT NULL COMMENT '角色ID',
    role_code VARCHAR(32) NOT NULL UNIQUE COMMENT '角色编码：USER/MERCHANT/ADMIN',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称：普通用户/商家/管理员',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),

    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='角色表';


-- 系统用户表（三端账号统一存放）
CREATE TABLE sys_user (
    id BIGINT NOT NULL COMMENT '用户ID（雪花ID）',
    username VARCHAR(50) NOT NULL COMMENT '登录账号',
    password VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '账号状态：0禁用 1正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删 1已删',

    PRIMARY KEY (id),
    UNIQUE KEY (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='系统用户表';

-- 用户角色关联表
CREATE TABLE sys_user_role (
    id BIGINT NOT NULL ,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',

    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role(user_id,role_id),
    CONSTRAINT fk_sys_user_role_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_sys_user_role_sys_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='用户角色关联表';

-- 店铺表
CREATE TABLE shop (
    id BIGINT NOT NULL COMMENT '店铺ID',
    merchant_user_id BIGINT NOT NULL COMMENT '所属商家账号ID（sys_user.id）',
    shop_name VARCHAR(100) NOT NULL COMMENT '店铺名称',
    shop_avatar VARCHAR(255) COMMENT '店铺头像',
    start_delivery_price DECIMAL(10,2) NOT NULL COMMENT '起送价',
    delivery_fee DECIMAL(10,2) NOT NULL COMMENT '配送费',
    shop_intro TEXT COMMENT '店铺简介',
    business_status TINYINT DEFAULT 0 COMMENT '营业状态：0打烊 1营业中',
    shop_status TINYINT DEFAULT 1 COMMENT '平台审核状态：0禁用 1正常',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    is_deleted TINYINT DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT fk_shop_sys_user FOREIGN KEY (merchant_user_id) REFERENCES sys_user(id),
    UNIQUE KEY uk_merchant(merchant_user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='店铺表';

-- 菜品分类表
CREATE TABLE dish_category (
    id BIGINT NOT NULL ,
    shop_id BIGINT NOT NULL COMMENT '所属店铺ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称：主食/饮料/小菜',
    sort INT DEFAULT 0 COMMENT '排序序号',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    is_deleted TINYINT DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT fk_dish_category_shop FOREIGN KEY (shop_id) REFERENCES shop(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='菜品分类表';


-- 菜品表
CREATE TABLE dish (
    id BIGINT NOT NULL ,
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    category_id BIGINT NOT NULL COMMENT '菜品分类ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    dish_img VARCHAR(255) COMMENT '菜品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    dish_desc TEXT COMMENT '菜品简介',
    is_sale TINYINT DEFAULT 1 COMMENT '上下架：0下架 1上架',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    is_deleted TINYINT DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT fk_dish_shop FOREIGN KEY (shop_id) REFERENCES shop(id),
    CONSTRAINT fk_dish_dish_category FOREIGN KEY (category_id) REFERENCES dish_category(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='菜品表';


-- 用户收货地址
CREATE TABLE user_address (
    id BIGINT NOT NULL ,
    user_id BIGINT NOT NULL COMMENT '普通用户ID（sys_user.id）',
    receiver_name VARCHAR(50) NOT NULL COMMENT '收货人',
    receiver_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    address_detail VARCHAR(255) NOT NULL COMMENT '详细收货地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认地址：0否 1是',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    is_deleted TINYINT DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT fk_user_address_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='用户收货地址';


-- 购物车表
CREATE TABLE shopping_cart (
    id BIGINT NOT NULL ,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    dish_num INT NOT NULL DEFAULT 1 COMMENT '选购数量',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),

    PRIMARY KEY (id),
    CONSTRAINT fk_shopping_cart_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_shopping_cart_shop FOREIGN KEY (shop_id) REFERENCES shop(id),
    CONSTRAINT fk_shopping_cart_dish FOREIGN KEY (dish_id) REFERENCES dish(id),
    UNIQUE KEY uk_user_dish(user_id,dish_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='购物车表';


-- 订单主表
CREATE TABLE `order` (
    id BIGINT NOT NULL COMMENT '订单主键',
    order_no VARCHAR(64) NOT NULL COMMENT '订单编号（唯一字符串）',
    user_id BIGINT NOT NULL COMMENT '下单用户ID',
    shop_id BIGINT NOT NULL COMMENT '下单店铺ID',
    address_id BIGINT NOT NULL COMMENT '收货地址ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '菜品总金额',
    delivery_fee DECIMAL(10,2) NOT NULL COMMENT '配送费',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额（菜品+配送费）',
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态：0待支付 1已支付',
    order_status TINYINT DEFAULT 1 COMMENT '订单状态：1待接单 2已接单 3配送中 4已完成 5已取消',
    refuse_reason VARCHAR(255) COMMENT '商家拒单原因',
    create_time DATETIME DEFAULT NOW() COMMENT '下单时间',
    pay_time DATETIME COMMENT '支付时间',
    accept_time DATETIME COMMENT '商家接单时间',
    finish_time DATETIME COMMENT '订单完成时间',

    PRIMARY KEY (id),
    UNIQUE KEY (order_no),
    CONSTRAINT fk_order_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_order_shop FOREIGN KEY (shop_id) REFERENCES shop(id),
    CONSTRAINT fk_order_user_address FOREIGN KEY (address_id) REFERENCES user_address(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='订单主表';


-- 订单明细表
CREATE TABLE order_detail (
    id BIGINT NOT NULL ,
    order_id BIGINT NOT NULL COMMENT '订单主表ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称（冗余，防止菜品修改）',
    dish_img VARCHAR(255) COMMENT '菜品图片',
    dish_price DECIMAL(10,2) NOT NULL COMMENT '下单时单价',
    dish_num INT NOT NULL COMMENT '购买数量',
    sub_amount DECIMAL(10,2) NOT NULL COMMENT '小计金额',

    PRIMARY KEY (id),
    CONSTRAINT fk_order_detail_order FOREIGN KEY (order_id) REFERENCES `order`(id),
    CONSTRAINT fk_order_detail_dish FOREIGN KEY (dish_id) REFERENCES dish(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='订单明细表';


-- 订单评价表
CREATE TABLE order_evaluate (
    id BIGINT NOT NULL,
    order_id BIGINT NOT NULL COMMENT '一个订单只能评价一次',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    user_id BIGINT NOT NULL COMMENT '评价用户',
    star_level TINYINT NOT NULL COMMENT '星级：1~5星',
    evaluate_content TEXT COMMENT '文字评价',
    create_time DATETIME DEFAULT NOW(),

    PRIMARY KEY (id),
    UNIQUE KEY (order_id),
    CONSTRAINT fk_order_evaluate_order FOREIGN KEY (order_id) REFERENCES `order`(id),
    CONSTRAINT fk_order_evaluate_shop FOREIGN KEY (shop_id) REFERENCES shop(id),
    CONSTRAINT fk_order_evaluate_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT='订单评价表';


-- 索引优化
CREATE INDEX idx_sys_user_username ON sys_user(username);
CREATE INDEX idx_shop_merchant ON shop(merchant_user_id);
CREATE INDEX idx_order_user ON `order`(user_id);
CREATE INDEX idx_order_shop ON `order`(shop_id);
CREATE INDEX idx_order_no ON `order`(order_no);
CREATE INDEX idx_order_detail_order_id ON order_detail(order_id);
CREATE INDEX idx_cart_user ON shopping_cart(user_id);

show databases ;

-- ============================================================
-- 以下为用户端（订单管理/个人中心）功能增量，组内脚本原本没有
-- ============================================================

-- 下单备注：order 表新增一列
ALTER TABLE `order` ADD COLUMN remark VARCHAR(255) DEFAULT NULL COMMENT '下单备注' AFTER refuse_reason;
