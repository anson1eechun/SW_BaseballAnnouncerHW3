# 棒球速記系統 V2 - 專案摘要

## 📋 專案資訊
- **專案名稱**: 棒球速記播報系統 V2
- **學生**: 李鈞盛
- **課程**: 軟體測試
- **完成日期**: 2025-11-24

## 🎯 V2 版本目標達成清單

### ✅ 必要功能 (100% 完成)
1. **雙殺與三殺支援** - 完成
   - 支援 `6-4-3` 雙殺格式
   - 支援 `6-4-3-2` 三殺格式
   - 正確計算出局數

2. **特殊得分標記** - 完成
   - 支援 `nR` 格式 (例: 1B 2R)
   - 驗證得分合理性
   - 異常偵測機制

3. **上下半場播報** - 完成
   - 客隊 (道奇) 上半場
   - 主隊 (藍鳥) 下半場
   - 獨立打者順序管理

4. **九局完整比賽** - 完成
   - 支援 9 局播報
   - 打者延續性
   - 累計得分
   - 勝負判定

5. **異常偵測** - 完成
   - 不合理得分偵測
   - 壘上人數驗證
   - 詳細錯誤訊息
   - Log 記錄

6. **參數化測試** - 完成
   - @CsvSource
   - @MethodSource
   - @CsvFileSource

## 📊 技術規格

### 開發環境
- **IDE**: IntelliJ IDEA
- **語言**: Java 17
- **建置工具**: Maven 3.8.7
- **測試框架**: JUnit 5.10.0
- **日誌框架**: Log4j2 2.20.0

### 專案結構
```
baseball-v2/
├── src/main/java/baseball/        # 主程式
│   ├── PlayByPlayAnnouncer.java   # 核心播報類別
│   ├── InningSummary.java         # 單局統計
│   ├── InvalidScoringException.java
│   ├── InningEndedException.java
│   ├── InvalidRunCountException.java
│   └── Main.java                  # 主程式範例
├── src/test/java/baseball/        # 測試程式
│   ├── PlayByPlayAnnouncerTest.java
│   └── PlayByPlayAnnouncerCsvTest.java
├── src/test/resources/            # 測試資料
│   └── test-runs.csv
├── pom.xml                        # Maven 配置
├── README.md                      # 專案說明
├── 快速入門指南.md                # 快速入門
└── 測試報告.md                    # 測試報告
```

## 🧪 測試統計

### 測試案例數量
- **extractRuns() 測試**: 12 個案例
- **getInningSummary() 測試**: 8 個案例
- **例外處理測試**: 3 個案例
- **雙殺測試**: 1 個案例
- **參數化測試**: 28 個案例
- **總計**: 52 個測試案例

### 測試覆蓋率
- **方法覆蓋率**: 88%
- **行覆蓋率**: 83%
- **分支覆蓋率**: 75%
- **測試通過率**: 100%

## 🔧 核心功能實作

### 1. 可測試性設計
```java
// V1: 不可測試的方法
public static void announceInning(String[] events) {
    // 直接輸出，無法測試
}

// V2: 可測試的方法
public static InningSummary getInningSummary(String[] events, ...) {
    // 回傳物件，可進行斷言測試
}
```

### 2. 例外處理架構
```
InvalidScoringException      - 速記格式錯誤
InningEndedException         - 局數已結束
InvalidRunCountException     - 得分數字不合理
```

### 3. 日誌系統
- Console Appender: 即時輸出
- RollingFile Appender: 檔案記錄
- 自動輪替: 10MB/檔案，最多保留 10 個

## 📈 V1 vs V2 比較

| 項目 | V1 | V2 | 改進 |
|-----|----|----|-----|
| 基本速記 | ✅ | ✅ | - |
| 例外處理 | 部分 | 完整 | +3 例外類別 |
| 日誌記錄 | 簡單 | Log4j2 | 專業級 |
| 單元測試 | 基本 | 完整 | +40 測試案例 |
| 雙殺/三殺 | ❌ | ✅ | NEW |
| 得分驗證 | ❌ | ✅ | NEW |
| 九局比賽 | ❌ | ✅ | NEW |
| 參數化測試 | 部分 | 完整 | CSV 檔案支援 |
| 可測試性 | 低 | 高 | 模組化設計 |

## 🎓 學習重點

### 軟體測試
1. ✅ JUnit 5 測試框架
2. ✅ 參數化測試 (@CsvSource, @MethodSource, @CsvFileSource)
3. ✅ 例外測試 (assertThrows)
4. ✅ 測試覆蓋率分析
5. ✅ 邊界條件測試

### 軟體設計
1. ✅ 單一職責原則 (SRP)
2. ✅ 可測試性設計
3. ✅ 例外處理架構
4. ✅ 不可變設計 (final)
5. ✅ Maven 專案管理

### 軟體品質
1. ✅ Log4j2 日誌系統
2. ✅ 完整的 Javadoc
3. ✅ 程式碼規範
4. ✅ 錯誤處理機制
5. ✅ 文件撰寫

## 🚀 如何使用

### 快速開始
```bash
# 1. 在 IntelliJ IDEA 開啟專案
File → Open → 選擇 baseball-v2

# 2. 等待 Maven 同步完成

# 3. 執行主程式
右鍵 Main.java → Run

# 4. 執行測試
右鍵 test 資料夾 → Run All Tests
```

### 主要 API
```java
// 1. 單局統計
InningSummary summary = PlayByPlayAnnouncer.getInningSummary(
    events, battersList, startIndex
);

// 2. 顯示摘要
PlayByPlayAnnouncer.show(summary);

// 3. 完整比賽
PlayByPlayAnnouncer.announceFullGame(
    awayInnings, homeInnings
);

// 4. 提取得分
int runs = PlayByPlayAnnouncer.extractRuns("2B 1R");
```

## 📝 速記規格

### 基本事件
- `K`: 三振
- `BB`: 保送
- `1B/2B/3B/HR`: 安打
- `F[N]`: 高飛接殺
- `[N1]-[N2]`: 滾地出局
- `[N1]-[N2]-[N3]`: 雙殺
- `[N1]-[N2]-[N3]-[N4]`: 三殺

### 得分標記
- `事件 nR`: 標記得分數 (例: 1B 2R)
- 系統會驗證得分是否合理

## ⚠️ 注意事項

1. **網路問題**: 如果 Maven 無法下載依賴，請檢查網路或設定代理
2. **編碼問題**: 確保 IDE 設定為 UTF-8
3. **Java 版本**: 需要 JDK 17 或以上
4. **日誌檔案**: `baseball.log` 會記錄所有錯誤

## 📚 相關文件

1. **README.md** - 完整專案說明
2. **快速入門指南.md** - IntelliJ IDEA 使用說明
3. **測試報告.md** - 詳細測試報告
4. **pom.xml** - Maven 依賴配置

