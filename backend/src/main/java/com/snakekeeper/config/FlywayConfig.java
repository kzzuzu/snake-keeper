package com.snakekeeper.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Flyway 設定。
 *
 * <p>因為專案使用自訂的主從雙資料庫設定（primary / replica），
 * Spring Boot 的 Flyway 自動設定找不到標準的 spring.datasource，
 * 所以改為手動建立 Flyway Bean，明確指向 primaryDataSource。</p>
 *
 * <p>Migration 檔案放在 resources/db/migration/，命名規則：V{版號}__{說明}.sql</p>
 */
@Configuration
public class FlywayConfig {

    @Bean(initMethod = "migrate")
    public Flyway flyway(@Qualifier("primaryDataSource") DataSource primaryDataSource) {
        return Flyway.configure()
                .dataSource(primaryDataSource)
                .locations("classpath:db/migration")
                .load();
    }
}
