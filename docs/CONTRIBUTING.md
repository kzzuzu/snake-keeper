# Snake Keeper 開發規範

## 📝 Git 提交規範

### 提交訊息格式

**必須遵循 Conventional Commits 格式：**

```
type(scope): subject

body
```

### 格式說明

**type（必填）**
- `feat`: 新功能
- `fix`: 修復 bug
- `docs`: 文件更新
- `style`: 程式碼格式調整（不影響功能）
- `refactor`: 重構（不是新功能也不是 bug 修復）
- `test`: 測試相關
- `chore`: 雜項（如更新依賴、設定檔）
- `build`: 建置系統或外部依賴相關

**scope（必填）**
- 影響的範圍，例如：`app`, `api`, `ui`, `config`, `deploy`, `git`, `guide`

**subject（必填）**
- 簡短描述（建議 50 字以內）
- 使用中文
- 不用句號結尾

**body（必填）**
- 詳細說明做了什麼
- 使用列表格式（`-` 開頭）
- 每個項目說明一個具體變更
- 使用中文

### ✅ 提交範例

**好的範例：**

```
feat(app): 新增使用者認證功能

- 實作 JWT token 驗證機制
- 新增登入/登出 API 端點
- 更新 Spring Security 配置
- 新增使用者 Session 管理
```

```
docs(guide): 新增日誌指南文件

- 說明日誌配置方式
- 文件日誌層級設定
- 提供日誌查看和除錯方法
```

```
build(deploy): 新增部署指南和 Windows 打包腳本

- 新增 DEPLOYMENT.md 簡潔部署指南
- 建立 build-windows-installer.bat 自動打包腳本
- 使用 jpackage 建立包含 JRE 的應用程式映像
- 提供完整的打包和交付流程說明
```

**❌ 不好的範例：**

```
更新程式碼
```
❌ 缺少 type 和 scope，沒有 body

```
feat: 新增功能
```
❌ 缺少 scope 和 body

```
feat(app): update code

- update files
- fix bugs
```
❌ 使用英文（應該用中文）

## 🔄 提交流程

### 1. 審閱變更

提交前先檢查變更內容：

```bash
git status
git diff
```

### 2. 分批提交

**不要一次提交所有變更**，應該按邏輯分組：

- ✅ 一個提交只做一件事
- ✅ 相關的變更放在同一個提交
- ✅ 不相關的變更分開提交

**範例：**
```bash
# 第一次提交：應用程式功能
git add src/
git commit -m "..."

# 第二次提交：文件更新
git add docs/
git commit -m "..."

# 第三次提交：建置工具
git add build-windows-installer.bat
git commit -m "..."
```

### 3. 提交前確認

```bash
# 查看暫存的檔案
git status

# 確認提交內容
git diff --staged
```

## 🤖 AI 協助版控流程

**重要：當使用 AI 助手協助版控時，必須遵循以下流程**

### 禁止事項

❌ **AI 不得直接執行 `git commit`**
- AI 必須等待使用者明確確認後才能提交
- 未經審閱的提交可能包含錯誤或不符合規範的內容

### 正確流程

AI 協助版控時必須按照以下步驟：

#### 步驟 1：規劃提交策略
```
1. 分析所有變更
2. 按邏輯分組規劃提交批次
3. 向使用者說明提交計畫
```

#### 步驟 2：逐批審閱（針對每一批變更）
```bash
# 1. 暫存該批次的變更
git add [檔案]

# 2. 顯示變更內容供審閱
git diff --staged

# 3. 展示提交訊息草稿
# （包含 type、scope、subject、body）
# 注意：不需要添加 AI 輔助標記，遵循標準 Conventional Commits 格式即可
```

#### 步驟 3：等待確認
```
- 等待使用者審閱變更內容
- 等待使用者審閱提交訊息
- 等待使用者明確說「確認」或「提交」
```

#### 步驟 4：執行提交（僅在使用者確認後）
```bash
# 只有在使用者明確確認後才執行
# 提交訊息使用標準 Conventional Commits 格式，不添加 AI 輔助標記
git commit -m "type(scope): subject

- body item 1
- body item 2"
```

#### 步驟 5：重複步驟 2-4
```
繼續處理下一批變更，直到所有變更都已提交
```

### 範例對話

**❌ 錯誤示範：**
```
使用者：協助我進行版控
AI：（直接執行 git commit，未經審閱）
```

**✅ 正確示範：**
```
使用者：協助我進行版控
AI：我建議分成 3 批提交：
    1. .gitignore 更新
    2. 專案結構調整
    3. 新增前端專案

    讓我先準備第一批，請審閱：
    [顯示 git diff --staged]
    [展示提交訊息草稿]

使用者：確認
AI：（執行 git commit）
    已完成第一批提交。

    現在準備第二批，請審閱：
    [顯示下一批的 diff 和訊息]
```

## 📁 專案結構規範

```
snake-keeper/
├── src/                        # 原始碼
│   ├── main/
│   └── test/
├── docs/                       # 文件
│   ├── DEPLOYMENT.md          # 部署指南
│   ├── CONFIGURATION.md       # 配置說明
│   ├── TESTING.md            # 測試說明
│   ├── CONTRIBUTING.md       # 開發規範（本檔案）
│   └── requirements/         # 專案規劃文件
├── build-windows-installer.bat # 打包腳本
├── pom.xml                    # Maven 配置
└── README.md                  # 專案說明
```

## 🚫 不要提交的檔案

以下檔案/目錄已在 `.gitignore` 中，請勿提交：

- `/target/` - Maven 建置產物
- `/installer-output/` - jpackage 打包產物
- `/jpackage-input/` - 打包暫存目錄
- `*.log` - 日誌檔案
- `data/` - 資料庫檔案
- `.env` - 環境變數（敏感資訊）

## 📚 文件撰寫規範

### Markdown 格式

- 使用中文撰寫
- 標題使用 `#` 階層
- 程式碼區塊指定語言：` ```java ` 或 ` ```bash `
- 列表使用 `-` 或數字
- 適當使用 emoji 增加可讀性（但不要過度）

### 文件類型

- **README.md** - 專案概述、快速開始
- **DEPLOYMENT.md** - 部署和交付指南
- **CONFIGURATION.md** - 配置說明
- **TESTING.md** - 測試說明
- **CONTRIBUTING.md** - 開發規範（本檔案）

## 🔧 開發工具建議

### IDE

- IntelliJ IDEA（推薦）
- VS Code + Extension Pack for Java

### Git

- 設定使用者資訊：
  ```bash
  git config --global user.name "你的名字"
  git config --global user.email "your.email@example.com"
  ```

- 設定預設編輯器：
  ```bash
  git config --global core.editor "code --wait"
  ```

## 🐛 發現問題時

1. 先在本地確認問題可重現
2. 查看日誌檔案：`logs/snake-keeper-error.log`
3. 如果是 bug，建立 issue 說明：
   - 問題描述
   - 重現步驟
   - 預期行為
   - 實際行為
   - 環境資訊

## 🎯 Code Review 重點

- ✅ 程式碼邏輯正確
- ✅ 沒有安全漏洞
- ✅ 遵循專案結構
- ✅ 提交訊息符合規範
- ✅ 沒有提交不該提交的檔案

---

**最後更新：** 2025-12-28
**維護者：** Snake Keeper Team
