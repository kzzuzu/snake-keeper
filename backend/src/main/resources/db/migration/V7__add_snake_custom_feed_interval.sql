-- 蛇隻自訂餵食週期：NULL 表示沿用 feeding_rules 的品種預設
ALTER TABLE snakes
    ADD COLUMN custom_feed_interval_days TINYINT UNSIGNED NULL COMMENT '自訂餵食週期（天），NULL 沿用品種預設' AFTER next_feed_date;
