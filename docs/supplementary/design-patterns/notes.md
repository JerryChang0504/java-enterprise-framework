# 設計模式

> 原始講義：https://hackmd.io/E4VSXwH_T-64ThMQVO7M0g

## 學習目標

- 理解設計模式的分類與用途
- 能實作 Singleton 與 Prototype 兩種創建型模式

## 課堂重點

- 設計模式由「四人幫（Gang of Four）」於 1994 年提出（《Design Patterns: Elements of Reusable Object-Oriented Software》），是針對常見設計問題的典型可重用解法，而非具體程式碼
- 三大分類：創建型（Creational）、結構型（Structural）、行為型（Behavioral）；本篇聚焦創建型中的 Singleton 與 Prototype
- Singleton（單例模式）：保證一個類別只有一個實例，並提供全域存取點
  - 實作步驟：建構子設為 private，外部無法直接 `new`；用 private static 欄位保存唯一實例；提供 public static 的 `getInstance()`，第一次呼叫才建立實例，之後都回傳同一個
- Prototype（原型模式）：讓你複製既有物件，而不需綁定其具體類別
  - 角色：Prototype 介面（宣告 `clone` 方法）、具體原型（實作複製邏輯，需處理關聯物件與遞迴依賴）、Client（呼叫任何實作該介面的物件做複製）
  - 範例以 `Shape` 基底類別搭配 `Rectangle`、`Circle` 子類別，用複製建構子與 `equals` 驗證複製結果與原物件一致

## 常見問題

- Singleton 在多執行緒環境要注意 `getInstance()` 的執行緒安全，常見作法是加鎖或使用靜態內部類別延遲初始化
