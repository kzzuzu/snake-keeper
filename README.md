# Snake Keeper

蛇類飼育與資料追蹤的模組化管理系統。

## 專案架構

- **後端**: Spring Boot 3.2.1 + Java 21 + Maven
- **前端**: Vue 3 + TypeScript + Vite + Element Plus
- **資料庫**: MySQL 8.0（測試環境使用 H2 記憶體資料庫）
- **快取**: Redis 7
- **反向代理**: Nginx

## 快速開始

### 使用 Docker（推薦）

```bash
docker compose up -d
```

服務將在以下位置運行：
- **前端**: http://localhost
- **後端 API**: http://localhost/api
- **MySQL**: localhost:3306
- **Redis**: localhost:6379

管理指令：
```bash
docker compose down        # 停止服務
docker compose restart     # 重啟服務
docker compose ps          # 查看狀態
docker compose logs -f     # 查看日誌
```

### 本地開發

**後端：**
```bash
cd backend
cp .env.example .env       # 設定環境變數
mvn spring-boot:run
```

**前端：**
```bash
cd frontend
npm install
npm run dev
```

> 本地開發需要自行啟動 MySQL 和 Redis，或使用 `docker compose up mysql redis -d` 只啟動資料庫服務。

## 文件

| 文件 | 說明 |
|------|------|
| [配置與部署](docs/CONFIGURATION.md) | 設定檔總覽、環境配置、Docker 部署、日誌設定 |
| [開發規範](docs/CONTRIBUTING.md) | Git 提交規範、專案結構、測試、Code Review |
| [Jenkins CI/CD](docs/JENKINS.md) | Jenkins Pipeline 設定與使用 |

## 授權

MIT License
