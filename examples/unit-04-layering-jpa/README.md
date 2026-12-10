# Unit 04 - 專案分層結構

## 這個範例示範什麼

標準的四層結構：`controller` 接 HTTP 請求 → `service` 放商業邏輯 →
`repository`（繼承 `JpaRepository`）做資料存取 → `entity` 對應資料表，
用一個簡單的 `Product` 示範「查全部」「新增一筆」兩個動作，資料庫用
H2 記憶體資料庫，不用另外安裝。

## 專案結構

```
com.juitlearn.example.unit04
├── Unit04Application.java            應用程式進入點（@SpringBootApplication）
├── controller/
│   ├── ProductController             REST API：/products（@RestController）
│   └── ProductViewController         JSP 畫面：/web/products（@Controller）
├── service/ProductService            業務邏輯（@Service）
├── repository/ProductRepository      資料存取，繼承 JpaRepository
├── entity/Product                    對應 product 資料表的 JPA Entity
└── config/StartupLinkPrinter         啟動完成後在 terminal 印出入口頁面連結

src/main/resources
├── application.properties            預設設定（H2）；另有 application-mysql／oracle.properties
└── sql/{h2,mysql,oracle}/            三種資料庫的 schema.sql／data.sql

src/main/webapp
├── WEB-INF/views/                    productList.jsp、productForm.jsp
└── css/style.css                     畫面樣式
```

依賴方向：`controller` → `service` → `repository` → `entity`，上層只依賴下層。

## 怎麼執行

1. 用 VS Code 開啟 `unit-04-layering-jpa/`
2. 執行 `Unit04Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/products> 查看目前的清單（一開始是空的）
4. 用 Postman 或 `curl` 新增一筆：
   ```bash
   curl -X POST "http://localhost:8080/products?name=Keyboard&price=990"
   ```
   再重新整理 `/products` 應該就能看到剛新增的資料

## 瀏覽器畫面（JSP）

除了上面的 REST API，這個範例也加了一個可以直接用瀏覽器操作的 JSP 畫面，
共用同一個 `ProductService`：

- <http://localhost:8080/web/products>：商品列表，可以刪除
- <http://localhost:8080/web/products/new>：新增商品表單

畫面套用了 `src/main/webapp/css/style.css`（卡片版面、按鈕、表格樣式），不是單純的瀏覽器預設樣式。

**注意**：這個專案是 `war` packaging 才能支援 JSP，請用
`mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**打包成
jar/war 後用 `java -jar` 執行——JSP 在可執行 jar/war 中無法運作，
這是 Spring Boot 的已知限制。

## 切換資料庫

預設直接用 H2 記憶體資料庫執行，不需要另外安裝，Hibernate 會依
`Product` entity 自動建表（等同 `src/main/resources/sql/h2/schema.sql`，
測試資料在 `sql/h2/data.sql`，皆為參考用腳本，預設不會自動載入）。

若要改接 MySQL 或 Oracle：

1. 依 `docs/appendix/mysql-install` 或 `docs/appendix/oracle-install` 把資料庫裝好
2. 分別用 `src/main/resources/sql/mysql/` 或 `sql/oracle/` 下的
   `schema.sql`、`data.sql` 建表、灌測試資料（或讓 Spring Boot 啟動時
   自動執行，見下）
3. 視自己的帳密調整 `application-mysql.properties` / `application-oracle.properties`
4. 用對應 profile 啟動：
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

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-04-layering-jpa/README.md](../../docs/unit-04-layering-jpa/README.md)
