# Logback 日誌使用指南

## 概述

本專案使用 Logback 作為日誌框架，配合 SLF4J 和 Lombok 的 `@Slf4j` 註解來簡化日誌使用。

## 配置說明

### 日誌配置文件

- **位置**: `src/main/resources/logback-spring.xml`
- **環境配置**: 支援 dev、test、prod 三種環境

### 日誌輸出位置

1. **控制台輸出**: 所有環境都會輸出到控制台（彩色顯示）
2. **檔案輸出**（根據環境不同）:
   - **開發環境 (dev)**: `./logs/snake-keeper.log` 和 `./logs/snake-keeper-error.log`
   - **生產環境 (prod)**: `/var/log/snake-keeper/snake-keeper.log` 和 `/var/log/snake-keeper/snake-keeper-error.log`
   - **可透過環境變數 `LOG_PATH` 覆寫**

### 日誌滾動策略

根據不同環境有不同的保留策略：

**開發環境 (dev)**：
- 單檔大小：10MB
- 保留時間：7 天
- 總容量限制：100MB
- 只記錄到單一日誌檔（不分離錯誤日誌）

**生產環境 (prod)**：
- 單檔大小：50MB
- 一般日誌保留：30 天，總容量 5GB
- 錯誤日誌保留：90 天，總容量 10GB
- 錯誤日誌獨立存放

**測試環境 (test)**：
- 只輸出到 Console，不寫檔案

## 使用方式

### 1. 使用 Lombok `@Slf4j` 註解（推薦）

```java
package com.snakekeeper.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SnakeService {

    public void createSnake(String name) {
        log.info("Creating snake with name: {}", name);

        try {
            // 業務邏輯
            log.debug("Snake created successfully: {}", name);
        } catch (Exception e) {
            log.error("Failed to create snake: {}", name, e);
            throw e;
        }
    }
}
```

### 2. 使用傳統方式（不推薦）

```java
package com.snakekeeper.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SnakeService {

    private static final Logger log = LoggerFactory.getLogger(SnakeService.class);

    public void createSnake(String name) {
        log.info("Creating snake with name: {}", name);
    }
}
```

## 日誌級別說明

### 級別優先順序（由高到低）
ERROR > WARN > INFO > DEBUG > TRACE

### 使用建議

| 級別  | 使用場景 | 範例 |
|-------|---------|------|
| **ERROR** | 錯誤、例外狀況 | `log.error("Database connection failed", exception)` |
| **WARN** | 警告訊息、可能的問題 | `log.warn("Cache is full, some entries will be evicted")` |
| **INFO** | 重要業務流程 | `log.info("User {} logged in", username)` |
| **DEBUG** | 調試訊息 | `log.debug("Processing request with params: {}", params)` |
| **TRACE** | 詳細追蹤訊息 | `log.trace("Entering method with args: {}", args)` |

## 不同環境的日誌級別

### Development (dev)
```yaml
root: INFO
com.snakekeeper: DEBUG
org.springframework.web: DEBUG
org.hibernate.SQL: DEBUG
```

### Test (test)
```yaml
root: INFO
com.snakekeeper: DEBUG
org.springframework: WARN
```

### Production (prod)
```yaml
root: WARN
com.snakekeeper: INFO
org.springframework: WARN
org.hibernate: WARN
```

## 日誌最佳實踐

### 1. 使用參數化日誌

```java
// 好的做法 - 使用參數化
log.info("User {} performed action {}", userId, action);

// 不好的做法 - 字串拼接
log.info("User " + userId + " performed action " + action);
```

### 2. 記錄例外堆疊

```java
// 好的做法 - 記錄完整堆疊
try {
    // 業務邏輯
} catch (Exception e) {
    log.error("Failed to process request", e);
}

// 不好的做法 - 只記錄訊息
catch (Exception e) {
    log.error("Failed to process request: " + e.getMessage());
}
```

### 3. 避免敏感資訊

```java
// 不要記錄密碼、信用卡等敏感資訊
log.info("User login: {}", user.getUsername()); // OK
log.info("User password: {}", user.getPassword()); // 禁止！
```

