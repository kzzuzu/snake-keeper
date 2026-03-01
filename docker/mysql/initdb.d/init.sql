SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS snakekeeper_dev
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE snakekeeper_dev;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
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
-- 代號格式: {性別(M/F)}{品種代碼}{出生年2碼}{流水號4碼}，如 MBP2300001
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

                                      INDEX idx_snakes_code        (code),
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
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
                                     id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                                     username     VARCHAR(50)  NOT NULL UNIQUE                 COMMENT '登入帳號',
                                     email        VARCHAR(100) NOT NULL UNIQUE                 COMMENT '電子郵件',
                                     password     VARCHAR(255) NOT NULL                        COMMENT 'BCrypt 加密密碼',
                                     display_name VARCHAR(50)  NULL                            COMMENT '顯示名稱',
                                     role         ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER' COMMENT '角色：管理員/一般使用者',
                                     is_active    TINYINT(1)   NOT NULL DEFAULT 1              COMMENT '是否啟用',
                                     studio_id    INT          NULL                            COMMENT '所屬工作室 ID',
                                     created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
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
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_rules (
                                             id                    TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                                             species_id            TINYINT UNSIGNED                                    NOT NULL COMMENT '品種 FK',
                                             stage                 ENUM('JUVENILE', 'SUB_ADULT', 'ADULT', 'BREEDER')  NOT NULL COMMENT '成長階段',
                                             gender                ENUM('M', 'F', 'BOTH') DEFAULT 'BOTH'              NOT NULL COMMENT '性別',
                                             feeding_interval_days TINYINT UNSIGNED                                    NOT NULL COMMENT '餵食週期（天）',
                                             feeder_product_id     TINYINT UNSIGNED                                    NOT NULL COMMENT '建議飼料 FK',
                                             CONSTRAINT fk_feeding_rules_species FOREIGN KEY (species_id) REFERENCES species (id),
                                             CONSTRAINT fk_feeding_rules_product FOREIGN KEY (feeder_product_id) REFERENCES feeder_products (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='品種與階段對應飼料規則';

-- ----------------------------------------------------------------
-- 餵食記錄表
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
                                              CONSTRAINT fk_weight_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='體重記錄表';

-- ----------------------------------------------------------------
-- 蛻皮記錄表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS shedding_records (
                                                id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                                                snake_id     BIGINT UNSIGNED                           NOT NULL COMMENT '蛇 FK',
                                                shed_date    DATE                                      NOT NULL COMMENT '蛻皮日期',
                                                blue_phase_start_date DATE                           NULL     COMMENT '霧白開始日期',
                                                status       ENUM('COMPLETE', 'PARTIAL', 'ASSISTED')  NOT NULL COMMENT '完整/不完整/人工輔助',
                                                notes        TEXT                                      NULL     COMMENT '備註',
                                                created_at   DATETIME DEFAULT CURRENT_TIMESTAMP        NOT NULL,
                                                updated_at   DATETIME DEFAULT CURRENT_TIMESTAMP        NOT NULL ON UPDATE CURRENT_TIMESTAMP,
                                                deleted_at   DATETIME                                  NULL     COMMENT '軟刪除時間，NULL代表未刪除',
                                                CONSTRAINT fk_shedding_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='蛻皮記錄表';

-- ----------------------------------------------------------------
-- 健康記錄表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS health_records (
                                              id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                                              snake_id    BIGINT UNSIGNED                                             NOT NULL COMMENT '蛇 FK',
                                              record_date DATE                                                        NOT NULL COMMENT '記錄日期',
                                              type        ENUM('ILLNESS', 'INJURY', 'PARASITE', 'CHECKUP', 'OTHER')  NOT NULL COMMENT '類型:疾病/受傷/寄生蟲/健康檢查/其他',
                                              description TEXT                                                        NOT NULL COMMENT '描述',
                                              treatment   TEXT                                                        NULL     COMMENT '處理方式',
                                              vet_notes   TEXT                                                        NULL     COMMENT '獸醫建議',
                                              status      ENUM('ONGOING', 'RESOLVED') DEFAULT 'ONGOING'              NOT NULL COMMENT '處理中/已解決',
                                              notes       TEXT                                                        NULL     COMMENT '備註',
                                              created_at  DATETIME DEFAULT CURRENT_TIMESTAMP                          NOT NULL,
                                              updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP                          NOT NULL ON UPDATE CURRENT_TIMESTAMP,
                                              deleted_at  DATETIME                                                    NULL     COMMENT '軟刪除時間，NULL代表未刪除',
                                              CONSTRAINT fk_health_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='健康記錄表';

-- ----------------------------------------------------------------
-- 交配紀錄表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS breeding_records (
    id                   BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    male_snake_id        BIGINT UNSIGNED NOT NULL              COMMENT '公蛇 FK',
    female_snake_id      BIGINT UNSIGNED NOT NULL              COMMENT '母蛇 FK',
    breeding_start_date  DATE            NULL                  COMMENT '交配開始日期',
    breeding_end_date    DATE            NULL                  COMMENT '交配結束日期',
    batch_code           VARCHAR(50)     NULL                  COMMENT '交配批次編號',
    egg_laying_date      DATE            NULL                  COMMENT '產卵日期',
    hatching_date        DATE            NULL                  COMMENT '孵化日期',
    egg_count            SMALLINT        NULL                  COMMENT '生蛋數',
    survival_count       SMALLINT        NULL                  COMMENT '成功存活數',
    notes                TEXT            NULL                  COMMENT '備註',
    created_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at           DATETIME        NULL                  COMMENT '軟刪除時間，NULL代表未刪除',
    CONSTRAINT fk_breeding_male   FOREIGN KEY (male_snake_id)   REFERENCES snakes (id),
    CONSTRAINT fk_breeding_female FOREIGN KEY (female_snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='交配紀錄表';

-- ----------------------------------------------------------------
-- 客戶資料表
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
    notes                   TEXT                                       NULL             COMMENT '備註(喜好品種、喜好品系、預算)',
    created_at              DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at              DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL         ON UPDATE CURRENT_TIMESTAMP,
    deleted_at              DATETIME                                   NULL             COMMENT '軟刪除時間，NULL代表未刪除'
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
    order_status       ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING'         NOT NULL      COMMENT '訂單狀態',
    payment_status     ENUM('UNPAID', 'DEPOSIT_PAID', 'FULLY_PAID', 'REFUNDED')          DEFAULT 'UNPAID'          NOT NULL      COMMENT '付款狀態',
    payment_method     ENUM('BANK_TRANSFER', 'CASH', 'CREDIT_CARD', 'MOBILE_PAYMENT')                              NULL          COMMENT '付款方式',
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
    refund_amount      DECIMAL(10, 2)                                                                              NULL          COMMENT '退款金額',
    refund_date        DATE                                                                                        NULL          COMMENT '退款日期',
    refund_notes       VARCHAR(200)                                                                                NULL          COMMENT '退款備註',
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
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS order_items (
    id              BIGINT UNSIGNED   AUTO_INCREMENT PRIMARY KEY              COMMENT '品項編號',
    order_id        BIGINT UNSIGNED                               NOT NULL     COMMENT '訂單編號 FK',
    snake_id        BIGINT UNSIGNED                               NOT NULL     COMMENT '蛇的編號 FK',
    original_price  DECIMAL(10, 2)                                NOT NULL     COMMENT '原價',
    discount_amount DECIMAL(10, 2)    DEFAULT 0.00                NOT NULL     COMMENT '品項折扣金額',
    discount_notes  VARCHAR(200)                                  NULL         COMMENT '品項折扣備註',
    actual_price    DECIMAL(10, 2)                                NOT NULL     COMMENT '實際售價',
    status          VARCHAR(20)       DEFAULT 'ACTIVE'            NOT NULL     COMMENT '品項狀態：ACTIVE=有效, RETURNED=已退貨, EXCHANGED=已換貨, CANCELLED=已取消',
    return_reason   ENUM('DEATH', 'ILLNESS', 'OTHER')             NULL         COMMENT '退貨原因：DEATH=死亡, ILLNESS=生病, OTHER=其他',
    return_notes    TEXT                                          NULL         COMMENT '退貨備註',
    created_at      DATETIME          DEFAULT CURRENT_TIMESTAMP   NOT NULL,
    updated_at      DATETIME          DEFAULT CURRENT_TIMESTAMP   NOT NULL     ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_items_snake FOREIGN KEY (snake_id) REFERENCES snakes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
    COMMENT='訂單品項表';

-- ================================================================
-- 測試資料
-- ================================================================

INSERT INTO species (code, name_zh, name_en) VALUES
                                                 ('HS', '豬鼻蛇', 'Hognose Snake'),
                                                 ('BP', '球蟒',   'Ball Python'),
                                                 ('CS', '玉米蛇', 'Corn Snake');

INSERT INTO studios (name) VALUES
    ('主工作室');

-- 預設管理員帳號（密碼: admin1234，BCrypt 加密）
INSERT INTO users (username, email, password, display_name, role, is_active, studio_id) VALUES
    ('admin', 'admin@snakekeeper.com', '$2a$10$RFeySCIAmP43otcxTx6bBuYRR0XpE88c795eL67aIFAcwdqzyHxLK', '系統管理員', 'ADMIN', 1, 1);

-- 飼料品項
INSERT INTO feeder_products (name, package_qty, package_price, unit_price) VALUES
                                                                               ('日齡',     50, 500.00,  10.00),
                                                                               ('無毛',     50, 750.00,  15.00),
                                                                               ('微毛',     25, 500.00,  20.00),
                                                                               ('跳跳',     20, 500.00,  25.00),
                                                                               ('亞成',     15, 525.00,  35.00),
                                                                               ('成體',     10, 500.00,  50.00),
                                                                               ('淘汰',     10, 300.00,  30.00),
                                                                               ('大白50UP', 10, 550.00,  55.00),
                                                                               ('大白70UP', 10, 650.00,  65.00),
                                                                               ('大白100UP',10, 800.00,  80.00);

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

-- 蛇隻基本資料
INSERT INTO snakes (code, species_id, morph_en, morph_zh, gender, birth_year, birth_date, growth_stage, source, arrival_date, status, acquisition_cost, intended_use, notes, studio_id, last_fed_date, next_feed_date, last_supply_date) VALUES
                                                                                                                                                                                                                           ('MBP2200001', 2, 'Enchi',               '恩奇',   'M', '22', '2022-03-10', 'ADULT',     'SELF_BRED', '2022-05-01', 'IN_STOCK', 6000.00,  '繁殖', '',                   1, '2026-02-10', '2026-02-20', '2026-02-01'),
                                                                                                                                                                                                                           ('FBP2200001', 2, 'Black Pastel',         '黑帕斯', 'F', '22', '2022-04-20', 'BREEDER',   'VENDOR',    '2022-07-15', 'IN_STOCK', 8500.00,  '繁殖', '配種中',              1, '2026-02-12', '2026-02-26', '2026-01-15'),
                                                                                                                                                                                                                           ('FBP2300001', 2, 'Blue Eyed Leucistic',  'BEL',   'F', '23', '2023-02-14', 'BREEDER',   'VENDOR',    '2023-06-30', 'IN_STOCK', 25000.00, '繁殖', '高價品系，優先繁殖',  1, '2026-02-08', '2026-02-22', '2026-02-05'),
                                                                                                                                                                                                                           ('FBP2200002', 2, 'Spider',               '蜘蛛',  'F', '22', '2022-05-18', 'ADULT',     'VENDOR',    '2022-06-15', 'SICK',     9000.00,  NULL,   '呼吸道感染治療中',    1, '2026-01-20', NULL,         '2026-01-10'),
                                                                                                                                                                                                                           ('MBP2300001', 2, 'Banana Pied',          '香蕉派','M', '23', '2023-04-01', 'SUB_ADULT', 'SELF_BRED', '2023-05-15', 'IN_STOCK', 8000.00,  NULL,   '健康狀況良好',        1, '2026-02-14', '2026-02-21', '2026-02-10'),
                                                                                                                                                                                                                           ('FBP2300002', 2, 'Piebald',              '花斑',  'F', '23', '2023-06-05', 'SUB_ADULT', 'VENDOR',    '2023-07-12', 'IN_STOCK', 18000.00, NULL,   '',                   1, '2026-02-11', '2026-02-18', '2026-02-08'),
                                                                                                                                                                                                                           ('MBP2300002', 2, 'GHI',                  'GHI',   'M', '23', '2023-10-20', 'SUB_ADULT', 'EXCHANGE',  '2023-12-01', 'IN_STOCK', 10000.00, NULL,   '品質優良',            1, '2026-02-13', '2026-02-20', '2026-02-12'),
                                                                                                                                                                                                                           ('MBP2400001', 2, 'Pastel',               '帕斯',  'M', '24', '2024-10-01', 'JUVENILE',  'SELF_BRED', '2024-11-10', 'IN_STOCK', 3000.00,  NULL,   '',                   1, '2026-02-16', '2026-02-21', '2026-02-15'),
                                                                                                                                                                                                                           ('FBP2400001', 2, 'Clown',                '小丑',  'F', '24', '2024-09-15', 'JUVENILE',  'SELF_BRED', '2024-10-20', 'IN_STOCK', 5000.00,  NULL,   '',                   1, '2026-02-15', '2026-02-20', '2026-02-14'),
                                                                                                                                                                                                                           ('MBP2400002', 2, 'Albino',               '白化',  'M', '24', '2024-11-20', 'JUVENILE',  'SELF_BRED', '2024-12-05', 'IN_STOCK', 3500.00,  NULL,   '',                   1, '2026-02-17', '2026-02-22', '2026-02-16'),
                                                                                                                                                                                                                           ('MBP2200002', 2, 'Butter',               '奶油',  'M', '22', '2022-08-10', 'ADULT',     'VENDOR',    '2022-09-10', 'SOLD',     7500.00,  NULL,   '已售出給客戶B',       1, NULL,         NULL,         '2025-12-20'),
                                                                                                                                                                                                                           ('MBP2100001', 2, 'Yellowbelly',          '黃肚',  'M', '21', '2021-04-05', 'ADULT',     'SELF_BRED', '2021-06-12', 'DEAD',     5000.00,  NULL,   '2025年3月過世',       1, NULL,         NULL,         '2025-02-10'),
                                                                                                                                                                                                                           ('MHS2300001', 1, 'Albino',               '白化',  'M', '23', '2023-07-10', 'SUB_ADULT', 'VENDOR',    '2023-08-30', 'IN_STOCK', 22000.00, NULL,   '稀有品系',            1, '2026-02-10', '2026-02-17', '2026-02-09'),
                                                                                                                                                                                                                           ('FHS2200001', 1, 'Hypo',                 '低黑',  'F', '22', '2022-03-20', 'ADULT',     'VENDOR',    '2022-05-08', 'IN_STOCK', 19000.00, '繁殖', '',                   1, '2026-02-09', '2026-02-19', '2026-02-07'),
                                                                                                                                                                                                                           ('FHS2100001', 1, 'Normal',               '普通',  'F', '21', '2021-01-15', 'ADULT',     'EXCHANGE',  '2021-03-12', 'SOLD',     15000.00, NULL,   '已售出給客戶A',       1, NULL,         NULL,         '2025-10-05');

-- 補上親代關係
UPDATE snakes SET
                  father_id = (SELECT id FROM (SELECT id FROM snakes WHERE code = 'MBP2200001') t),
                  mother_id = (SELECT id FROM (SELECT id FROM snakes WHERE code = 'FBP2200001') t)
WHERE code IN ('MBP2400001', 'FBP2400001', 'MBP2400002');

-- ----------------------------------------------------------------
-- MBP2300001 (id=5) 餵食記錄
-- ----------------------------------------------------------------
INSERT INTO feeding_records (id, snake_id, fed_date, result, notes) VALUES
                                                                        (1,  5, '2024-01-07', 'ATE',              '正常進食，狀態良好'),
                                                                        (2,  5, '2024-01-21', 'ATE',              '食慾旺盛，一口吞'),
                                                                        (3,  5, '2024-02-04', 'REFUSED',          '拒吃，觀察中'),
                                                                        (4,  5, '2024-02-18', 'ATE',              NULL),
                                                                        (5,  5, '2024-03-03', 'SKIPPED_SHEDDING', '進入脫皮期，眼睛霧白'),
                                                                        (6,  5, '2024-03-17', 'SKIPPED_SHEDDING', '尚未完成脫皮'),
                                                                        (7,  5, '2024-03-31', 'ATE',              '脫皮完成後恢復進食'),
                                                                        (8,  5, '2024-04-14', 'ATE',              NULL),
                                                                        (9,  5, '2024-04-28', 'REFUSED',          '可能溫度偏低，調整環境中'),
                                                                        (10, 5, '2024-05-12', 'ATE',              NULL),
                                                                        (11, 5, '2024-05-12', 'ATE',              '重複輸入，已刪除'),
                                                                        (12, 5, '2024-05-26', 'ATE',              NULL),
                                                                        (13, 5, '2024-06-09', 'SKIPPED_BREEDING', '繁殖期配對中，暫停餵食'),
                                                                        (14, 5, '2024-06-23', 'SKIPPED_BREEDING', NULL),
                                                                        (15, 5, '2024-07-07', 'ATE',              '繁殖期結束，恢復正常餵食');

-- 軟刪除重複紀錄
UPDATE feeding_records SET deleted_at = '2024-05-12 18:10:00' WHERE id = 11;

INSERT INTO feeding_record_items (feeding_record_id, feeder_product_id, quantity, unit_price) VALUES
                                                                                                  (1,  2, 2, 15.00),  -- 無毛 x2
                                                                                                  (2,  4, 1, 25.00),  -- 跳跳 x1
                                                                                                  (3,  2, 1, 15.00),  -- 拒吃，嘗試無毛 x1
                                                                                                  (4,  2, 2, 15.00),  -- 無毛 x2
                                                                                                  (7,  1, 3, 10.00),  -- 脫皮後餵日齡 x3
                                                                                                  (8,  2, 2, 15.00),  -- 無毛 x2
                                                                                                  (9,  4, 1, 25.00),  -- 拒吃，嘗試跳跳 x1
                                                                                                  (10, 2, 2, 15.00),  -- 無毛 x2
                                                                                                  (10, 1, 1, 10.00),  -- 日齡 x1
                                                                                                  (11, 2, 2, 15.00),  -- 軟刪除的重複紀錄
                                                                                                  (12, 4, 1, 25.00),  -- 跳跳 x1
                                                                                                  (15, 4, 1, 25.00);  -- 跳跳 x1

-- ----------------------------------------------------------------
-- MBP2300001 (id=5) 體重記錄
-- ----------------------------------------------------------------
INSERT INTO weight_records (snake_id, weighed_date, weight_g, notes) VALUES
                                                                                       (5, '2024-01-07', 320.5, '入手首次量測'),
                                                                                       (5, '2024-01-07', 345.0, '餵食後'),
                                                                                       (5, '2024-01-21', 338.0, NULL),
                                                                                       (5, '2024-01-21', 362.5, NULL),
                                                                                       (5, '2024-02-04', 350.0, '拒吃當天量測'),
                                                                                       (5, '2024-02-18', 348.5, NULL),
                                                                                       (5, '2024-02-18', 371.0, NULL),
                                                                                       (5, '2024-03-03', 365.0, '脫皮期'),
                                                                                       (5, '2024-03-31', 358.0, '脫皮完成後，體重略降正常'),
                                                                                       (5, '2024-03-31', 382.5, NULL),
                                                                                       (5, '2024-04-14', 375.0, NULL),
                                                                                       (5, '2024-04-14', 398.0, NULL),
                                                                                       (5, '2024-05-12', 390.0, NULL),
                                                                                       (5, '2024-05-12', 415.5, NULL),
                                                                                       (5, '2024-07-07', 408.0, '繁殖期結束後恢復量測'),
                                                                                       (5, '2024-07-07', 432.0, NULL);

-- ----------------------------------------------------------------
-- MBP2300001 (id=5) 蛻皮記錄
-- ----------------------------------------------------------------
INSERT INTO shedding_records (snake_id, shed_date, blue_phase_start_date, status, notes) VALUES
                                                                                 (5, '2024-03-28', '2024-03-20', 'COMPLETE',  NULL),
                                                                                 (5, '2024-06-15', '2024-06-07', 'PARTIAL',   '尾巴有殘皮，泡水後處理'),
                                                                                 (5, '2024-09-10', '2024-09-02', 'ASSISTED',  '整體蛻皮不順，人工輔助移除'),
                                                                                 (5, '2024-12-01', '2024-11-23', 'COMPLETE',  NULL);

-- ----------------------------------------------------------------
-- MBP2300001 (id=5) 健康記錄
-- ----------------------------------------------------------------
INSERT INTO health_records (snake_id, record_date, type, description, treatment, vet_notes, status) VALUES
                                                                                                                     (5, '2024-02-10', 'ILLNESS',  '食慾不振，糞便異常',         '調高環境溫度，觀察一週',     NULL,                         'RESOLVED'),
                                                                                                                     (5, '2024-04-20', 'PARASITE', '發現體表有蟎',              '藥浴處理，清潔飼育箱',        NULL,                         'RESOLVED'),
                                                                                                                     (5, '2024-07-15', 'INJURY',   '換箱時不慎造成吻部輕微擦傷', '碘酒消毒，每日觀察',          NULL,                         'RESOLVED'),
                                                                                                                     (5, '2024-10-05', 'CHECKUP',  '定期健檢，狀態良好',         NULL,                        '體重正常，繼續維持現有飼養方式', 'RESOLVED'),
                                                                                                                     (5, '2024-12-20', 'ILLNESS',  '呼吸有異音，疑似呼吸道感染', '就醫取得抗生素，每日給藥',    '確認輕微肺炎，開立抗生素療程',  'ONGOING');

-- ----------------------------------------------------------------
-- 豬鼻交配記錄測試資料（MHS2300001 白化 × FHS2200001 低黑）
-- ----------------------------------------------------------------
INSERT INTO breeding_records (male_snake_id, female_snake_id, batch_code, breeding_start_date, breeding_end_date, egg_laying_date, hatching_date, egg_count, survival_count, notes)
VALUES
    ((SELECT id FROM snakes WHERE code = 'MHS2300001'),
     (SELECT id FROM snakes WHERE code = 'FHS2200001'),
     '2024-HOHO-001', '2024-11-10', '2024-12-01', '2025-01-30', '2025-03-25', 8, 7,
     '第一次繁殖成功，白化×低黑組合出7隻健康幼蛇'),

    ((SELECT id FROM snakes WHERE code = 'MHS2300001'),
     (SELECT id FROM snakes WHERE code = 'FHS2200001'),
     '2025-HOHO-001', '2025-10-01', '2025-10-30', NULL, NULL, NULL, NULL,
     '未成功受孕，母蛇體況不佳，計畫明年再試'),

    ((SELECT id FROM snakes WHERE code = 'MHS2300001'),
     (SELECT id FROM snakes WHERE code = 'FHS2200001'),
     '2025-HOHO-002', '2025-11-01', '2025-11-20', '2026-01-15', '2026-03-08', 6, 5,
     '白化×低黑第二次配對，期待出低黑白化後代');

-- ----------------------------------------------------------------
-- 球蟒交配記錄測試資料
-- ----------------------------------------------------------------
INSERT INTO breeding_records (male_snake_id, female_snake_id, batch_code, breeding_start_date, breeding_end_date, egg_laying_date, hatching_date, egg_count, survival_count, notes)
VALUES
    ((SELECT id FROM snakes WHERE code = 'MBP2300002'),
     (SELECT id FROM snakes WHERE code = 'FBP2300002'),
     '2024-BABA-001', '2024-11-05', '2024-12-05', '2025-01-20', '2025-04-05', 7, 6,
     'GHI × 花斑首次跨品系高階配對，成果不錯'),

    ((SELECT id FROM snakes WHERE code = 'MBP2200001'),
     (SELECT id FROM snakes WHERE code = 'FBP2200001'),
     '2025-BABA-001', '2025-11-05', '2025-12-10', '2026-02-05', NULL, 5, 4,
     '恩奇 × 黑帕，孵化中，期待出超黑骨'),

    ((SELECT id FROM snakes WHERE code = 'MBP2300001'),
     (SELECT id FROM snakes WHERE code = 'FBP2300001'),
     '2025-BABA-002', '2025-10-20', '2025-11-25', NULL, NULL, NULL, NULL,
     '香蕉派 × BEL 高品系組合，尚未確認是否受孕');