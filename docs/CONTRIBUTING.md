# Snake Keeper 開發規範

## 專案結構

```
snake-keeper/
├── backend/                        # Spring Boot 後端
│   ├── pom.xml                     # Maven 配置
│   ├── .env / .env.example         # 環境變數（不進版控）
│   └── src/
│       ├── main/
│       │   ├── java/com/snakekeeper/
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-dev.yml
│       │       ├── application-prod.yml
│       │       └── logback-spring.xml
│       └── test/
├── frontend/                       # Vue 3 前端
│   ├── package.json
│   ├── nginx.conf                  # 前端容器內的 nginx 設定
│   └── src/
├── docker/                         # Dockerfile 與初始化腳本
│   ├── backend.Dockerfile
│   ├── frontend.Dockerfile
│   ├── jenkins.Dockerfile
│   └── mysql/init.sql
├── nginx/                          # 反向代理設定
│   └── nginx.conf
├── docs/                           # 文件
├── docker-compose.yml              # 主要的容器編排
├── docker-compose.jenkins.yml      # Jenkins CI 容器編排
├── Jenkinsfile                     # CI Pipeline 定義
└── README.md
```

## 開發工具

- **IDE**: IntelliJ IDEA（推薦）或 VS Code + Extension Pack for Java
- **Java**: JDK 21
- **Node.js**: 20.x 或 22.x

## Git 提交規範

### Conventional Commits 格式

```
type(scope): subject

- body item 1
- body item 2
```

**type（必填）：**

| type | 說明 |
|------|------|
| `feat` | 新功能 |
| `fix` | 修復 bug |
| `docs` | 文件更新 |
| `style` | 程式碼格式調整（不影響功能） |
| `refactor` | 重構 |
| `test` | 測試相關 |
| `chore` | 雜項（更新依賴、設定檔） |
| `build` | 建置系統或外部依賴相關 |

**scope（必填）：** 影響範圍，例如 `app`、`api`、`ui`、`config`、`deploy`、`ci`

**subject（必填）：** 簡短描述，使用中文，50 字以內，不用句號結尾

**body（必填）：** 使用列表格式（`-` 開頭），每項說明一個具體變更

### 提交範例

```
feat(api): 新增使用者認證功能

- 實作 JWT token 驗證機制
- 新增登入/登出 API 端點
- 更新 Spring Security 配置
```

```
fix(ui): 修正蛇隻列表分頁顯示錯誤

- 修正頁碼計算邏輯
- 修正空資料時的顯示問題
```

### 提交原則

- 一個提交只做一件事
- 相關的變更放在同一個提交
- 不相關的變更分開提交

## 不要提交的檔案

以下已在 `.gitignore` 中：

| 路徑 | 說明 |
|------|------|
| `backend/target/` | Maven 建置產物 |
| `frontend/node_modules/` | npm 依賴 |
| `frontend/dist/` | 前端建置產物 |
| `installer-output/` | jpackage 打包產物 |
| `logs/` | 日誌檔案 |
| `*.db` / `data/` | 資料庫檔案 |
| `.env` | 環境變數（機敏資訊） |
| `.idea/` | IDE 設定 |
| `.claude/` | Claude Code 設定 |

## AI 協助版控流程

當使用 AI 助手協助版控時：

1. **AI 不得直接 commit** — 必須等使用者明確確認
2. **分批提交** — AI 先分析所有變更，按邏輯分組規劃提交批次
3. **逐批審閱** — 每一批先 `git add` + `git diff --staged`，展示提交訊息草稿
4. **等待確認** — 使用者說「確認」或「提交」後才執行 `git commit`

## 測試

### 測試框架

| 工具 | 用途 |
|------|------|
| JUnit 5 | 測試框架 |
| Mockito | Mock 框架 |
| Spring Boot Test | Spring 測試支援 |
| AssertJ | 流暢斷言 |
| MockMvc | Web 層測試 |
| TestRestTemplate | 整合測試 |
| JaCoCo | 程式碼覆蓋率 |

### 測試類型

- **單元測試**：使用 `@WebMvcTest` 測試 Controller 層，只載入特定 Controller，快速且隔離
- **整合測試**：使用 `@SpringBootTest` 載入完整應用程式上下文，透過 TestRestTemplate 進行真實 HTTP 請求測試

### 執行測試

```bash
cd backend
mvn test                              # 執行所有測試
mvn test -Dtest=HealthControllerTest  # 執行特定測試類別
mvn clean test                        # 執行測試並生成覆蓋率報告
```

覆蓋率報告：`backend/target/site/jacoco/index.html`

專案設定最低 **50%** 的程式碼覆蓋率，低於此閾值 build 會失敗。可在 `pom.xml` 的 JaCoCo 配置中調整。

### 測試規範

- **命名**：測試類別 `{ClassName}Test.java`，測試方法 `test{功能描述}()`
- **結構**：遵循 AAA 模式（Arrange → Act → Assert）
- **獨立性**：每個測試應獨立運行，不依賴其他測試的執行順序
- **常用註解**：`@Test`、`@ActiveProfiles("test")`、`@WebMvcTest`、`@SpringBootTest`

## 發現問題時

1. 在本地確認問題可重現
2. 查看日誌：`logs/snake-keeper.log` 或 `logs/snake-keeper-error.log`
3. 建立 issue，包含：問題描述、重現步驟、預期行為、實際行為、環境資訊

## Code Review 重點

- 程式碼邏輯正確
- 沒有安全漏洞
- 遵循專案結構
- 提交訊息符合規範
- 沒有提交不該提交的檔案