### 4. 適當的日誌級別

```java
// Controller 層 - 記錄請求和回應
log.info("Received request: {}", request);
log.debug("Processing with params: {}", params);

// Service 層 - 記錄業務邏輯
log.debug("Executing business logic for: {}", entity);
log.error("Business logic failed", exception);

// Repository 層 - 記錄資料存取
log.debug("Querying database with criteria: {}", criteria);
```

### 5. 條件式日誌（效能優化）

```java
// 對於複雜的字串組合，使用條件判斷
if (log.isDebugEnabled()) {
    log.debug("Complex debug info: {}", buildComplexDebugString());
}
```

## 日誌路徑配置

### 不同環境的日誌位置

| 環境 | 日誌路徑 | 配置來源 |
|------|---------|---------|
| **開發 (dev)** | `./logs/` | `application-dev.yml` |
| **測試 (test)** | `./logs/` | `application.yml` (預設) |
| **生產 (prod)** | `/var/log/snake-keeper/` | `application-prod.yml` |

### 自訂日誌路徑

可透過以下方式覆寫日誌路徑：

**方式 1: 環境變數**
```bash
# Linux/Mac
export LOG_PATH=/custom/log/path
java -jar snake-keeper.jar

# Windows
set LOG_PATH=C:\custom\log\path
java -jar snake-keeper.jar
```

**方式 2: 啟動參數**
```bash
java -jar snake-keeper.jar --logging.file.path=/custom/log/path
```

**方式 3: 修改 application.yml**
```yaml
logging:
  file:
    path: /your/custom/path
```

## 查看日誌

### 開發環境
直接查看控制台輸出或日誌檔案：
```bash
# 即時查看日誌
tail -f logs/snake-keeper.log

# 查看錯誤日誌
tail -f logs/snake-keeper-error.log

# 搜尋特定內容
grep "ERROR" logs/snake-keeper.log
```

### 生產環境
```bash
# 即時查看日誌
tail -f /var/log/snake-keeper/snake-keeper.log

# 查看錯誤日誌
tail -f /var/log/snake-keeper/snake-keeper-error.log
```

### 日誌檔案結構
```
開發環境：
snake-keeper/
└── logs/
    ├── snake-keeper.log                    # 當前日誌
    ├── snake-keeper.2024-01-01.0.log      # 歷史日誌
    ├── snake-keeper-error.log             # 當前錯誤日誌
    └── snake-keeper-error.2024-01-01.0.log # 歷史錯誤日誌

生產環境：
/var/log/snake-keeper/
├── snake-keeper.log
├── snake-keeper.2024-01-01.0.log
├── snake-keeper-error.log
└── snake-keeper-error.2024-01-01.0.log
```

## 自訂日誌格式

目前的日誌格式：
```
yyyy-MM-dd HH:mm:ss.SSS [thread] LEVEL logger - message
```

範例輸出：
```
2024-01-01 12:00:00.123 [main] INFO  com.snakekeeper.SnakeKeeperApplication - Starting Application
2024-01-01 12:00:01.456 [http-nio-8080-exec-1] DEBUG c.s.controller.HealthController - Health check called
```

## 自動清理機制

### Logback 何時清理舊日誌？

Logback 會在以下時機自動刪除過期日誌：

1. **應用程式啟動時**：檢查並刪除超過 `maxHistory` 天數的檔案
2. **日誌滾動時**：當檔案達到 `maxFileSize` 觸發滾動後，檢查清理條件
3. **超過總容量時**：刪除最舊的檔案直到符合 `totalSizeCap` 限制

**即使應用程式沒有 24/7 運行，只要啟動一次就會執行清理！**

### 開發環境特別說明

開發環境通常不會一直運行，因此：
- 設定較短的保留期限（7天）
- 設定較小的總容量限制（100MB）
- 不需要分離錯誤日誌檔案

### 手動清理日誌

如果需要手動清理：

