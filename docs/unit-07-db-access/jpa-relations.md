# JPA 關聯

> 原始講義：https://hackmd.io/zS8Vz1WeQSyoDfLqx8PJ7g

## 學習目標

- 理解 JPA 關聯標註（一對一／一對多／多對多）的用法與限制
- 認識常見的效能與序列化陷阱

## 課堂重點

- JPA 關聯描述的是「物件如何被一起載入與查詢」，而不是資料庫外鍵本身；主要目的是簡化資料存取、減少手寫 JOIN SQL，但在中大型專案中其實不常直接使用（面試常被問到）
- 常見陷阱：
  - N+1 查詢：例如載入 10 筆訂單及其使用者，可能觸發 1 次訂單查詢 + 每筆訂單各 1 次使用者查詢
  - 雙向關聯在 JSON 序列化或 `toString()` 時可能造成無窮遞迴，導致 `StackOverflowError`
  - 自動產生的 SQL 往往包含所有欄位，不易針對效能微調
- 範例資料表：`store`、`store_profile`、`inventory`、`book`，其中 `inventory` 是店家與書籍的中介表，記錄庫存數量
- 一對多／多對一（Store／Book ↔ Inventory）：一家店可有多筆庫存，一本書也可能出現在多家店的庫存中；`@JoinColumn` 標示持有外鍵的一方，`mappedBy` 標示對應的另一端（非擁有方）
- 一對一（Store ↔ StoreProfile）：一家店恰好對應一份詳細資料；`STORE` 本身不持有外鍵，這是反向、唯讀的關聯；`insertable = false`、`updatable = false` 告知 JPA 不要寫入該欄位，因為真正維護的地方是 Profile 表的 `store_id`
- 多對多（Store ↔ Book）：概念上是多對多，但範例改用中介 Entity（Inventory）表示，原因是當關聯本身需要攜帶額外資料（如數量）時，拆成兩個一對多關係更容易擴充；若關聯本身沒有額外欄位，則可用 `@ManyToMany` + `@JoinTable`（如 Product–Category 範例）

## 常見問題

- 與 `docs/supplementary/jpa-relations/README.md` 同源，本篇聚焦在 unit-07 資料存取技術的脈絡下介紹
