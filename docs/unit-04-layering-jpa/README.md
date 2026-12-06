# 04. 專案分層結構

> 原始講義：https://hackmd.io/J05JN-akQ3iRRix2ugCCeQ

## 學習目標

- 理解 Controller／Service／Repository 三層各自的職責
- 認識 ORM 與 JPA 的角色與差異

## 課堂重點

- 分層架構（Controller／Service／Repository）讓職責分離，程式更易組織、維護與重用
- Controller（表現層）：接收並回應前端請求，做基本輸入檢查，呼叫 Service，回傳畫面或 JSON；不應包含商業邏輯或資料庫存取，只負責流程控制
- Service（商業邏輯層）：專案的核心，處理商業規則、運算與流程，整合資料庫資料、呼叫外部 API、管理交易（如 `@Transactional`）；不應依賴 HttpRequest／HttpSession 等前端概念
- Repository（DAO，資料存取層）：負責所有資料存取（連線與 CRUD），不應包含商業邏輯或前端資料格式化
- ORM（物件關聯對應）：把 Java 物件對應到資料庫表格，讓開發者用物件操作取代手寫 SQL，介於商業邏輯與資料庫之間；相較傳統 JDBC（需手動管理連線、SQL、參數與結果對應，繁瑣且易出錯），Hibernate 是常見的 ORM 框架範例
- JPA（Java Persistence API）：是一套「規範」而非框架本身，定義 Entity、EntityManager、JPQL 等標準概念；Hibernate 則是 JPA 的其中一種實作

## 常見問題

- 子主題「資料庫連線 與 Spring Data JPA」請見同資料夾內 `db-connection-and-jpa.md`

## 範例對應

`examples/unit-04-layering-jpa` 除了原本的 REST API（`/products`），也加了
一組瀏覽器可直接操作的 JSP 畫面（`/web/products`），兩者共用同一個
`ProductService`，可以對照「同一份商業邏輯，Controller 回傳 JSON 或回傳
畫面都行」這個分層設計的重點。

`Product` Entity 已改用 Lombok（`@Getter` + `@NoArgsConstructor`）撰寫，詳見 `docs/unit-03b-lombok/README.md`。
