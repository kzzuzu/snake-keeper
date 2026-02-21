# 專案配置與部署指南

## 專案設定檔總覽

```
snake-keeper/
├── docker-compose.yml                  # Docker 容器編排
├── docker-compose.jenkins.yml          # Jenkins CI 容器編排
├── docker/
│   ├── backend.Dockerfile              # 後端建構
│   ├── frontend.Dockerfile             # 前端建構
│   └── mysql/init.sql                  # 資料庫初始化
├── nginx/nginx.conf                    # 反向代理設定
├── frontend/nginx.conf                 # 前端容器內的 nginx
├── backend/
│   ├── pom.xml                         # Maven 建構與依賴管理
│   ├── .env / .env.example             # 環境變數（機敏資料，不進版控）
│   └── src/main/resources/
│       ├── application.yml             # 共用設定
│       ├── application-dev.yml         # 開發環境設定
│       ├── application-prod.yml        # 生產環境設定
│       └── logback-spring.xml          # 日誌設定
└── backend/src/test/resources/
    └── application-test.yml            # 測試環境設定
```

### 為什麼設定檔分散在不同地方？

這是現代專案的標準做法——**關注點分離**：

| 層級 | 檔案 | 負責什麼 |
|------|------|----------|
| **基礎設施** | `docker-compose.yml`、Dockerfile | 容器怎麼跑、服務怎麼編排 |
| **網路層** | `nginx/nginx.conf` | 路由、反向代理、靜態資源 |
| **應用層** | `application*.yml` | Spring Boot 的業務設定 |
| **機敏資料** | `.env` | 密碼、API Key，不進版控 |
| **建構** | `pom.xml` | 依賴管理、打包方式 |
| **CI/CD** | `docker-compose.jenkins.yml` | 自動化部署流程 |

## Spring Boot 多環境配置

本專案使用 Spring Boot 的 Profile 機制，根據不同環境自動載入對應的配置檔。

### 1. application.yml（共用設定）

所有環境共用的基礎設定：
- 預設啟用的 Profile：`dev`
- JPA 基本設定
- Redis 連線設定
- Jackson 序列化配置
- 伺服器基本設定

```yaml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}  # 預設使用 dev 環境
```

### 2. application-dev.yml（開發環境）

| 項目 | 設定 |
|------|------|
| **資料庫** | MySQL（localhost:3306） |
| **JPA** | `ddl-auto: update`、`show-sql: true` |
| **日誌級別** | DEBUG（含 SQL、Hibernate） |
| **熱重載** | Spring DevTools 啟用 |
| **錯誤訊息** | 完整顯示（含堆疊追蹤） |
| **Actuator** | 所有端點開放 |
| **連線池** | 最大 10 連線 |

### 3. application-test.yml（測試環境）

| 項目 | 設定 |
|------|------|
| **資料庫** | H2 記憶體資料庫（`jdbc:h2:mem:testdb`） |
| **JPA** | `ddl-auto: create-drop`（每次測試後清空） |
| **日誌級別** | INFO（減少測試輸出） |
| **伺服器端口** | 0（隨機分配，避免衝突） |

### 4. application-prod.yml（生產環境）

| 項目 | 設定 |
|------|------|
| **資料庫** | MySQL（透過環境變數設定連線） |
| **JPA** | `ddl-auto: validate`（不自動修改結構）、`show-sql: false` |
| **日誌級別** | WARN / INFO |
| **連線池** | 最大 20 連線，含 idle/lifetime 設定 |
| **HTTP 壓縮** | 啟用（≥1024 bytes） |
| **錯誤訊息** | 不顯示敏感資訊 |
| **Actuator** | 僅開放 health、info、metrics |
| **Graceful Shutdown** | 啟用 |

---

### 設定檔載入順序

```
1. 載入 application.yml（共用設定）
2. 載入 application-dev.yml 或 application-prod.yml（蓋掉相同的設定）
3. 讀取 .env 的環境變數（蓋掉 ${} 裡的預設值）
```

優先權由低到高：
```
application.yml < application-dev/prod.yml < .env
```

---


### 切換環境

