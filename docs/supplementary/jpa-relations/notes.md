# Spring Data JPA 關聯資料

> 原始講義：https://hackmd.io/zS8Vz1WeQSyoDfLqx8PJ7g

## 學習目標

- 理解 JPA 關聯設計的意義與常見效能陷阱
- 熟悉一對一、一對多、多對多關聯的標註方式

## 課堂重點

- 關聯描述的是「物件如何一起被載入與查詢」，而非單純的資料庫外鍵；目的是簡化資料存取、減少手寫 JOIN SQL；不過在中大型專案裡實務上較少直接使用，反而常出現在面試題目中
- 常見陷阱：
  - N+1 查詢：例如載入多筆訂單及其使用者資料，可能變成一次查訂單 + 每筆各一次查使用者
  - 雙向關聯容易在 JSON 序列化或 `toString()` 時造成無窮遞迴（`StackOverflowError`）
  - 自動產生的 SQL 偏向包含所有欄位，較難針對效能微調
- 範例資料表：`store`、`store_profile`、`inventory`、`book`，`inventory` 作為店家與書籍之間的中介表並記錄數量
- 一對多／多對一（Store／Book ↔ Inventory）：一家店可有多筆庫存、一本書可能出現在多家店的庫存中；`@JoinColumn` 標示持有外鍵的一方，`mappedBy` 標示對應的另一端
- 一對一（Store ↔ StoreProfile）：一家店對應一筆詳細資料；`STORE` 不持有外鍵，是反向且唯讀的關聯；`insertable = false`、`updatable = false` 告知 JPA 不要寫入該欄位，真正維護點在 Profile 表的 `store_id`
- 多對多（Store ↔ Book）：範例改用中介 Entity（Inventory）表示，因為關聯本身帶有額外資料（如數量）時，拆成兩個一對多更容易擴充；若關聯本身沒有額外欄位，才適合直接用 `@ManyToMany` + `@JoinTable`（如 Product–Category 範例）

## 常見問題

- 與 `docs/unit-07-db-access/jpa-relations.md` 同源，此篇放在補充教材中作為獨立參考
