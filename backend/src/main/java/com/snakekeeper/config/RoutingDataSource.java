package com.snakekeeper.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 動態路由 DataSource：
 * - 唯讀事務（@Transactional(readOnly=true)）→ 從庫（Replica）
 * - 寫入事務（@Transactional）           → 主庫（Primary）
 */
public class RoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        return TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                ? DataSourceType.REPLICA
                : DataSourceType.PRIMARY;
    }
}