```bash
# 環境變數
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run

# Maven 參數
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# IDE（IntelliJ IDEA）
# Run > Edit Configurations > Environment variables: SPRING_PROFILES_ACTIVE=dev

# .env 檔案
cp backend/.env.example backend/.env
```

## 環境變數

### 共用變數

| 變數名 | 說明 | 預設值 |
|--------|------|--------|
| `SPRING_PROFILES_ACTIVE` | 啟用的 Profile | `dev` |
| `SERVER_PORT` | 伺服器端口 | `8080` |
| `LOG_PATH` | 日誌輸出路徑 | `./logs`（dev）、`/var/log/snake-keeper`（prod） |

### 資料庫相關

| 變數名 | 說明 | 預設值 |
|--------|------|--------|
| `DB_HOST` | 資料庫主機 | `localhost`（dev）、`mysql`（Docker） |
| `DB_PORT` | 資料庫端口 | `3306` |
| `DB_NAME` | 資料庫名稱 | `snakekeeper_dev`（dev）、`snakekeeper`（prod） |
| `DB_USERNAME` | 資料庫使用者 | `snakekeeper` |
| `DB_PASSWORD` | 資料庫密碼 | `snakekeeper` |
| `DB_ROOT_PASSWORD` | MySQL root 密碼（Docker） | `rootpassword` |

### Redis 相關

| 變數名 | 說明 | 預設值 |
|--------|------|--------|
| `REDIS_HOST` | Redis 主機 | `localhost`（dev）、`redis`（Docker） |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密碼 | （空） |

## Docker 部署

### 架構

```
                    ┌──────────┐
         :80        │  Nginx   │
  User ──────────►  │ (代理)   │
                    └────┬─────┘
                         │
              ┌──────────┴──────────┐
              ▼                     ▼
        ┌──────────┐         ┌──────────┐
        │ Frontend │         │ Backend  │
        │ (Vue)    │         │ (Spring) │
        └──────────┘         └──┬───┬───┘
                                │   │
                    ┌───────────┘   └───────────┐
                    ▼                           ▼
              ┌──────────┐               ┌──────────┐
              │  MySQL   │               │  Redis   │
              │ :3306    │               │ :6379    │
              └──────────┘               └──────────┘
```

### 啟動與操作

```bash
# 建構並啟動所有服務
docker compose up -d --build

# 確認服務狀態
docker compose ps

# 常用操作
docker compose logs -f             # 查看所有服務日誌
docker compose logs -f backend     # 只看後端日誌
docker compose restart backend     # 重啟單一服務
docker compose down                # 停止所有服務（保留資料）
docker compose down -v             # 停止並刪除所有資料（慎用）
```

啟動後的服務：

| 服務 | 位址 |
|------|------|
| 前端 | http://localhost |
| 後端 API | http://localhost/api |
| MySQL | localhost:3306 |
| Redis | localhost:6379 |

### 資料持久化

| Volume | 用途 | 刪除時機 |
|--------|------|----------|
| `mysql-data` | 資料庫資料 | `docker compose down -v` |
| `redis-data` | 快取資料 | `docker compose down -v` |
| `./logs/` | 應用程式日誌（bind mount） | 手動刪除 |
| `./nginx/nginx.conf` | Nginx 設定檔（bind mount） | - |

Backend 的 `LOG_PATH` 環境變數設為 `/app/logs`，透過 bind mount 對應到本機 `./logs/` 目錄。

### 備份與還原

```bash
# 備份資料庫
docker exec snake-keeper-mysql mysqldump -u snakekeeper -psnakekeeper snakekeeper > backup.sql

# 還原資料庫
docker exec -i snake-keeper-mysql mysql -u snakekeeper -psnakekeeper snakekeeper < backup.sql
```

### 更新版本

```bash
git pull
docker compose up -d --build
```

### 本地開發部署

適用於日常開發，只用 Docker 跑資料庫，應用程式在本機執行：

```bash
# 只啟動 MySQL 和 Redis
docker compose up mysql redis -d

# 啟動後端（另開終端）
cd backend
cp .env.example .env
mvn spring-boot:run

# 啟動前端（另開終端）
cd frontend
npm install
npm run dev
```

