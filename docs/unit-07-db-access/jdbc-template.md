# JdbcTemplate

> 原始講義：https://hackmd.io/IMsP7WMvT8-NRtrNuFlFPQ

## 學習目標

- 能用 JdbcTemplate 完成基本 CRUD 與查詢
- 理解何時適合搭配 JPA 一起使用

## 課堂重點

- JdbcTemplate 是 Spring 簡化版的 JDBC 操作工具，用於新增、更新、刪除、查詢；適合跟 Spring Data JPA 搭配：簡單 CRUD 用 JPA，複雜 JOIN 查詢用 JdbcTemplate（效能上可能更好）
- 依賴：加入 `spring-boot-starter-data-jdbc`，再加上對應資料庫驅動
- DAO 實作類別標上 `@Repository` 註冊為資料存取 Bean，並以 `@Autowired` 注入 `JdbcTemplate`
- 新增／更新／刪除：SQL 字串用 `?` 佔位符，再透過 `jdbcTemplate.update` 傳入參數值，三者寫法相同模式
- 查詢：`query` 搭配 `RowMapper<T>` 把每一列結果映射成物件（可寫成匿名類別、Lambda 或獨立類別）；查詢單筆可用 `query` + 判斷清單，或 `queryForObject`（查無資料會丟出 `EmptyResultDataAccessException`，需自行捕捉）；`queryForList` 可不寫 RowMapper 直接拿到 Map 清單，但需要強制轉型，型別安全性較低
- SQL 紀錄：把 `org.springframework.jdbc.core` 的日誌層級設為 DEBUG 即可看到實際執行的 SQL
- 交易：JdbcTemplate 本身沒有內建交易機制，需搭配 Spring 的 `@Transactional` 管理交易

## 常見問題

- `queryForObject` 查不到資料會丟例外而不是回傳 null，務必記得處理
