# DB 連線設定

> 原始講義：https://hackmd.io/@Guybrush/S1GXLYFnye

## 學習目標

- 能依資料庫種類（MySQL／Oracle／H2）完成 Spring Boot 連線設定
- 理解 `ddl-auto` 不同選項的差異

## 課堂重點

- MySQL：加入 `mysql-connector-j` 依賴；設定 datasource URL（如 `jdbc:mysql://localhost:3306/course`）、帳密與驅動類別 `com.mysql.cj.jdbc.Driver`；開啟 `show-sql` 方便除錯，`ddl-auto` 設為 `none` 避免 Hibernate 自動改動 schema
- Oracle：加入 `ojdbc11` 依賴（scope 設為 `runtime`）；驅動類別為 `oracle.jdbc.OracleDriver`；URL 有兩種格式，Service Name 風格（`jdbc:oracle:thin:@//localhost:1521/ORCLPDB1`）與 SID 風格（`jdbc:oracle:thin:@localhost:1521:xe`）；開啟 `format_sql` 讓輸出的 SQL 更易讀，`ddl-auto` 同樣設為 `none`
- H2：加入 `com.h2database` 依賴；預設是記憶體資料庫（`jdbc:h2:mem:testdb`），應用程式關閉後資料就會消失；可開啟 H2 Console（`http://localhost:8080/h2-console/`）方便查看；`ddl-auto: create` 會在每次啟動時重建 schema；需要持久化保存時改用檔案路徑（`jdbc:h2:file:~/testdb`）

## 常見問題

- `ddl-auto` 的 `none` 與 `create` 用途完全不同：`none` 完全不動 schema，`create` 則是依 Entity 重新建表，正式環境務必確認設定值避免誤刪資料
