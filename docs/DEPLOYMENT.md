# Snake Keeper 部署指南

## 🚀 快速開始（給朋友）

**收到程式後：**
1. 解壓縮 `SnakeKeeper.zip`
2. 雙擊 `SnakeKeeper.exe`
3. 開啟瀏覽器前往 http://localhost:8080/api/health
4. 看到 `{"status":"UP"}` 表示成功啟動

**不需要安裝 Java** - 程式已包含所有必要元件

---

## 📦 打包步驟（開發者）

### 1. 執行打包腳本

```bash
build-windows-installer.bat
```

這會：
- 編譯並打包 JAR 檔案
- 建立包含 JRE 的應用程式資料夾
- 輸出到 `installer-output/SnakeKeeper/`

### 2. 壓縮交付

```bash
# 壓縮整個資料夾
installer-output/SnakeKeeper/ → SnakeKeeper.zip
```

**打包產出：**
```
SnakeKeeper/  (約 200 MB)
├── SnakeKeeper.exe          # 主程式
├── app/                     # 應用程式檔案
│   ├── snake-keeper-1.0.0.jar
│   └── data/                # 資料庫（執行後產生）
└── runtime/                 # Java 執行環境
```

---

## 💾 資料儲存

**位置：** `SnakeKeeper/app/data/snakekeeper_prod.mv.db`

**重要：**
- ✅ 定期備份 `data` 資料夾
- ✅ 換電腦時複製整個 `SnakeKeeper` 資料夾
- ❌ 不要手動編輯資料庫檔案

---

## 🔧 常見問題

### Q: 雙擊後沒反應？
**A:** 檢查防毒軟體是否阻擋，允許執行即可

### Q: 瀏覽器無法連線？
**A:** 確認 SnakeKeeper.exe 還在執行中（會有命令提示字元視窗）

### Q: 如何停止程式？
**A:** 關閉命令提示字元視窗，或按 Ctrl+C

### Q: 可以移動資料夾嗎？
**A:** 可以！整個 `SnakeKeeper` 資料夾可以移動到任何位置

### Q: 如何備份資料？
**A:** 複製 `SnakeKeeper/app/data` 資料夾並壓縮保存

### Q: 換電腦怎麼辦？
**A:** 複製整個 `SnakeKeeper` 資料夾到新電腦即可使用

### Q: 看到 404 錯誤？
**A:** 正常！根路徑 `/` 沒有頁面，請訪問 `/api/health` 確認運作

### Q: 如何開機自動啟動？
**A:**
1. 按 `Win + R`，輸入 `shell:startup`
2. 對 `SnakeKeeper.exe` 按右鍵 → 建立捷徑
3. 將捷徑放到開啟的啟動資料夾

---

## ☁️ 雲端部署（選用）

如果需要隨時隨地訪問，可以考慮部署到雲端：

### 免費方案：Render
- ✅ 完全免費
- ⚠️ 閒置 15 分鐘會休眠，下次訪問需等待 30 秒

### 付費方案：Railway
- 💰 $5/月
- ✅ 不會休眠，穩定快速

**何時考慮雲端：**
- 需要在多台電腦使用
- 需要遠端訪問
- 需要與他人共享

**本地部署優勢：**
- 資料更安全（在自己電腦）
- 完全免費
- 不需要網路
- 無流量限制

---

## 📋 系統需求

**作業系統：** Windows 10/11 (64 位元)
**記憶體：** 建議 512MB 以上
**硬碟空間：** 應用程式 200MB + 資料庫空間
**網路：** 不需要（純本機運行）
**Java：** 不需要（已包含）

---

## 🔄 更新版本

**給朋友新版本：**
1. 重新執行 `build-windows-installer.bat`
2. 提供新的 `SnakeKeeper.zip`
3. 朋友解壓後覆蓋舊版本
4. **重要：** 提醒朋友先備份 `data` 資料夾

**保留資料的更新方式：**
1. 備份舊版本的 `SnakeKeeper/app/data` 資料夾
2. 安裝新版本
3. 將 `data` 資料夾複製回新版本的 `app/` 目錄

---

## 🛡️ 安全建議

- 🔒 應用程式只監聽 localhost (127.0.0.1)，外部無法訪問
- 💾 每週備份 `data` 資料夾
- 🔐 如需額外安全，可以加密備份檔案
- 📡 不需要開放防火牆 port

---

## 🔗 相關資源

- Java 下載（如需）：https://adoptium.net/
- 專案 GitHub：（您的 repo 連結）
- 問題回報：聯絡開發者

---

**最後更新：** 2025-12-27
**版本：** 1.0.0
