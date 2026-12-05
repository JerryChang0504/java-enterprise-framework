# Spring Data JPA

> 原始講義：https://hackmd.io/hjCKjvYaTzW51TOmuXP5pw

## 學習目標

- 熟悉 Spring Data JPA 的連線設定、Entity 標註與 Repository 寫法
- 能運用衍生查詢、`@Query`、排序與分頁完成常見查詢需求

## 課堂重點

- 依賴：`spring-boot-starter-data-jpa` + 對應資料庫驅動（H2／MySQL／Oracle）；連線資訊（URL、驅動類別、帳密）設定好後，Spring Boot 會自動配置 DataSource
- `ddl-auto`（none／validate／update／create）控制 schema 行為，正式專案建議手動管理 schema；`schema.sql`／`data.sql` 可用來建表與塞初始資料，H2 搭配 JPA 需加 `defer-datasource-initialization`
- Entity 需要 public 無參數建構子，常用 `@Entity`、`@Table`、`@Id`、`@Column`、`@Transient`、`@GeneratedValue`
- 比起傳統「DAO 介面 + DaoImpl 實作」的寫法，Spring Data JPA 只需宣告繼承 `JpaRepository<T, ID>` 的介面，Spring 會在執行期自動產生實作，並提供 `findAll`、`findById`、`save`、`deleteById` 等方法
- 衍生查詢依方法名稱自動產生，如 `findBy...`、`Like`、`Containing`、`Between`、`And`／`Or`、`OrderBy`；建議方法名稱不要超過三個條件，過長時改用 `@Query`
- `@Query` 可寫 JPQL 或原生 SQL；修改語句需加 `@Modifying` 並妥善處理交易
- 排序用 `Sort`，分頁用 `Pageable`／`PageRequest`，取得的 `Page` 物件含內容、頁碼、頁大小、總筆數等資訊，也能直接從請求參數（page／size／sort）綁定

## 常見問題

- JPA 分頁需資料庫支援，Oracle 需 11g 以上版本；本篇內容與 `unit-04-layering-jpa/db-connection-and-jpa.md` 同源，角度稍有不同，可互相參照