- 後端：http://localhost:8080
- 前端：http://localhost:5173（Vite dev server）

### 系統需求

| 項目 | 最低需求 |
|------|----------|
| Docker | 20.10+ |
| 記憶體 | 2GB 以上（Docker 分配） |
| 硬碟空間 | 1GB（映像 + 資料） |

## 日誌配置

設定檔：`backend/src/main/resources/logback-spring.xml`

### 各環境日誌策略

**開發環境 (dev)：**

| 項目 | 設定 |
|------|------|
| 輸出位置 | Console + `./logs/snake-keeper-dev.log` |
| 單檔大小 | 10MB |
| 保留天數 | 7 天 |
| 總容量上限 | 100MB |
| 錯誤日誌分離 | 否 |

**生產環境 (prod)：**

| 項目 | 一般日誌 | 錯誤日誌 |
|------|----------|----------|
| 輸出位置 | `logs/snake-keeper.log` | `logs/snake-keeper-error.log` |
| 單檔大小 | 50MB | 50MB |
| 保留天數 | 30 天 | 90 天 |
| 總容量上限 | 5GB | 10GB |

**測試環境 (test)：** 只輸出到 Console，不寫檔案。

### 各環境日誌級別

| Logger | Dev | Test | Prod |
|--------|-----|------|------|
| Root | INFO | INFO | WARN |
| `com.snakekeeper` | DEBUG | DEBUG | INFO |
| `org.springframework.web` | DEBUG | WARN | WARN |
| `org.hibernate.SQL` | DEBUG | - | WARN |

### 日誌檔案結構

以日期 + 序號命名歷史檔案，超過單檔大小自動切割：

```
logs/
├── snake-keeper.log                       # 當前日誌
├── snake-keeper.2026-02-18.0.log          # 歷史日誌（日期.序號）
├── snake-keeper.2026-02-18.1.log          # 同天第二個切割檔
├── snake-keeper-error.log                 # 當前錯誤日誌（僅 prod）
└── snake-keeper-error.2026-02-18.0.log    # 歷史錯誤日誌
```

### 查看日誌

```bash
tail -f logs/snake-keeper.log          # 即時查看
tail -f logs/snake-keeper-error.log    # 錯誤日誌
grep "ERROR" logs/snake-keeper.log     # 搜尋
docker logs -f snake-keeper-backend    # 容器 stdout
```

### 自訂日誌路徑

```bash
export LOG_PATH=/custom/log/path
java -jar snake-keeper.jar
# 或
java -jar snake-keeper.jar --logging.file.path=/custom/log/path
```

Logback 會在應用程式啟動時和日誌滾動時自動刪除超過 `maxHistory` 天數或超過 `totalSizeCap` 的舊檔案。

## 故障排除

### Profile 未生效
1. 檢查環境變數 `SPRING_PROFILES_ACTIVE`
2. 查看啟動日誌中的 `The following profiles are active:`
3. 確認配置檔命名正確（`application-{profile}.yml`）

### 資料庫連接失敗
1. 確認 MySQL 服務正在運行
2. 檢查 DB_HOST、DB_USERNAME、DB_PASSWORD 是否正確
3. Docker 環境下確認 `service_healthy` 條件通過

### Docker 環境 Log 看不到
1. 確認 `docker-compose.yml` 中 backend 有設定 `LOG_PATH=/app/logs`
2. 確認 bind mount `./logs:/app/logs` 存在
3. 確認 Dockerfile 中有 `mkdir -p /app/logs`

### 啟動失敗，port 被佔用
```bash
# Windows
netstat -ano | findstr :80
netstat -ano | findstr :3306

# Linux/Mac
lsof -i :80
lsof -i :3306
```

### Backend 一直重啟
通常是 MySQL 還沒準備好。`docker-compose.yml` 已設定 `service_healthy` 條件，等 MySQL healthcheck 通過後 backend 才會啟動。如果持續失敗：
```bash
docker compose logs mysql
```

### 完全重置環境
```bash
docker compose down -v
docker compose up -d --build
```

## 參考資源

- [Spring Boot 外部化配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Spring Profiles](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.profiles)
- [Logback Configuration](https://logback.qos.ch/manual/configuration.html)
