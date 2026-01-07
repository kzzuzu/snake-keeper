# Jenkins CI/CD 配置指南

## 📋 目錄
- [🐳 Docker 快速開始（推薦）](#-docker-快速開始推薦)
- [傳統安裝方式](#傳統安裝方式)
  - [前置需求](#前置需求)
  - [Jenkins 安裝與配置](#jenkins-安裝與配置)
- [Jenkins Pipeline 說明](#jenkins-pipeline-說明)
- [常見問題](#常見問題)

---

## 🐳 Docker 快速開始（推薦）

使用 Docker 部署 Jenkins 是最簡單快速的方式，具有以下優點：

✅ **一鍵啟動** - 無需手動安裝和配置 Java、Maven、Node.js
✅ **環境隔離** - 不會污染主機環境
✅ **易於維護** - 版本升級、備份、遷移都很簡單
✅ **跨平台** - Windows、Linux、Mac 都使用相同配置
✅ **預裝工具** - 已包含所有必要的建置工具和 plugins

### 前置需求

僅需要安裝 Docker：

**Windows:**
- 下載並安裝 [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop)
- 確保 Docker Desktop 正在運行

**Linux:**
```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo systemctl start docker
sudo systemctl enable docker

# 將當前用戶加入 docker 群組
sudo usermod -aG docker $USER
newgrp docker
```

**Mac:**
- 下載並安裝 [Docker Desktop for Mac](https://www.docker.com/products/docker-desktop)

### 快速啟動步驟

#### 方法 1：使用管理腳本（最簡單）

**Windows:**
```batch
# 啟動 Jenkins
jenkins-docker.bat start

# 查看日誌
jenkins-docker.bat logs

# 停止 Jenkins
jenkins-docker.bat stop

# 查看所有指令
jenkins-docker.bat help
```

**Linux/Mac:**
```bash
# 給腳本執行權限
chmod +x jenkins-docker.sh

# 啟動 Jenkins
./jenkins-docker.sh start

# 查看日誌
./jenkins-docker.sh logs

# 停止 Jenkins
./jenkins-docker.sh stop

# 查看所有指令
./jenkins-docker.sh help
```

#### 方法 2：使用 Docker Compose

```bash
# 啟動 Jenkins（會自動建置映像）
docker compose -f docker-compose.jenkins.yml up -d --build

# 查看日誌
docker compose -f docker-compose.jenkins.yml logs -f

# 停止 Jenkins
docker compose -f docker-compose.jenkins.yml down

# 停止並刪除所有資料
docker compose -f docker-compose.jenkins.yml down -v
```

### 首次登入設定

1. **取得初始密碼**

   啟動腳本會自動顯示密碼，或手動執行：

   ```bash
   # 查看初始管理員密碼
   docker exec snake-keeper-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
   ```

2. **開啟 Jenkins**

   瀏覽器訪問：http://localhost:8090/jenkins

3. **完成初始設定**
   - 輸入初始密碼
   - 選擇 "Install suggested plugins"（建議插件已預裝，可跳過）
   - 建立第一個管理員帳號
   - 完成設定

### 內建工具版本

Docker 映像已預裝以下工具，無需額外配置：

| 工具 | 版本 | 說明 |
|------|------|------|
| Java | JDK 21 | 後端建置需要 |
| Maven | 3.9.6 | 後端依賴管理和建置 |
| Node.js | 20.x | 前端建置需要 |
| npm | latest | 前端套件管理 |
| Docker CLI | latest | 支援 Docker-in-Docker |
| Git | latest | 版本控制 |

### 資料持久化

Jenkins 資料儲存在 Docker volume 中，即使容器刪除資料也不會遺失：

```bash
# 查看 Jenkins volume
docker volume ls | grep jenkins

# 備份 Jenkins 資料
./jenkins-docker.sh backup        # Linux/Mac
jenkins-docker.bat backup         # Windows

# 還原 Jenkins 資料
./jenkins-docker.sh restore jenkins-backup/backup.tar.gz
jenkins-docker.bat restore jenkins-backup\backup.tar.gz
```

### 配置 Pipeline 專案

1. 登入 Jenkins 後，點擊 "New Item"
2. 輸入專案名稱：`snake-keeper-pipeline`
3. 選擇 "Pipeline" 類型
4. 在 Pipeline 設定中：
   - **Definition**: 選擇 "Pipeline script from SCM"
   - **SCM**: 選擇 "Git"
   - **Repository URL**: 填入您的 Git repository URL
   - **Branch Specifier**: `*/feature` 或 `*/main`
   - **Script Path**: `Jenkinsfile`
5. 點擊 "Save" 儲存
6. 點擊 "Build Now" 開始第一次建置！

### Docker 部署的進階操作

#### 查看容器狀態
```bash
docker ps | grep jenkins
```

#### 進入容器內部
```bash
docker exec -it snake-keeper-jenkins bash
```

#### 查看容器日誌
```bash
docker logs -f snake-keeper-jenkins
```

#### 更新 Jenkins 版本
```bash
# 停止現有容器
docker compose -f docker-compose.jenkins.yml down

# 重新建置映像（使用新版本）
docker compose -f docker-compose.jenkins.yml build --no-cache

# 啟動新版本
docker compose -f docker-compose.jenkins.yml up -d
```

#### 完全移除 Jenkins
```bash
# 使用管理腳本（會詢問確認）
./jenkins-docker.sh cleanup          # Linux/Mac
jenkins-docker.bat cleanup           # Windows

# 或手動執行
docker compose -f docker-compose.jenkins.yml down -v
docker volume rm snake-keeper-jenkins-home
```

### 為什麼選擇 Docker 部署？

| 比較項目 | Docker 部署 | 傳統安裝 |
|---------|------------|---------|
| 安裝時間 | < 5 分鐘 | 30-60 分鐘 |
| 環境設定 | 自動完成 | 需手動配置 |
| 依賴管理 | 全部包含 | 需分別安裝 |
| 系統影響 | 無污染 | 安裝多個軟體 |
| 版本升級 | 一個指令 | 複雜流程 |
| 備份還原 | 簡單 | 需手動處理 |
| 移除清理 | 一個指令 | 需逐一移除 |
| 跨平台 | 完全一致 | 各平台不同 |

---

## 傳統安裝方式

如果您不想使用 Docker，以下是傳統的手動安裝方式：

---

## 🔧 前置需求

### 1. Jenkins 伺服器要求
- Jenkins 版本：2.400+
- Java Runtime：JDK 17 或更高版本
- 記憶體：建議 4GB 以上
- 硬碟空間：至少 10GB（用於 workspace 和 artifacts）

### 2. 必要的 Jenkins Plugins

在 Jenkins 管理介面安裝以下 plugins：

```
- Git Plugin（版本控制）
- Pipeline Plugin（Pipeline 支援）
- Maven Integration Plugin（Maven 建置）
- NodeJS Plugin（Node.js 支援）
- JUnit Plugin（測試報告）
- JaCoCo Plugin（程式碼覆蓋率）
- Workspace Cleanup Plugin（清理工作空間）
```

**安裝方式：**
1. 進入 Jenkins > Manage Jenkins > Manage Plugins
2. 切換到 "Available" 標籤
3. 搜尋並勾選上述 plugins
4. 點擊 "Install without restart" 或 "Download now and install after restart"

---

## ⚙️ Jenkins 安裝與配置

### Step 1: 配置全域工具

進入：**Manage Jenkins > Global Tool Configuration**

#### 1.1 配置 JDK
- 名稱：`JDK 21`
- 安裝方式：選擇自動安裝或指定已安裝的 JDK 路徑
- 版本：Java 21

#### 1.2 配置 Maven
- 名稱：`Maven 3.9`
- 安裝方式：選擇自動安裝
- 版本：選擇 3.9.x 或更高版本

#### 1.3 配置 NodeJS
- 名稱：`NodeJS 20`
- 安裝方式：選擇自動安裝
- 版本：選擇 20.x 或 22.x（專案需求：^20.19.0 或 >=22.12.0）
- 全域 npm 套件：可選擇安裝 `npm@latest`

### Step 2: 建立 Pipeline 專案

1. 在 Jenkins 首頁點擊 "New Item"
2. 輸入專案名稱，例如：`snake-keeper-pipeline`
3. 選擇 "Pipeline" 類型
4. 點擊 "OK"

### Step 3: 配置 Pipeline

在專案配置頁面：

#### 3.1 General
- 描述：`Snake Keeper Application CI/CD Pipeline`
- 可選：勾選 "GitHub project" 並填入 repository URL

#### 3.2 Build Triggers
選擇觸發建置的方式：
- **手動觸發**：不勾選任何選項
- **定時建置**：勾選 "Build periodically"，例如：`H 2 * * *`（每天凌晨2點）
- **SCM 輪詢**：勾選 "Poll SCM"，例如：`H/5 * * * *`（每5分鐘檢查一次）
- **Webhook 觸發**（推薦）：配置 GitHub/GitLab webhook

#### 3.3 Pipeline
- **Definition**：選擇 "Pipeline script from SCM"
- **SCM**：選擇 "Git"
- **Repository URL**：填入您的 Git repository URL
  ```
  例如：https://github.com/yourusername/snake-keeper.git
  ```
- **Credentials**：如果是私有 repository，需要新增認證
- **Branch Specifier**：填入要建置的分支
  ```
  */main  （建置 main 分支）
  */feature  （建置 feature 分支）
  */develop  （建置 develop 分支）
  ```
- **Script Path**：`Jenkinsfile`（預設值）

#### 3.4 儲存配置
點擊 "Save" 儲存配置

---

## 📝 Jenkins Pipeline 說明

專案的 `Jenkinsfile` 包含以下階段：

### Pipeline 階段流程

```
Checkout → Backend Build → Backend Test → Backend Package
    ↓
Frontend Install Dependencies → Frontend Type Check → Frontend Build
    ↓
Archive Artifacts
```

### 各階段說明

| 階段 | 說明 | 執行指令 |
|------|------|----------|
| **Checkout** | 從 Git repository 檢出程式碼 | `checkout scm` |
| **Backend Build** | 編譯後端 Java 程式碼 | `mvn clean compile` |
| **Backend Test** | 執行後端單元測試和整合測試 | `mvn test` |
| **Backend Package** | 打包後端成 JAR 檔案 | `mvn package -DskipTests` |
| **Frontend Install Dependencies** | 安裝前端 npm 依賴套件 | `npm install` |
| **Frontend Type Check** | TypeScript 型別檢查 | `npm run type-check` |
| **Frontend Build** | 建置前端生產環境檔案 | `npm run build` |
| **Archive Artifacts** | 封存建置產物 | 封存 JAR 和 dist 目錄 |

### Post Actions（後續動作）

- **測試報告**：自動產生 JUnit 測試報告
- **程式碼覆蓋率**：產生 JaCoCo 覆蓋率報告（要求至少 50%）
- **清理工作空間**：建置完成後清理，節省磁碟空間

---

## 🎯 執行 Pipeline

### 手動執行
1. 進入專案頁面
2. 點擊左側 "Build Now"
3. 在 "Build History" 中查看建置進度

### 查看建置結果
1. 點擊建置編號（例如 #1）
2. 查看：
   - **Console Output**：完整的建置日誌
   - **Test Result**：測試報告
   - **Code Coverage**：程式碼覆蓋率報告
   - **Artifacts**：下載建置產物

---

## 🐛 常見問題

### Q1: Pipeline 失敗：找不到 Maven 或 NodeJS？
**A:** 確認在 "Global Tool Configuration" 中已正確配置工具名稱：
- JDK 名稱必須是 `JDK 21`
- Maven 名稱必須是 `Maven 3.9`
- NodeJS 名稱必須是 `NodeJS 20`

如果您的工具名稱不同，請修改 `Jenkinsfile` 中的 `tools` 區塊。

### Q2: 後端測試失敗？
**A:** 檢查：
1. JDK 版本是否為 Java 21
2. Maven 是否能正常下載依賴套件
3. 查看 Console Output 中的詳細錯誤訊息

### Q3: 前端建置失敗：Node 版本不符？
**A:** 專案要求 Node.js 版本 ^20.19.0 或 >=22.12.0，請確認：
1. Global Tool Configuration 中的 NodeJS 版本正確
2. 如果使用本地安裝的 Node.js，確認版本符合要求

### Q4: Windows 環境下指令錯誤？
**A:** `Jenkinsfile` 使用 `bat` 指令（適用於 Windows）。如果您的 Jenkins 運行在 Linux/Mac 上，請將所有 `bat` 改為 `sh`：
```groovy
// Windows
bat 'mvn clean compile'

// Linux/Mac
sh 'mvn clean compile'
```

### Q5: JaCoCo 覆蓋率報告無法顯示？
**A:** 確認：
1. JaCoCo Plugin 已安裝
2. 測試階段已成功執行
3. `backend/target/jacoco.exec` 檔案存在

### Q6: 想要新增部署階段？
**A:** 在 `Jenkinsfile` 的 `stages` 區塊中新增：
```groovy
stage('Deploy') {
    steps {
        echo 'Deploying application...'
        // 新增部署指令
    }
}
```

### Q7: 如何配置多分支 Pipeline？
**A:** 建立 "Multibranch Pipeline" 專案類型，Jenkins 會自動掃描所有分支並為每個包含 `Jenkinsfile` 的分支建立 Pipeline。

### Q8: 如何設定 Email 通知？
**A:**
1. 安裝 "Email Extension Plugin"
2. 在 `Jenkinsfile` 的 `post` 區塊新增：
```groovy
post {
    failure {
        emailext (
            subject: "Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
            body: "Check console output at ${env.BUILD_URL}",
            to: "your-email@example.com"
        )
    }
}
```

---

## 📊 建議的最佳實踐

### 1. 分支策略
- `main`/`master` 分支：生產環境程式碼，保護分支
- `develop` 分支：開發整合分支
- `feature/*` 分支：功能開發分支

### 2. 建置觸發
- 對 `main` 分支：使用 webhook 即時觸發
- 對 `develop` 分支：使用 webhook 或定時建置
- 對 `feature/*` 分支：手動觸發或 PR 觸發

### 3. 測試策略
- 每次 commit 都執行單元測試
- 保持程式碼覆蓋率 ≥ 50%
- 定期執行整合測試

### 4. Artifact 管理
- 保留最近 N 次建置的 artifacts（節省空間）
- 重要版本手動標記並永久保留

### 5. 安全性
- 使用 Jenkins Credentials 管理敏感資訊
- 不要在 Jenkinsfile 中寫入密碼或 token
- 定期更新 Jenkins 和 plugins

---

## 🔗 相關資源

- [Jenkins 官方文件](https://www.jenkins.io/doc/)
- [Pipeline 語法參考](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [JaCoCo Plugin 文件](https://plugins.jenkins.io/jacoco/)
- [專案測試指南](./TESTING.md)
- [專案部署指南](./DEPLOYMENT.md)

---

**最後更新：** 2025-01-07
**維護者：** Snake Keeper Team
