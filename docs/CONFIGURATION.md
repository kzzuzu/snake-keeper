# 專案配置與部署指南

## 專案設定檔總覽

```
snake-keeper/
├── docker-compose.yml                  # Docker 容器編排
├── docker/
│   ├── jenkins/                        # Jenkins CI 容器
│   │   ├── Dockerfile
│   │   └── compose.yml
│   └── mysql/                          # MySQL 初始化腳本
│       ├── initdb.d/
│       └── replica-setup.sh
├── nginx/nginx.conf                    # 反向代理設定
├── backend/
│   ├── pom.xml                         # Maven 建構與依賴管理
│   ├── .env                            # 本機開發用環境變數（不進版控）
│   ├── .env.production                 # 生產環境變數（不進版控）
│   ├── .env.example                    # 環境變數範例（進版控）
│   └── src/main/resources/
│       ├── application.yml             # 共用設定
│       ├── application-dev.yml         # 開發環境設定
│       ├── application-prod.yml        # 生產環境設定
│       └── logback-spring.xml          # 日誌設定
```

### 為什麼設定檔分散在不同地方？

這是現代專案的標準做法——**關注點分離**：

| 層級 | 檔案 | 負責什麼 |
|------|------|----------|
| **基礎設施** | `docker-compose.yml`、Dockerfile | 容器怎麼跑、服務怎麼編排 |
| **網路層** | `nginx/nginx.conf` | 路由、反向代理、靜態資源 |
| **應用層** | `application*.yml` | Spring Boot 的業務設定 |
| **機敏資料** | `.env` / `.env.production` | 密碼、API Key，不進版控 |
| **建構** | `pom.xml` | 依賴管理、打包方式 |
| **CI/CD** | `docker/jenkins/compose.yml`、`Jenkinsfile` | 自動化建置流程 |

---

## 環境變數

### 共用變數

| 變數名 | 說明 | 預設值 |
|--------|------|--------|
| `SPRING_PROFILES_ACTIVE` | 啟用的 Profile | `dev` |
| `SERVER_PORT` | 伺服器端口 | `8080` |
| `LOG_PATH` | 日誌輸出路徑 | `./logs`（dev）、`/app/logs`（prod） |

### 資料庫相關

| 變數名 | 說明 |
|--------|------|
| `DB_HOST` | 主庫主機（dev: `localhost`，Docker: `mysql-primary`） |
| `DB_PORT` | 主庫端口（預設 `3306`） |
| `DB_REPLICA_HOST` | 從庫主機（dev: `localhost`，Docker: `mysql-replica`） |
| `DB_REPLICA_PORT` | 從庫端口（預設 `3306`） |
| `DB_NAME` | 資料庫名稱 |
| `DB_USERNAME` | 資料庫使用者 |
| `DB_PASSWORD` | 資料庫密碼 |

### Redis 相關

| 變數名 | 說明 |
|--------|------|
| `REDIS_HOST` | Redis 主機（dev: `localhost`，Docker: `snake-keeper-redis`） |
| `REDIS_PORT` | Redis 端口（預設 `6379`） |
| `REDIS_PASSWORD` | Redis 密碼（空則不驗證） |

### JWT 相關

| 變數名 | 說明 |
|--------|------|
| `JWT_SECRET` | JWT 簽名金鑰（生產環境請用 `openssl rand -base64 32` 產生） |
| `JWT_EXPIRATION` | Token 有效期（毫秒，預設 30 天） |

### CORS

| 變數名 | 說明 |
|--------|------|
| `CORS_ALLOWED_ORIGINS` | 允許的前端來源，多個以逗號分隔 |

---

## Spring Boot 多環境配置

本專案使用 Spring Boot 的 Profile 機制，根據不同環境自動載入對應的配置檔。

### 設定檔載入順序

```
1. 載入 application.yml（共用設定）
2. 載入 application-dev.yml 或 application-prod.yml（蓋掉相同的設定）
3. 讀取環境變數（蓋掉 ${} 裡的預設值）
   - 本機開發：IDE 載入 .env
   - 生產環境：docker-compose 載入 .env.production
```

優先權由低到高：
```
application.yml < application-dev/prod.yml < 環境變數（.env / .env.production）
```

### 各環境設定對照

| 項目 | dev | test | prod |
|------|-----|------|------|
| **資料庫** | MySQL localhost | H2 記憶體資料庫 | MySQL（環境變數） |
| **日誌級別** | DEBUG | INFO | WARN / INFO |
| **熱重載** | 啟用 | - | - |
| **錯誤訊息** | 完整顯示 | - | 不顯示敏感資訊 |
| **Actuator** | 所有端點開放 | - | 僅 health、info、metrics |
| **HTTP 壓縮** | - | - | 啟用（≥1024 bytes） |
| **Graceful Shutdown** | - | - | 啟用 |
| **連線池上限** | 10 | - | 20 |

### 切換環境

```bash
# 環境變數
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run

# Maven 參數
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# IDE（IntelliJ IDEA）
# Run > Edit Configurations > Environment variables: SPRING_PROFILES_ACTIVE=dev
```