```bash
# 刪除 7 天前的日誌
find logs/ -name "*.log" -mtime +7 -delete

# 只保留最近 5 個日誌檔案
ls -t logs/snake-keeper.*.log | tail -n +6 | xargs rm -f

# 清空當前日誌（但保留檔案）
> logs/snake-keeper.log

# 完全清空 logs 目錄
rm -rf logs/*
```

## 常見問題

### Q: 應用程式沒運行時，日誌會累積嗎？
A: 不會！只有應用程式運行時才會寫入日誌。

### Q: 很久沒啟動應用程式，舊日誌會被刪除嗎？
A: 會！下次啟動時，Logback 會檢查並刪除超過 `maxHistory` 的檔案。

### Q: 如何修改日誌級別？
A: 修改 `application-{profile}.yml` 中的 `logging.level` 配置

### Q: 如何增加自定義 Logger？
A: 在 `logback-spring.xml` 中添加 `<logger>` 配置

### Q: 日誌檔案太大怎麼辦？
A: 調整 `logback-spring.xml` 中的 `maxFileSize`、`maxHistory` 或 `totalSizeCap`

### Q: 如何在測試時關閉某些日誌？
A: 在 `application-test.yml` 中設置對應 logger 為 ERROR 或 OFF

### Q: 開發環境日誌太多，想完全關閉檔案日誌？
A: 在啟動時加上參數：`--logging.file.path=` (設為空值即可)

## 日誌分離策略建議

### 是否要分離錯誤日誌？

**開發環境 - 不建議分離**
- ✅ 需要完整上下文來理解錯誤原因
- ✅ 日誌量小，容易查看和搜尋
- ✅ IDE 工具可以輕鬆過濾
- 📝 本專案預設：不分離

**生產環境 - 視情況而定**

| 情況 | 建議 | 原因 |
|------|------|------|
| **使用日誌聚合工具** (ELK, Datadog, Sentry) | ❌ 不需要分離 | 工具會自動分類和過濾 |
| **傳統部署** (沒有日誌工具) | ✅ 建議分離 | 方便快速定位問題、設置告警 |
| **小型專案** (流量小) | ❌ 不需要分離 | 日誌量少，分離反而增加複雜度 |
| **大型專案** (高流量) | ✅ 建議分離 | 快速找到錯誤，避免在海量日誌中搜尋 |

### 其他常見的日誌組織方式

1. **按級別分離**
   ```
   logs/
   ├── info.log
   ├── warn.log
   └── error.log
   ```
   缺點：缺少上下文，難以追蹤完整流程

2. **按模組/功能分離**
   ```
   logs/
   ├── api.log          # API 請求
   ├── business.log     # 業務邏輯
   └── database.log     # 資料庫操作
   ```
   優點：方便追蹤特定功能的問題

3. **按時間分離（最常見）**
   ```
   logs/
   ├── app.log                    # 當前
   ├── app.2024-01-01.0.log      # 歷史
   └── app.2024-01-02.0.log
   ```
   優點：簡單、清晰、Logback 預設支援

4. **使用結構化日誌 + 工具**
   ```json
   {"timestamp":"2024-01-01T12:00:00","level":"ERROR","message":"..."}
   ```
   配合 ELK、Splunk 等工具分析，不需要手動分離

### 本專案的設計理念

- **開發環境**：單一日誌檔，保留 7 天，100MB 上限
- **生產環境**：提供分離錯誤日誌的選項，可根據需要註解掉
- **彈性配置**：可透過環境變數調整路徑和策略

### 如果要修改為不分離錯誤日誌

編輯 `logback-spring.xml:94`，註解掉：
```xml
<!-- <appender-ref ref="ERROR_FILE"/> -->
```

## 參考資源

- [Logback 官方文檔](http://logback.qos.ch/documentation.html)
- [SLF4J 官方文檔](http://www.slf4j.org/manual.html)
- [Spring Boot Logging](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.logging)
- [The Twelve-Factor App - Logs](https://12factor.net/logs) - 現代應用程式日誌最佳實踐
