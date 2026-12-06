# EC

> 原始講義：https://hackmd.io/@Guybrush/H1QLEIUeel

## 學習目標

- 熟悉一個簡易電商（ECommerce）資料庫 Schema 的設計方式
- 能以此 Schema 為基礎練習多表關聯查詢

## 課堂重點

- Schema 設計：以 `user`、`product`、`orders`、`order_item` 四張表模擬基本電商情境（使用者、商品、訂單、訂單明細）
- 關聯：`orders.user_id` 把訂單連結到使用者；`order_item` 透過 `order_id`、`product_id` 分別連結訂單與商品
- 主鍵：各表皆使用 `bigint` 自動遞增的 `id` 作為主鍵
- 金額欄位：`orders` 與 `order_item` 使用 `decimal(16,2)` 儲存金額；`product` 則用 `decimal(10,0)`，只能儲存整數金額
- 庫存與上架狀態：`product.quantity` 記錄庫存量，`product.online` 作為是否上架的旗標
- 編碼：使用 `utf8mb4`（搭配 `utf8mb4_0900_ai_ci`）以支援中文商品名稱與描述
- 範例資料：提供一筆使用者與十五筆商品的 INSERT 語句，方便直接匯入測試
- 安全性提醒：範例 `user` 表的密碼欄位是 `varchar(45)`，且範例資料直接存明碼（如 `'1234'`），正式系統應改存加鹽雜湊後的密碼
- 限制：此 Schema 未定義外鍵約束，若要確保參照完整性，需要額外在資料庫層或應用層補上

## 常見問題

- 這份 Schema 僅供練習用，正式專案應補上外鍵約束與密碼雜湊機制後再使用
