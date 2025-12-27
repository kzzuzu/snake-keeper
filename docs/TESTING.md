# 測試指南

## 專案測試架構

本專案使用以下測試框架和工具：

### 測試框架
- **JUnit 5**: 主要的測試框架
- **Mockito**: Mock框架，用於單元測試
- **Spring Boot Test**: Spring Boot測試支援
- **AssertJ**: 流暢的斷言庫
- **MockMvc**: 用於測試Web層
- **TestRestTemplate**: 用於整合測試

### 測試覆蓋率工具
- **JaCoCo**: 程式碼覆蓋率分析工具

## 測試類型

### 1. 單元測試 (Unit Tests)
使用 `@WebMvcTest` 進行Controller層的單元測試

範例: `HealthControllerTest.java`
- 只載入特定的Controller
- 使用MockMvc進行HTTP請求測試
- 快速且隔離

### 2. 整合測試 (Integration Tests)
使用 `@SpringBootTest` 進行完整的應用程式測試

範例: `SnakeKeeperApplicationTest.java`
- 載入完整的應用程式上下文
- 使用TestRestTemplate進行真實的HTTP請求
- 測試完整的請求-響應流程

## 測試配置

### application-test.yml
測試環境使用獨立的配置檔:
- 使用H2記憶體資料庫 (testdb)
- 關閉H2 Console
- 使用隨機端口 (避免衝突)
- 降低日誌級別

## 執行測試

### 執行所有測試
```bash
mvn test
```

### 執行特定測試類別
```bash
mvn test -Dtest=HealthControllerTest
```

### 執行測試並生成覆蓋率報告
```bash
mvn clean test
```

覆蓋率報告會生成在: `target/site/jacoco/index.html`

### 查看測試覆蓋率報告
在瀏覽器中打開:
```
target/site/jacoco/index.html
```

## 覆蓋率要求

專案設定了最低50%的程式碼覆蓋率要求。
如果覆蓋率低於50%，build會失敗。

可以在 `pom.xml` 中的JaCoCo配置調整這個閾值。

## 測試最佳實踐

1. **命名規範**
   - 測試類別: `{ClassName}Test.java`
   - 測試方法: `test{功能描述}()`

2. **測試結構 (AAA模式)**
   - Arrange: 準備測試數據
   - Act: 執行被測試的方法
   - Assert: 驗證結果

3. **使用適當的測試註解**
   - `@Test`: 標記測試方法
   - `@ActiveProfiles("test")`: 使用測試profile
   - `@WebMvcTest`: 用於Controller單元測試
   - `@SpringBootTest`: 用於整合測試

4. **保持測試獨立**
   - 每個測試應該獨立運行
   - 不依賴其他測試的執行順序
   - 使用 `@BeforeEach` 和 `@AfterEach` 進行設置和清理

## 在IDE中執行測試

### IntelliJ IDEA
- 右鍵點擊測試類別或方法
- 選擇 "Run 'TestName'"
- 或使用快捷鍵: Ctrl+Shift+F10 (Windows/Linux) 或 Cmd+Shift+R (Mac)

### Eclipse
- 右鍵點擊測試類別
- 選擇 "Run As" > "JUnit Test"

## 持續整合 (CI/CD)

在CI/CD pipeline中，建議執行:
```bash
mvn clean verify
```

這會執行測試並生成覆蓋率報告，確保程式碼品質。
