# 專案配置指南

## 配置檔案結構

本專案使用Spring Boot的多環境配置機制，根據不同的環境自動載入對應的配置檔。

### 配置檔案列表

```
src/main/resources/
├── application.yml              # 主配置檔（基礎配置）
├── application-dev.yml          # 開發環境配置
├── application-test.yml         # 測試環境配置
├── application-prod.yml         # 生產環境配置
└── logback-spring.xml          # 日誌配置
```

## 環境配置說明

### 1. application.yml (主配置)

這是基礎配置檔，包含所有環境共用的設定：
- 預設啟用的profile：`dev`
- 基本的資料庫連接設定
- Jackson序列化配置
- 伺服器基本設定

**重要配置項：**
```yaml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}  # 預設使用dev環境
```

### 2. application-dev.yml (開發環境)

開發環境專用配置：
- **資料庫**: H2記憶體資料庫
- **H2 Console**: 啟用 (http://localhost:8080/h2-console)
- **JPA**: show-sql=true, ddl-auto=update
- **日誌級別**: DEBUG
- **熱重載**: 啟用Spring DevTools
- **錯誤訊息**: 完整顯示（包含堆疊追蹤）
- **日誌檔案**: logs/snake-keeper-dev.log

**特色功能：**
- SQL語句顯示和格式化
- Hibernate參數綁定追蹤
- 完整的錯誤訊息
- Spring Actuator完全開放

### 3. application-test.yml (測試環境)

測試環境專用配置：
- **資料庫**: H2記憶體資料庫 (testdb)
- **H2 Console**: 關閉
- **JPA**: ddl-auto=create-drop (每次測試後清空)
- **日誌級別**: INFO (減少測試輸出)
- **伺服器端口**: 0 (隨機分配，避免衝突)

**測試最佳化：**
- 測試執行時自動建立和銷毀資料庫
- 降低日誌輸出
- 使用隨機端口避免衝突

### 4. application-prod.yml (生產環境)

生產環境專用配置：
- **資料庫**: 支援外部資料庫 (MySQL/PostgreSQL)
- **H2 Console**: 關閉
- **JPA**: ddl-auto=validate (不自動修改資料庫結構)
- **日誌級別**: WARN/INFO
- **連線池**: 優化配置 (最大20連線)
- **錯誤訊息**: 不顯示敏感資訊
- **壓縮**: 啟用HTTP回應壓縮
- **日誌檔案**: /var/log/snake-keeper/application.log

**安全性設定：**
- 關閉詳細錯誤訊息
- 關閉SQL顯示
- 限制Actuator端點暴露
- 使用環境變數管理敏感資訊

## 切換環境

### 方法一：使用環境變數
```bash
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### 方法二：使用Maven參數
```bash
# 開發環境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 測試環境
mvn spring-boot:run -Dspring-boot.run.profiles=test

# 生產環境
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### 方法三：使用IDE配置
在IntelliJ IDEA中：
1. Run > Edit Configurations
2. 在 Environment variables 中添加：`SPRING_PROFILES_ACTIVE=dev`
3. 或在 VM options 中添加：`-Dspring.profiles.active=dev`

### 方法四：使用.env檔案
複製 `.env.example` 為 `.env`：
```bash
cp .env.example .env
```

修改 `.env` 中的配置：
```properties
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080
```

## 日誌配置

### logback-spring.xml

專案使用Logback作為日誌框架，配置檔支援profile特定設定。

**日誌檔案位置：**
- 一般日誌: `logs/snake-keeper.log`
- 錯誤日誌: `logs/snake-keeper-error.log`

**日誌輪轉策略：**
- 單個檔案大小上限: 50MB
- 保留天數: 30天（一般日誌）/ 90天（錯誤日誌）
- 總大小上限: 5GB（一般）/ 10GB（錯誤）

**各環境日誌級別：**

| Logger | Dev | Test | Prod |
|--------|-----|------|------|
| Root | INFO | INFO | WARN |
| com.snakekeeper | DEBUG | DEBUG | INFO |
| org.springframework.web | DEBUG | WARN | WARN |
| org.hibernate.SQL | DEBUG | - | WARN |

## 資料庫配置

### 開發/測試環境 (H2)

使用內建的H2資料庫，無需額外安裝。

**H2 Console訪問：**
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:snakekeeper_dev`
- Username: `sa`
- Password: (空白)

### 生產環境 (MySQL範例)

1. 在 `application-prod.yml` 中取消註解MySQL配置：
```yaml
datasource:
  url: jdbc:mysql://localhost:3306/snakekeeper?useSSL=true&serverTimezone=UTC
  driver-class-name: com.mysql.cj.jdbc.Driver
  username: ${DB_USERNAME}
  password: ${DB_PASSWORD}
```

2. 在 `pom.xml` 中添加MySQL依賴：
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

3. 設定環境變數：
```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

### 生產環境 (PostgreSQL範例)

1. 配置：
```yaml
datasource:
  url: jdbc:postgresql://localhost:5432/snakekeeper
  driver-class-name: org.postgresql.Driver
  username: ${DB_USERNAME}
  password: ${DB_PASSWORD}
```

2. 添加依賴：
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

## 環境變數

### 必要的環境變數

| 變數名 | 說明 | 預設值 | 範例 |
|--------|------|--------|------|
| SPRING_PROFILES_ACTIVE | 啟用的profile | dev | dev, test, prod |
| SERVER_PORT | 伺服器端口 | 8080 | 8080 |

### 生產環境必要變數

| 變數名 | 說明 | 範例 |
|--------|------|------|
| DB_USERNAME | 資料庫使用者名稱 | snakekeeper_user |
| DB_PASSWORD | 資料庫密碼 | your_secure_password |

## 最佳實踐

### 1. 敏感資訊管理
- 不要將密碼等敏感資訊直接寫在配置檔中
- 使用環境變數或外部配置服務
- `.env` 檔案不要提交到版本控制系統

### 2. 環境隔離
- 開發環境使用H2記憶體資料庫
- 測試環境每次執行後清空資料
- 生產環境使用持久化資料庫

### 3. 日誌管理
- 開發環境使用DEBUG級別方便除錯
- 生產環境使用WARN/INFO減少日誌量
- 定期清理舊日誌檔案

### 4. 配置驗證
啟動應用時會顯示當前active profile：
```
The following profiles are active: dev
```

## 故障排除

### 問題1: Profile未生效
**症狀**: 使用的配置不是預期的環境

**解決方案**:
1. 檢查環境變數 `SPRING_PROFILES_ACTIVE`
2. 查看啟動日誌中的 "active profiles"
3. 確認配置檔命名正確 (application-{profile}.yml)

### 問題2: H2 Console無法訪問
**症狀**: 訪問 /h2-console 返回404

**解決方案**:
1. 確認使用dev環境（prod環境會關閉H2 Console）
2. 檢查 `application-dev.yml` 中 `h2.console.enabled: true`

### 問題3: 資料庫連接失敗
**症狀**: 啟動時拋出資料庫連接異常

**解決方案**:
1. 檢查資料庫URL、使用者名稱、密碼
2. 確認資料庫服務正在運行
3. 檢查防火牆設定
4. 驗證資料庫驅動依賴已添加到pom.xml

## 參考資源

- [Spring Boot外部化配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Spring Profiles](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.profiles)
- [Logback Configuration](https://logback.qos.ch/manual/configuration.html)
