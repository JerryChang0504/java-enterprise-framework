# 資料庫連線與 Spring Data JPA

> 原始講義：https://hackmd.io/hjCKjvYaTzW51TOmuXP5pw

## 學習目標

- 能設定 Spring Boot 的資料庫連線
- 熟悉 Entity 標註與 Repository 介面的寫法
- 能使用衍生查詢、`@Query`、排序與分頁

## 課堂重點

- Spring Data JPA 簡化了資料存取層，大幅減少手寫資料庫程式碼
- 依賴：加入 `spring-boot-starter-data-jpa`，再加上對應資料庫（H2／MySQL／Oracle）的驅動
- 連線設定：在 properties／yml 設定 URL、驅動類別、帳密，Spring Boot 會自動配置 DataSource
- Schema 初始化：`spring.jpa.hibernate.ddl-auto` 控制 schema 行為（none／validate／update／create），正式專案通常建議手動管理；`schema.sql` 建表、`data.sql` 塞初始資料（H2 搭配 JPA 需設定 `defer-datasource-initialization`，MySQL 在 Boot 2.5+ 需設定 `spring.sql.init.mode`）
- Entity：對應資料表的 Java 類別，需要 public 無參數建構子；常用註解 `@Entity`、`@Table`、`@Id`、`@Column`、`@Transient`、`@GeneratedValue`（依資料庫支援不同策略）
- 傳統做法要自己寫 DAO 介面＋實作類別；Spring Data JPA 只需宣告繼承 `JpaRepository` 的介面，Spring 會在執行期自動產生實作，並提供 `findAll`、`findById`、`save`、`deleteById` 等 CRUD 方法
- 衍生查詢：依方法名稱自動產生查詢，如 `findBy...`、`Like`、`Containing`、`StartingWith`、`EndingWith`、比較運算、`Between`、`And`／`Or`、`OrderBy`；日期區間查詢要留意若欄位含時間，結束時間需設到 23:59:59；方法名稱建議盡量簡短（條件數最好不超過三個）
- `@Query`：可寫 JPQL（以 Entity 為主）或原生 SQL（以資料表為主），搭配位置或具名參數；修改語句需加 `@Modifying` 並妥善管理交易；批次刪除走查詢方法效能可能較差，常改用明確的 delete 語句
- 排序與分頁：`Sort` 支援多欄位排序（資料庫無法排序時可改在 Java 端排序）；`Pageable`／`PageRequest` 取得含內容、頁碼、頁大小、總筆數、總頁數的 `Page` 物件，也可直接從請求參數（page／size／sort）綁定

## 常見問題

- JPA 分頁需要資料庫本身支援，Oracle 需 11g 以上版本
