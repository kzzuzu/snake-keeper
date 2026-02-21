CREATE DATABASE IF NOT EXISTS snakekeeper_dev
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE snakekeeper_dev;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS feeding_record_items;
DROP TABLE IF EXISTS feeding_records;
DROP TABLE IF EXISTS feeder_products;
DROP TABLE IF EXISTS feeding_rules;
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
-- 品種與階段對應餵食規則表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_rules (
    id                    TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    species_id            TINYINT UNSIGNED                                    NOT NULL COMMENT '品種 FK',
    stage                 ENUM('JUVENILE', 'SUB_ADULT', 'ADULT', 'BREEDER')  NOT NULL COMMENT '成長階段：幼體/亞成/成體/繁殖',
    gender                ENUM('M', 'F', 'BOTH') DEFAULT 'BOTH'              NOT NULL COMMENT '性別，BOTH=不分公母',
    feeding_interval_days TINYINT UNSIGNED                                    NOT NULL COMMENT '餵食週期（天）',
    CONSTRAINT fk_feeding_rules_species FOREIGN KEY (species_id) REFERENCES species (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='品種與階段對應飼料規則';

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
-- 餵食記錄表
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feeding_records (
    id         INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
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
    id                INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    feeding_record_id INT UNSIGNED                               NOT NULL COMMENT '餵食紀錄 FK',
    feeder_product_id TINYINT UNSIGNED                           NOT NULL COMMENT '飼料 FK',
    quantity          TINYINT UNSIGNED DEFAULT 1                 NOT NULL COMMENT '數量',
    unit_price        DECIMAL(8, 2)                              NOT NULL COMMENT '當下單價快照',
    created_at        DATETIME         DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_item_record   FOREIGN KEY (feeding_record_id) REFERENCES feeding_records (id),
    CONSTRAINT fk_item_product  FOREIGN KEY (feeder_product_id) REFERENCES feeder_products (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='餵食記錄明細表';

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
    ('admin', 'admin@snakekeeper.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '管理員', 'ADMIN', 1, 1);

-- 餵食規則（豬鼻蛇 species_id=1，球蟒 species_id=2，玉米蛇 species_id=3）
INSERT INTO feeding_rules (species_id, stage, gender, feeding_interval_days) VALUES
    (1, 'JUVENILE',  'BOTH', 5),
    (1, 'SUB_ADULT', 'BOTH', 7),
    (1, 'ADULT',     'BOTH', 10),
    (1, 'BREEDER',   'F',    12),
    (1, 'BREEDER',   'M',    12),
    (2, 'JUVENILE',  'BOTH', 5),
    (2, 'SUB_ADULT', 'BOTH', 7),
    (2, 'ADULT',     'BOTH', 10),
    (2, 'BREEDER',   'F',    12),
    (2, 'BREEDER',   'M',    12),
    (3, 'ADULT',     'BOTH', 12);

-- 飼料品項
INSERT INTO feeder_products (name, package_qty, package_price, unit_price) VALUES
    ('乳鼠',   50, 500.00,  10.00),
    ('小白鼠', 25, 500.00,  20.00),
    ('大白鼠', 10, 500.00,  50.00),
    ('跳鼠',   20, 400.00,  20.00);

-- 蛇隻基本資料（先不設 father_id / mother_id，後面 UPDATE 補上）
-- species_id: 1=豬鼻蛇(HS), 2=球蟒(BP)
INSERT INTO snakes (code, species_id, morph_en, morph_zh, gender, birth_year, birth_date, growth_stage, source, arrival_date, status, acquisition_cost, intended_use, notes, studio_id, last_fed_date, next_feed_date) VALUES
    -- 球蟒（成體，可繁殖的親代）
    ('MBP2200001', 2, 'Enchi',        '恩奇',     'M', '22', '2022-03-10', 'ADULT',     'SELF_BRED', '2022-05-01', 'IN_STOCK', 6000.00,  '繁殖',   '',                   1, '2026-02-10', '2026-02-20'),
    ('FBP2200001', 2, 'Black Pastel', '黑帕斯',   'F', '22', '2022-04-20', 'BREEDER',   'VENDOR',    '2022-07-15', 'IN_STOCK', 8500.00,  '繁殖',   '配種中',              1, '2026-02-12', '2026-02-26'),
    ('FBP2300001', 2, 'Blue Eyed Leucistic', 'BEL', 'F', '23', '2023-02-14', 'BREEDER', 'VENDOR',    '2023-06-30', 'IN_STOCK', 25000.00, '繁殖',   '高價品系，優先繁殖',  1, '2026-02-08', '2026-02-22'),
    ('FBP2200002', 2, 'Spider',       '蜘蛛',     'F', '22', '2022-05-18', 'ADULT',     'VENDOR',    '2022-06-15', 'SICK',     9000.00,  NULL,     '呼吸道感染治療中',    1, '2026-01-20', NULL),

    -- 球蟒（亞成）
    ('MBP2300001', 2, 'Banana Pied',  '香蕉派',   'M', '23', '2023-04-01', 'SUB_ADULT', 'SELF_BRED', '2023-05-15', 'IN_STOCK', 8000.00,  NULL,     '健康狀況良好',        1, '2026-02-14', '2026-02-21'),
    ('FBP2300002', 2, 'Piebald',      '花斑',     'F', '23', '2023-06-05', 'SUB_ADULT', 'VENDOR',    '2023-07-12', 'IN_STOCK', 18000.00, NULL,     '',                   1, '2026-02-11', '2026-02-18'),
    ('MBP2300002', 2, 'GHI',          'GHI',      'M', '23', '2023-10-20', 'SUB_ADULT', 'EXCHANGE',  '2023-12-01', 'IN_STOCK', 10000.00, NULL,     '品質優良',            1, '2026-02-13', '2026-02-20'),

    -- 球蟒（幼體，自繁後代）
    ('MBP2400001', 2, 'Pastel',       '帕斯',     'M', '24', '2024-10-01', 'JUVENILE',  'SELF_BRED', '2024-11-10', 'IN_STOCK', 3000.00,  NULL,     '',                   1, '2026-02-16', '2026-02-21'),
    ('FBP2400001', 2, 'Clown',        '小丑',     'F', '24', '2024-09-15', 'JUVENILE',  'SELF_BRED', '2024-10-20', 'IN_STOCK', 5000.00,  NULL,     '',                   1, '2026-02-15', '2026-02-20'),
    ('MBP2400002', 2, 'Albino',       '白化',     'M', '24', '2024-11-20', 'JUVENILE',  'SELF_BRED', '2024-12-05', 'IN_STOCK', 3500.00,  NULL,     '',                   1, '2026-02-17', '2026-02-22'),

    -- 球蟒（售出 / 死亡）
    ('MBP2200002', 2, 'Butter',       '奶油',     'M', '22', '2022-08-10', 'ADULT',     'VENDOR',    '2022-09-10', 'SOLD',     7500.00,  NULL,     '已售出給客戶B',       1, NULL,         NULL),
    ('MBP2100001', 2, 'Yellowbelly',  '黃肚',     'M', '21', '2021-04-05', 'ADULT',     'SELF_BRED', '2021-06-12', 'DEAD',     5000.00,  NULL,     '2025年3月過世',       1, NULL,         NULL),

    -- 豬鼻蛇
    ('MHS2300001', 1, 'Albino',       '白化',     'M', '23', '2023-07-10', 'SUB_ADULT', 'VENDOR',    '2023-08-30', 'IN_STOCK', 22000.00, NULL,     '稀有品系',            1, '2026-02-10', '2026-02-17'),
    ('FHS2200001', 1, 'Hypo',         '低黑',     'F', '22', '2022-03-20', 'ADULT',     'VENDOR',    '2022-05-08', 'IN_STOCK', 19000.00, '繁殖',   '',                   1, '2026-02-09', '2026-02-19'),
    ('FHS2100001', 1, 'Normal',       '普通',     'F', '21', '2021-01-15', 'ADULT',     'EXCHANGE',  '2021-03-12', 'SOLD',     15000.00, NULL,     '已售出給客戶A',       1, NULL,         NULL);

-- 補上親代關係（自繁幼體的父母）
UPDATE snakes SET
    father_id = (SELECT id FROM (SELECT id FROM snakes WHERE code = 'MBP2200001') t),
    mother_id = (SELECT id FROM (SELECT id FROM snakes WHERE code = 'FBP2200001') t)
WHERE code IN ('MBP2400001', 'FBP2400001', 'MBP2400002');
