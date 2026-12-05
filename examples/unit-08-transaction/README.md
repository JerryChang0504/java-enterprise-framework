# Unit 08 - 交易管理（@Transactional）

## 這個範例示範什麼

兩個帳戶（`alice` 餘額 1000、`bob` 餘額 500）之間的轉帳，`transfer()`
方法標上 `@Transactional`。當 `fail=true` 時會在扣款完成、入帳之前
故意丟出例外，藉此觀察 Spring 是否把整筆交易（含已經執行的扣款）
回滾，讓資料庫回到轉帳前的狀態——這就是交易管理「要嘛全部成功、
要嘛全部不生效」的意義。

## 怎麼執行

1. 用 VS Code 開啟 `unit-08-transaction/`
2. 執行 `Unit08Application.java` 或 `mvn spring-boot:run`
3. 先查看初始餘額：`curl http://localhost:8080/accounts`
4. 正常轉帳（應該成功，alice 減少、bob 增加）：
   ```bash
   curl -X POST "http://localhost:8080/transfer?from=alice&to=bob&amount=100"
   ```
5. 模擬中途失敗（應該回滾，兩邊餘額都不變）：
   ```bash
   curl -X POST "http://localhost:8080/transfer?from=alice&to=bob&amount=100&fail=true"
   curl http://localhost:8080/accounts
   ```

## 切換資料庫

預設直接用 H2 記憶體資料庫執行，不需要另外安裝，Hibernate 會依
`Account` entity 自動建表，啟動時的 `CommandLineRunner` 會灌入
`alice`（1000）、`bob`（500）兩筆初始資料（等同
`src/main/resources/sql/h2/schema.sql` 與 `sql/h2/data.sql`，皆為參考
用腳本，預設不會自動載入）。

若要改接 MySQL 或 Oracle：

1. 依 `docs/appendix/mysql-install` 或 `docs/appendix/oracle-install` 把資料庫裝好
2. 分別用 `src/main/resources/sql/mysql/` 或 `sql/oracle/` 下的
   `schema.sql`、`data.sql` 建表、灌測試資料
3. 視自己的帳密調整 `application-mysql.yml` / `application-oracle.yml`
4. 用對應 profile 啟動：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   # 或
   mvn spring-boot:run -Dspring-boot.run.profiles=oracle
   ```
   這兩個 profile 會自動用 `sql/mysql/` 或 `sql/oracle/` 下的腳本建表、灌資料（與
   `CommandLineRunner` 灌入的帳號同名，重複啟動不會產生重複資料）。

## 對應講義

[docs/unit-08-transaction/notes.md](../../docs/unit-08-transaction/notes.md)
