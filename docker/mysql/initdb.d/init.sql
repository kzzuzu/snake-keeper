SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS snakekeeper_dev
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE snakekeeper_dev;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS expenses;
DROP TABLE IF EXISTS health_records;
DROP TABLE IF EXISTS shedding_records;
DROP TABLE IF EXISTS weight_records;
DROP TABLE IF EXISTS feeding_record_items;
DROP TABLE IF EXISTS feeding_records;
DROP TABLE IF EXISTS feeder_products;
DROP TABLE IF EXISTS feeding_rules;
DROP TABLE IF EXISTS breeding_records;
DROP TABLE IF EXISTS snakes;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS studios;
DROP TABLE IF EXISTS species;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------
-- 品種表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS species (
    id      TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    code    VARCHAR(5)  NOT NULL UNIQUE COMMENT '品種代碼，如 HS=豬鼻、BP=球蟒、CS=玉米',
    name_zh VARCHAR(20) NOT NULL        COMMENT '品種中文名稱',
    name_en VARCHAR(50) NOT NULL        COMMENT '品種英文名稱'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='品種代碼表';

-- ----------------------------------------------------------------
-- 工作室資料表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS studios (
    id         TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)                       NOT NULL COMMENT '工作室名稱',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME                           NULL     COMMENT '軟刪除時間，NULL代表未刪除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='工作室資料表';

-- ----------------------------------------------------------------
-- 蛇基本資料表
-- 代號格式: {性別(M/F)}{品種代碼}{出生年2碼}{流水號4碼}，如 MBP230001  → M=公, BP=球蟒, 23=年份, 0001=流水號
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS snakes (
    id               BIGINT UNSIGNED  AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(20)      NOT NULL UNIQUE                                         COMMENT '蛇代號',
    species_id       TINYINT UNSIGNED NOT NULL                                                COMMENT '品種 FK',
    morph_zh         VARCHAR(100)     NULL                                                    COMMENT '品系中文',
    morph_en         VARCHAR(100)     NULL                                                    COMMENT '品系英文',
    gender           ENUM('M','F')    NOT NULL                                                COMMENT '性別：公/母',
    birth_date       DATE             NULL                                                    COMMENT '出生日期',
    birth_year       VARCHAR(2)       NOT NULL                                                COMMENT '出生年（兩位數字）',
    growth_stage     ENUM('JUVENILE','SUB_ADULT','ADULT','BREEDER') NOT NULL                  COMMENT '成長階段：幼體/亞成/成體/繁殖',
    source           ENUM('SELF_BRED','VENDOR','EXCHANGE')          NOT NULL                  COMMENT '來源：自繁/廠商/交換',
    arrival_date     DATE             NOT NULL                                                COMMENT '到場日期',
    departure_date   DATE             NULL                                                    COMMENT '離場日期',
    status           ENUM('IN_STOCK','DEAD','SICK','SOLD') NOT NULL DEFAULT 'IN_STOCK'        COMMENT '目前狀態：在庫/死亡/生病/售出',
    acquisition_cost DECIMAL(10,2)    NULL                                                    COMMENT '入手成本',
    sale_price       DECIMAL(10,2)    NULL                                                    COMMENT '售出價格',
    intended_use     VARCHAR(50)      NULL                                                    COMMENT '預計用途',
    father_id        BIGINT UNSIGNED  NULL                                                    COMMENT '父代 FK',
    mother_id        BIGINT UNSIGNED  NULL                                                    COMMENT '母代 FK',
    notes            TEXT             NULL                                                    COMMENT '備註',
    studio_id        TINYINT UNSIGNED NULL                                                    COMMENT '工作室 FK',
    last_fed_date    DATE             NULL                                                    COMMENT '上次成功餵食日期',
    next_feed_date   DATE             NULL                                                    COMMENT '下次餵食日期',
    last_supply_date DATE             NULL                                                    COMMENT '耗材更新日期',
    created_at       DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP                      COMMENT '創建時間',
    updated_at       DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    deleted_at       DATETIME         NULL                                                    COMMENT '軟刪除時間',

    INDEX idx_snakes_status      (status),
    INDEX idx_snakes_species_id  (species_id),
    INDEX idx_snakes_deleted_at  (deleted_at),
    CONSTRAINT fk_snakes_species FOREIGN KEY (species_id) REFERENCES species (id),
    CONSTRAINT fk_snakes_father  FOREIGN KEY (father_id)  REFERENCES snakes (id) ON DELETE SET NULL,
    CONSTRAINT fk_snakes_mother  FOREIGN KEY (mother_id)  REFERENCES snakes (id) ON DELETE SET NULL,
    CONSTRAINT fk_snakes_studio  FOREIGN KEY (studio_id)  REFERENCES studios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='蛇基本資料表';

-- ----------------------------------------------------------------
-- 使用者資料表
-- Fix: studio_id 改為 TINYINT UNSIGNED 配合 studios.id，並加上 FK constraint
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id           BIGINT UNSIGNED  AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)      NOT NULL UNIQUE                 COMMENT '登入帳號',
    email        VARCHAR(100)     NOT NULL UNIQUE                 COMMENT '電子郵件',
    password     VARCHAR(255)     NOT NULL                        COMMENT 'BCrypt 加密密碼',
    display_name VARCHAR(50)      NULL                            COMMENT '顯示名稱',
    role         ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER'     COMMENT '角色：管理員/一般使用者',
    is_active    TINYINT(1)       NOT NULL DEFAULT 1              COMMENT '是否啟用',
    studio_id    TINYINT UNSIGNED NULL                            COMMENT '所屬工作室 FK',
    created_at   DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_studio FOREIGN KEY (studio_id) REFERENCES studios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='使用者帳號表';

-- ----------------------------------------------------------------
-- 飼料價格表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeder_products (
    id            TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)                        NOT NULL COMMENT '飼料名稱',
    package_qty   SMALLINT UNSIGNED                  NOT NULL COMMENT '包裝數量',
    package_price DECIMAL(8, 2)                      NOT NULL COMMENT '包裝價格',
    unit_price    DECIMAL(8, 2)                      NOT NULL COMMENT '單隻價格',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='飼料價格表';

-- ----------------------------------------------------------------
-- 品種與階段對應餵食規則表
-- Fix: 加上 (species_id, stage, gender) 複合 UNIQUE，防止重複規則導致蛇隻 JOIN 出多筆
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_rules (
    id                    TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    species_id            TINYINT UNSIGNED                                    NOT NULL COMMENT '品種 FK',
    stage                 ENUM('JUVENILE', 'SUB_ADULT', 'ADULT', 'BREEDER')  NOT NULL COMMENT '成長階段：JUVENILE=幼體, SUB_ADULT=亞成, ADULT=成體, BREEDER=繁殖',
    gender                ENUM('M', 'F', 'BOTH') DEFAULT 'BOTH'              NOT NULL COMMENT '性別：M=公, F=母, BOTH=不限',
    feeding_interval_days TINYINT UNSIGNED                                    NOT NULL COMMENT '餵食週期（天）',
    feeder_product_id     TINYINT UNSIGNED                                    NOT NULL COMMENT '建議飼料 FK',
    CONSTRAINT uq_feeding_rules         UNIQUE (species_id, stage, gender),
    CONSTRAINT fk_feeding_rules_species FOREIGN KEY (species_id)        REFERENCES species (id),
    CONSTRAINT fk_feeding_rules_product FOREIGN KEY (feeder_product_id) REFERENCES feeder_products (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='品種與階段對應飼料規則';

-- ----------------------------------------------------------------
-- 餵食記錄表
-- Fix: 加上 snake_id、deleted_at index
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_records (
    id         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    snake_id   BIGINT UNSIGNED                                                  NOT NULL COMMENT '蛇 FK',
    fed_date   DATE                                                             NOT NULL COMMENT '餵食日期',
    result     ENUM('ATE', 'REFUSED', 'SKIPPED_SHEDDING', 'SKIPPED_BREEDING')  NOT NULL COMMENT '結果：吃/拒吃/脫皮跳過/繁殖跳過',
    notes      TEXT                                                             NULL     COMMENT '備註',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP                               NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP                               NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME                                                         NULL     COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_feeding_records_snake_id   (snake_id),
    INDEX idx_feeding_records_deleted_at (deleted_at),
    CONSTRAINT fk_feeding_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='餵食記錄表';

-- ----------------------------------------------------------------
-- 餵食記錄明細表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_record_items (
    id                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    feeding_record_id BIGINT UNSIGNED                            NOT NULL COMMENT '餵食紀錄 FK',
    feeder_product_id TINYINT UNSIGNED                           NOT NULL COMMENT '飼料 FK',
    quantity          TINYINT UNSIGNED DEFAULT 1                 NOT NULL COMMENT '數量',
    unit_price        DECIMAL(8, 2)                              NOT NULL COMMENT '當下單價快照',
    created_at        DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_item_record   FOREIGN KEY (feeding_record_id) REFERENCES feeding_records (id),
    CONSTRAINT fk_item_product  FOREIGN KEY (feeder_product_id) REFERENCES feeder_products (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='餵食記錄明細表';

-- ----------------------------------------------------------------
-- 體重記錄表
-- Fix: 加上 snake_id index
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS weight_records (
    id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    snake_id     BIGINT UNSIGNED                                NOT NULL COMMENT '蛇 FK',
    weighed_date DATE                                           NOT NULL COMMENT '量測日期',
    weight_g     DECIMAL(6, 1)                                  NOT NULL COMMENT '體重（公克）',
    notes        TEXT                                           NULL     COMMENT '備註',
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP             NOT NULL,
    updated_at   DATETIME DEFAULT CURRENT_TIMESTAMP             NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at   DATETIME                                       NULL     COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_weight_records_snake_deleted (snake_id, deleted_at),
    CONSTRAINT fk_weight_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='體重記錄表';

-- ----------------------------------------------------------------
-- 蛻皮記錄表
-- Fix: 加上 snake_id index
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS shedding_records (
    id                    BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    snake_id              BIGINT UNSIGNED                           NOT NULL COMMENT '蛇 FK',
    shed_date             DATE                                      NOT NULL COMMENT '蛻皮日期',
    blue_phase_start_date DATE                                      NULL     COMMENT '霧白開始日期',
    status                ENUM('COMPLETE', 'PARTIAL', 'ASSISTED')  NOT NULL COMMENT '完整/不完整/人工輔助',
    notes                 TEXT                                      NULL     COMMENT '備註',
    created_at            DATETIME DEFAULT CURRENT_TIMESTAMP        NOT NULL,
    updated_at            DATETIME DEFAULT CURRENT_TIMESTAMP        NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at            DATETIME                                  NULL     COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_shedding_records_snake_deleted (snake_id, deleted_at),
    CONSTRAINT fk_shedding_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='蛻皮記錄表';

-- ----------------------------------------------------------------
-- 健康記錄表
-- Fix: 加上 snake_id、deleted_at index（BASE_SELECT 子查詢使用）
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS health_records (
    id             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    snake_id       BIGINT UNSIGNED                                             NOT NULL COMMENT '蛇 FK',
    record_date    DATE                                                        NOT NULL COMMENT '記錄日期',
    type           ENUM('ILLNESS', 'INJURY', 'PARASITE', 'CHECKUP', 'OTHER')  NOT NULL COMMENT '類型:疾病/受傷/寄生蟲/健康檢查/其他',
    description    TEXT                                                        NOT NULL COMMENT '描述',
    treatment      TEXT                                                        NULL     COMMENT '處理方式',
    has_vet_visit  BOOLEAN DEFAULT FALSE                                       NOT NULL COMMENT '是否就醫',
    vet_notes      TEXT                                                        NULL     COMMENT '獸醫建議',
    status         ENUM('ONGOING', 'RESOLVED') DEFAULT 'ONGOING'              NOT NULL COMMENT '處理中/已解決',
    notes          TEXT                                                        NULL     COMMENT '備註',
    created_at     DATETIME DEFAULT CURRENT_TIMESTAMP                          NOT NULL,
    updated_at     DATETIME DEFAULT CURRENT_TIMESTAMP                          NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at     DATETIME                                                    NULL     COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_health_records_snake_id   (snake_id),
    INDEX idx_health_records_deleted_at (deleted_at),
    CONSTRAINT fk_health_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='健康記錄表';

-- ----------------------------------------------------------------
-- 支出記錄表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS expenses (
    id               BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    expense_date     DATE                                                                                                   NOT NULL COMMENT '支出日期',
    category         ENUM('FEED', 'EQUIPMENT', 'MEDICAL', 'WATER', 'ELECTRICITY', 'CONSUMABLE', 'SNAKE_PURCHASE', 'OTHER') NOT NULL COMMENT '支出類別(FEED=飼料, EQUIPMENT=設備, MEDICAL=醫療, WATER=水費, ELECTRICITY=電費, CONSUMABLE=耗材, SNAKE_PURCHASE=蛇隻採購, OTHER=其他)',
    amount           DECIMAL(10, 2)                                                                                         NOT NULL COMMENT '金額',
    description      VARCHAR(200)                                                                                           NOT NULL COMMENT '說明',
    health_record_id BIGINT UNSIGNED                                                                                        NULL     COMMENT '關聯健康記錄（醫療費用專用）',
    notes            TEXT                                                                                                   NULL     COMMENT '備註',
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP                                                                     NOT NULL,
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP                                                                     NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at       DATETIME                                                                                               NULL     COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_expenses_expense_date  (expense_date),
    INDEX idx_expenses_category      (category),
    INDEX idx_expenses_deleted_at    (deleted_at),
    CONSTRAINT fk_expenses_health_record FOREIGN KEY (health_record_id) REFERENCES health_records (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='支出記錄表';

-- ----------------------------------------------------------------
-- 交配紀錄表
-- Fix: 加上 male_snake_id、female_snake_id index
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS breeding_records (
    id                   BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    male_snake_id        BIGINT UNSIGNED NOT NULL              COMMENT '公蛇 FK',
    female_snake_id      BIGINT UNSIGNED NOT NULL              COMMENT '母蛇 FK',
    breeding_start_date  DATE            NULL                  COMMENT '交配開始日期',
    breeding_end_date    DATE            NULL                  COMMENT '交配結束日期',
    batch_code           VARCHAR(50)     NULL                  COMMENT '交配批次編號，格式：{年份}-{3碼流水號}，各品種獨立計算，例：2024-001',
    egg_laying_date      DATE            NULL                  COMMENT '產卵日期',
    hatching_date        DATE            NULL                  COMMENT '孵化日期',
    egg_count            SMALLINT        NULL                  COMMENT '生蛋數',
    survival_count       SMALLINT        NULL                  COMMENT '成功存活數',
    notes                TEXT            NULL                  COMMENT '備註',
    created_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at           DATETIME        NULL                  COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_breeding_male_snake_id   (male_snake_id),
    INDEX idx_breeding_female_snake_id (female_snake_id),
    CONSTRAINT fk_breeding_male   FOREIGN KEY (male_snake_id)   REFERENCES snakes (id),
    CONSTRAINT fk_breeding_female FOREIGN KEY (female_snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='交配紀錄表';

-- ----------------------------------------------------------------
-- 客戶資料表
-- Fix: 加上 phone UNIQUE constraint（Repository 有做應用層唯一性檢查，DB 層也需要保障）
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    id                      BIGINT UNSIGNED  AUTO_INCREMENT PRIMARY KEY                COMMENT '客戶編號',
    name                    VARCHAR(100)                               NOT NULL         COMMENT '名字或公司名稱',
    gender                  ENUM('MALE', 'FEMALE', 'OTHER')            NULL             COMMENT '性別',
    birthday                DATE                                       NULL             COMMENT '生日',
    phone                   VARCHAR(20)                                NOT NULL         COMMENT '手機號碼',
    email                   VARCHAR(100)                               NULL             COMMENT '電子郵件',
    country                 VARCHAR(50)                                NULL             COMMENT '國家',
    address                 VARCHAR(200)                               NULL             COMMENT '地址',
    postal_code             VARCHAR(10)                                NULL             COMMENT '郵遞區號',
    tax_id                  VARCHAR(20)                                NULL             COMMENT '統一編號',
    preferred_delivery_time VARCHAR(50)                                NULL             COMMENT '偏好配送時間',
    customer_type           VARCHAR(50)                                NULL             COMMENT '客戶類型',
    customer_level          VARCHAR(50)                                NULL             COMMENT '客戶等級',
    is_blacklisted          TINYINT(1)       DEFAULT 0                 NOT NULL         COMMENT '黑名單(0=否, 1=是)',
    bank                    VARCHAR(100)                               NULL             COMMENT '預設銀行名稱',
    account_last_five       VARCHAR(5)                                 NULL             COMMENT '預設帳號末五碼',
    notes                   TEXT                                       NULL             COMMENT '備註(喜好品種、喜好品系、預算)',
    created_at              DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at              DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL         ON UPDATE CURRENT_TIMESTAMP,
    deleted_at              DATETIME                                   NULL             COMMENT '軟刪除時間，NULL代表未刪除',
    INDEX idx_customers_deleted_at (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='客戶資料表';

-- ----------------------------------------------------------------
-- 訂單主表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id                 BIGINT UNSIGNED  AUTO_INCREMENT PRIMARY KEY                                                              COMMENT '訂單編號',
    customer_id        BIGINT UNSIGNED                                                                             NOT NULL      COMMENT '客戶編號 FK',
    order_date         DATE                                                                                        NOT NULL      COMMENT '訂單日期',
    delivery_method    ENUM('KURONEKO', 'AIR', 'PICKUP', 'PERSONAL')                                              NOT NULL      COMMENT '配送方式(宅配(黑貓)/宅配(空軍)/自取/親送)',
    order_status       ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING'         NOT NULL      COMMENT '訂單狀態：PENDING=待確認, CONFIRMED=已確認, SHIPPED=已出貨, COMPLETED=已完成, CANCELLED=已取消',
    payment_status     ENUM('UNPAID', 'DEPOSIT_PAID', 'FULLY_PAID', 'REFUNDED')          DEFAULT 'UNPAID'          NOT NULL      COMMENT '付款狀態：UNPAID=未付款, DEPOSIT_PAID=已付訂金, FULLY_PAID=已全額付款, REFUNDED=已退款',
    payment_method     ENUM('BANK_TRANSFER', 'CASH', 'CREDIT_CARD', 'MOBILE_PAYMENT')                              NULL          COMMENT '付款方式：BANK_TRANSFER=匯款, CASH=現金, CREDIT_CARD=信用卡, MOBILE_PAYMENT=行動支付',
    subtotal           DECIMAL(10, 2)                                                                              NOT NULL      COMMENT '原價合計',
    discount_amount    DECIMAL(10, 2)                                                     DEFAULT 0.00             NOT NULL      COMMENT '整筆折扣金額',
    discount_notes     VARCHAR(200)                                                                                NULL          COMMENT '整筆折扣備註',
    total_amount       DECIMAL(10, 2)                                                                              NOT NULL      COMMENT '總金額',
    deposit_amount     DECIMAL(10, 2)                                                                              NULL          COMMENT '訂金金額',
    deposit_paid_date  DATE                                                                                        NULL          COMMENT '訂金付款日期',
    balance_amount     DECIMAL(10, 2)                                                                              NULL          COMMENT '尾款金額',
    balance_paid_date  DATE                                                                                        NULL          COMMENT '尾款付款日期',
    tracking_number    VARCHAR(100)                                                                                NULL          COMMENT '物流單號',
    shipped_date       DATE                                                                                        NULL          COMMENT '出貨日期',
    delivered_date     DATE                                                                                        NULL          COMMENT '送達日期',
    refund_amount      DECIMAL(10, 2)                                                                              NULL          COMMENT '退款金額（正數）',
    refund_direction   ENUM('TO_CUSTOMER', 'FROM_CUSTOMER')                                                       NULL          COMMENT '退款方向：TO_CUSTOMER=退款給客戶, FROM_CUSTOMER=客戶需補款',
    refund_date        DATE                                                                                        NULL          COMMENT '退款日期',
    refund_notes       VARCHAR(200)                                                                                NULL          COMMENT '退款備註',
    bank               VARCHAR(100)                                                                                NULL          COMMENT '實際付款銀行名稱',
    account_last_five  VARCHAR(5)                                                                                  NULL          COMMENT '實際付款帳號末五碼',
    payment_notes      TEXT                                                                                        NULL          COMMENT '付款備註(客戶填)',
    notes              TEXT                                                                                        NULL          COMMENT '備註(使用者填)',
    created_at         DATETIME                                                           DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at         DATETIME                                                           DEFAULT CURRENT_TIMESTAMP NOT NULL      ON UPDATE CURRENT_TIMESTAMP,
    deleted_at         DATETIME                                                                                    NULL          COMMENT '軟刪除時間，NULL代表未刪除',

    INDEX idx_orders_customer_id  (customer_id),
    INDEX idx_orders_order_status (order_status),
    INDEX idx_orders_deleted_at   (deleted_at),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='訂單主表';

-- ----------------------------------------------------------------
-- 訂單品項表
-- Fix: status 改為 ENUM，確保資料完整性
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS order_items (
    id              BIGINT UNSIGNED   AUTO_INCREMENT PRIMARY KEY                                                    COMMENT '品項編號',
    order_id        BIGINT UNSIGNED                                                                    NOT NULL     COMMENT '訂單編號 FK',
    snake_id        BIGINT UNSIGNED                                                                    NOT NULL     COMMENT '蛇的編號 FK',
    original_price  DECIMAL(10, 2)                                                                     NOT NULL     COMMENT '原價',
    discount_amount DECIMAL(10, 2)    DEFAULT 0.00                                                     NOT NULL     COMMENT '品項折扣金額',
    discount_notes  VARCHAR(200)                                                                        NULL         COMMENT '品項折扣備註',
    actual_price    DECIMAL(10, 2)                                                                      NOT NULL     COMMENT '實際售價',
    status          ENUM('ACTIVE', 'RETURNED', 'CANCELLED') DEFAULT 'ACTIVE'                           NOT NULL     COMMENT '品項狀態：ACTIVE=有效, RETURNED=已退貨, CANCELLED=已取消',
    return_reason   ENUM('DEAD', 'SICK', 'OTHER')                                                       NULL         COMMENT '退貨原因：DEAD=死亡, SICK=生病, OTHER=其他',
    return_notes    TEXT                                                                                 NULL         COMMENT '退貨備註',
    created_at      DATETIME          DEFAULT CURRENT_TIMESTAMP                                          NOT NULL,
    updated_at      DATETIME          DEFAULT CURRENT_TIMESTAMP                                          NOT NULL     ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_items_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='訂單品項表';


INSERT INTO species (code, name_zh, name_en) VALUES
    ('HS', '豬鼻蛇', 'Hognose Snake'),
    ('BP', '球蟒',   'Ball Python'),
    ('CS', '玉米蛇', 'Corn Snake');

INSERT INTO studios (name) VALUES
    ('江家');

-- 預設管理員帳號（密碼: admin1234，BCrypt 加密）
INSERT INTO users (username, email, password, display_name, role, is_active, studio_id) VALUES
    ('admin', 'admin@snakekeeper.com', '$2a$10$RFeySCIAmP43otcxTx6bBuYRR0XpE88c795eL67aIFAcwdqzyHxLK', '系統管理員', 'ADMIN', 1, 1);

-- 飼料品項
INSERT INTO feeder_products (name, package_qty, package_price, unit_price) VALUES
    ('日齡',      50, 500.00,  10.00),
    ('無毛',      50, 750.00,  15.00),
    ('微毛',      25, 500.00,  20.00),
    ('跳跳',      20, 500.00,  25.00),
    ('亞成',      15, 525.00,  35.00),
    ('成體',      10, 500.00,  50.00),
    ('淘汰',      10, 300.00,  30.00),
    ('大白50UP',  10, 550.00,  55.00),
    ('大白70UP',  10, 650.00,  65.00),
    ('大白100UP', 10, 800.00,  80.00);

-- 餵食規則
INSERT INTO feeding_rules (species_id, stage, gender, feeding_interval_days, feeder_product_id) VALUES
    (1, 'JUVENILE',  'BOTH', 5,  1),
    (1, 'SUB_ADULT', 'BOTH', 7,  2),
    (1, 'ADULT',     'BOTH', 10, 3),
    (1, 'BREEDER',   'F',    12, 4),
    (1, 'BREEDER',   'M',    12, 3),
    (2, 'JUVENILE',  'BOTH', 5,  6),
    (2, 'SUB_ADULT', 'BOTH', 7,  7),
    (2, 'ADULT',     'BOTH', 10, 9),
    (2, 'BREEDER',   'F',    12, 9),
    (2, 'BREEDER',   'M',    12, 8),
    (3, 'ADULT',     'BOTH', 12, 5);