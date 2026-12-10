# Unit 07 - 資料庫存取（JdbcTemplate）

## 這個範例示範什麼

用 `JdbcTemplate` 手寫 SQL 存取 `customer` 資料表：啟動時用
`schema.sql` 建表、`data.sql` 灌入兩筆測試資料，再透過
`findAll()` / `insert()` 示範查詢與新增。對照 Unit 04 用 Spring
Data JPA 自動產生 SQL 的寫法，體會兩種存取方式的差異。

> 原講義另涵蓋 Spring Data JPA 與 MyBatis 的資料庫存取方式，這裡先
> 聚焦在 JdbcTemplate 最基礎的用法；JPA 的部分可對照 Unit 04。

## 專案結構

```
com.juitlearn.example.unit07
├── Unit07Application.java            應用程式進入點（@SpringBootApplication）
├── controller/
│   ├── CustomerController            REST API：/customers（@RestController）
│   └── CustomerViewController        JSP 畫面：/web/customers（@Controller）
├── service/CustomerService           業務邏輯，REST 與 JSP 兩組 Controller 共用（@Service）
├── repository/CustomerRepository     用 JdbcTemplate 手寫 SQL 的資料存取
├── entity/Customer                   客戶資料模型
└── config/StartupLinkPrinter         啟動完成後在 terminal 印出入口頁面連結

src/main/resources
├── application.properties            預設設定（H2）；另有 application-mysql／oracle.properties
└── sql/{h2,mysql,oracle}/            三種資料庫的 schema.sql／data.sql

src/main/webapp/WEB-INF/views/        customerList.jsp、customerForm.jsp（樣式在 webapp/css/style.css）
```

依賴方向：`controller` → `service` → `repository` → `entity`。

## 怎麼執行

1. 用 VS Code 開啟 `unit-07-db-access/`
2. 執行 `Unit07Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/customers> 查看預先灌入的兩筆資料
4. 新增一筆：
   ```bash
   curl -X POST "http://localhost:8080/customers?name=林小美&phone=0933-333-333"
   ```

## API 文件（Swagger）

打開 <http://localhost:8080/swagger-ui.html> 可以看到 `Customer` 這組
API 的說明並直接測試（對照 `docs/unit-06b-swagger/README.md`）。

## 瀏覽器畫面（JSP）

除了上面的 REST API，這個範例也加了一個可以直接用瀏覽器操作的 JSP 畫面，
共用同一個 `CustomerService`（底層是 `CustomerRepository`）：

- <http://localhost:8080/web/customers>：客戶列表，可以刪除
- <http://localhost:8080/web/customers/new>：新增客戶表單

畫面套用了 `src/main/webapp/css/style.css`（卡片版面、按鈕、表格樣式），不是單純的瀏覽器預設樣式。

**注意**：這個專案是 `war` packaging 才能支援 JSP，請用
`mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**打包成
jar/war 後用 `java -jar` 執行——JSP 在可執行 jar/war 中無法運作，
這是 Spring Boot 的已知限制。

## 切換資料庫

預設直接用 H2 記憶體資料庫執行，不需要另外安裝，啟動時會自動執行
`src/main/resources/sql/h2/schema.sql` 建表、`sql/h2/data.sql` 灌入
兩筆測試資料（這個範例本身就是用 SQL 腳本初始化，不是靠 Hibernate
自動建表）。

若要改接 MySQL 或 Oracle：

1. 依 `docs/appendix/mysql-install` 或 `docs/appendix/oracle-install` 把資料庫裝好
2. 視自己的帳密調整 `application-mysql.properties` / `application-oracle.properties`
3. 用對應 profile 啟動：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   # 或
   mvn spring-boot:run -Dspring-boot.run.profiles=oracle
   ```
   這兩個 profile 會自動用 `sql/mysql/` 或 `sql/oracle/` 下的腳本建表、灌資料。

## 測試

```bash
mvn test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-07-db-access/README.md](../../docs/unit-07-db-access/README.md)
