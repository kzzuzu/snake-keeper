# Jenkins CI/CD 配置指南

## Docker 快速開始（推薦）

### 前置需求

僅需安裝 Docker（[Docker Desktop](https://www.docker.com/products/docker-desktop) 或 Docker Engine）。

### 啟動 Jenkins

```bash
docker compose -f docker-compose.jenkins.yml up -d --build  # 啟動
docker compose -f docker-compose.jenkins.yml logs -f        # 查看日誌
docker compose -f docker-compose.jenkins.yml down           # 停止
```

### 首次登入

1. 取得初始密碼：
   ```bash
   docker exec snake-keeper-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
   ```
2. 開啟 http://localhost:8090/jenkins
3. 輸入初始密碼 → 安裝建議插件 → 建立管理員帳號

### 內建工具

Docker 映像已預裝，無需額外配置：

| 工具 | 版本 |
|------|------|
| Java | JDK 21 |
| Maven | 3.9.6 |
| Node.js | 20.x |
| Git | latest |

### 配置 Pipeline 專案

1. 登入 Jenkins → "New Item"
2. 名稱：`snake-keeper-pipeline`，類型：Pipeline
3. Pipeline 設定：
   - **Definition**: Pipeline script from SCM
   - **SCM**: Git
   - **Repository URL**: 你的 Git repository URL
   - **Branch Specifier**: `*/feature` 或 `*/main`
   - **Script Path**: `Jenkinsfile`
4. Save → Build Now

---

## Pipeline 階段說明

```
Checkout → Backend Build → Backend Test → Backend Package
    ↓
Frontend Install Dependencies → Frontend Type Check → Frontend Build
    ↓
Archive Artifacts
```

| 階段 | 說明 | 指令 |
|------|------|------|
| Checkout | 檢出程式碼 | `checkout scm` |
| Backend Build | 編譯後端 | `mvn clean compile` |
| Backend Test | 執行測試 + JaCoCo 覆蓋率 | `mvn test` |
| Backend Package | 打包 JAR | `mvn package -DskipTests` |
| Frontend Install | 安裝 npm 依賴 | `npm install` |
| Frontend Type Check | TypeScript 檢查 | `npm run type-check` |
| Frontend Build | 建置前端 | `npm run build` |
| Archive Artifacts | 封存 JAR 和 dist | - |

### Post Actions

- **成功 / 失敗**: 發送 Email 通知
- **Always**: 清理工作空間（`cleanWs()`）
- **測試報告**: JUnit 測試報告 + JaCoCo 覆蓋率報告

---

## 資料持久化與維運

```bash
# Jenkins 資料儲存在 Docker volume
docker volume ls | grep jenkins

# 備份
docker run --rm \
  -v snake-keeper-jenkins_jenkins_home:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/jenkins-backup.tar.gz -C /data .

# 還原
docker run --rm \
  -v snake-keeper-jenkins_jenkins_home:/data \
  -v $(pwd):/backup \
  alpine sh -c "cd /data && tar xzf /backup/jenkins-backup.tar.gz"

# 更新 Jenkins 版本
docker compose -f docker-compose.jenkins.yml down
docker compose -f docker-compose.jenkins.yml build --no-cache
docker compose -f docker-compose.jenkins.yml up -d

# 完全移除（含 volume）
docker compose -f docker-compose.jenkins.yml down -v
```

---

## 常見問題

### Q: Pipeline 找不到 Maven 或 NodeJS？
確認 Global Tool Configuration 中的工具名稱與 Jenkinsfile 一致。

### Q: 後端測試失敗？
1. 確認 JDK 版本為 21
2. 檢查 Maven 是否能下載依賴
3. 查看 Console Output 的詳細錯誤

### Q: 前端建置失敗？
專案要求 Node.js ^20.19.0 或 >=22.12.0，確認版本正確。

### Q: JaCoCo 覆蓋率報告無法顯示？
確認 JaCoCo Plugin 已安裝且 `backend/target/jacoco.exec` 存在。

---

## 參考資源

- [Jenkins 官方文件](https://www.jenkins.io/doc/)
- [Pipeline 語法參考](https://www.jenkins.io/doc/book/pipeline/syntax/)