---

## Docker 部署

### 架構

```
                    ┌──────────────────────────┐
         :80        │          Nginx           │
  User ──────────►  │  反向代理 + 靜態資源      │
                    └────────────┬─────────────┘
                                 │
                    ┌────────────▼─────────────┐
                    │     Spring Boot Backend  │
                    └──────┬──────────┬────────┘
                           │          │
              ┌────────────▼──┐   ┌───▼────────────┐
              │ MySQL Primary │   │  MySQL Replica  │
              │   (寫入)      │   │    (讀取)       │
              └───────────────┘   └─────────────────┘
                           │
              ┌────────────▼──┐
              │     Redis     │
              │  (快取/JWT)   │
              └───────────────┘
```

### 啟動與操作

```bash
# 建構並啟動所有服務
docker compose up -d --build

# 確認服務狀態
docker compose ps

# 常用操作
docker compose logs -f                  # 查看所有服務日誌
docker compose logs -f backend          # 只看後端日誌
docker compose restart backend          # 重啟單一服務
docker compose down                     # 停止所有服務（保留資料）
docker compose down -v                  # 停止並刪除所有資料（慎用）
```

啟動後的服務：

| 服務 | 位址 |
|------|------|
| 前端 | http://localhost |
| 後端 API | http://localhost/api |
| MySQL Primary | localhost:3307 |
| MySQL Replica | localhost:3308 |

### 資料持久化

| Volume | 用途 | 刪除時機 |
|--------|------|----------|
| `mysql-primary-data` | 主庫資料 | `docker compose down -v` |
| `mysql-replica-data` | 從庫資料 | `docker compose down -v` |
| `redis-data` | 快取資料 | `docker compose down -v` |
| `./logs/` | 應用程式日誌（bind mount） | 手動刪除 |

### 備份與還原

```bash
# 備份資料庫
docker exec snake-keeper-mysql-primary mysqldump -u snakekeeper -psnakekeeper snakekeeper > backup.sql

# 還原資料庫
docker exec -i snake-keeper-mysql-primary mysql -u snakekeeper -psnakekeeper snakekeeper < backup.sql
```

### 更新版本

```bash
git pull
docker compose up -d --build
```

### 本地開發

只用 Docker 跑資料庫，應用程式在本機執行：

```bash
# 只啟動 MySQL 和 Redis
docker compose up mysql-primary redis -d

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

---

## 日誌配置

設定檔：`backend/src/main/resources/logback-spring.xml`

### 各環境日誌策略

| 項目 | dev | prod（一般） | prod（錯誤） |
|------|-----|------------|------------|
| 輸出位置 | Console + `snake-keeper-dev.log` | `snake-keeper.log` | `snake-keeper-error.log` |
| 單檔大小 | 10MB | 50MB | 50MB |
| 保留天數 | 7 天 | 30 天 | 90 天 |
| 總容量上限 | 100MB | 5GB | 10GB |

測試環境只輸出到 Console，不寫檔案。

### 各環境日誌級別

| Logger | dev | test | prod |
|--------|-----|------|------|
| Root | INFO | INFO | WARN |
| `com.snakekeeper` | DEBUG | DEBUG | INFO |
| `org.springframework.web` | DEBUG | WARN | WARN |

### 查看日誌

```bash
tail -f logs/snake-keeper.log          # 即時查看
tail -f logs/snake-keeper-error.log    # 錯誤日誌
grep "ERROR" logs/snake-keeper.log     # 搜尋錯誤
docker logs -f snake-keeper-backend    # 容器 stdout
```

---

## 故障排除

### Profile 未生效
1. 檢查環境變數 `SPRING_PROFILES_ACTIVE`
2. 查看啟動日誌中的 `The following profiles are active:`
3. 確認配置檔命名正確（`application-{profile}.yml`）

### 資料庫連接失敗
1. 確認 MySQL 服務正在運行
2. 檢查 `DB_HOST`、`DB_USERNAME`、`DB_PASSWORD` 是否正確
3. Docker 環境下確認 `service_healthy` 條件通過

### Redis 連接失敗
1. 本機開發確認 Redis container 有加 `-p 6379:6379` port mapping
2. 確認 `REDIS_HOST` 設定正確（本機用 `localhost`，Docker 用 `snake-keeper-redis`）

### 啟動失敗，port 被佔用
```bash
# Windows
netstat -ano | findstr :80
netstat -ano | findstr :3307

# Linux/Mac
lsof -i :80
lsof -i :3307
```

### Backend 一直重啟
通常是 MySQL 還沒準備好。`docker-compose.yml` 已設定 `service_healthy` 條件，等 healthcheck 通過後 backend 才會啟動。如果持續失敗：
```bash
docker compose logs mysql-primary
```

### 完全重置環境
```bash
docker compose down -v
docker compose up -d --build
```

---

## 參考資源

- [Spring Boot 外部化配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Spring Profiles](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.profiles)
- [Logback Configuration](https://logback.qos.ch/manual/configuration.html)
