# Unit 07 - 資料庫存取（JdbcTemplate）

## 這個範例示範什麼

用 `JdbcTemplate` 手寫 SQL 存取 `customer` 資料表：啟動時用
`schema.sql` 建表、`data.sql` 灌入兩筆測試資料，再透過
`findAll()` / `insert()` 示範查詢與新增。對照 Unit 04 用 Spring
Data JPA 自動產生 SQL 的寫法，體會兩種存取方式的差異。

> 原講義另涵蓋 Spring Data JPA 與 MyBatis 的資料庫存取方式，這裡先
> 聚焦在 JdbcTemplate 最基礎的用法；JPA 的部分可對照 Unit 04。

## 怎麼執行

1. 用 VS Code 開啟 `unit-07-db-access/`
2. 執行 `Unit07Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/customers> 查看預先灌入的兩筆資料
4. 新增一筆：
   ```bash
   curl -X POST "http://localhost:8080/customers?name=林小美&phone=0933-333-333"
   ```

## 對應講義

[docs/unit-07-db-access/notes.md](../../docs/unit-07-db-access/notes.md)
