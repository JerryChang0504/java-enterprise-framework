# Unit 08 - 交易管理（@Transactional）

## 這個範例示範什麼

兩個帳戶（`alice` 餘額 1000、`bob` 餘額 500）之間的轉帳，`transfer()`
方法標上 `@Transactional`。當 `fail=true` 時會在扣款完成、入帳之前
故意丟出例外，藉此觀察 Spring 是否把整筆交易（含已經執行的扣款）
回滾，讓資料庫回到轉帳前的狀態——這就是交易管理「要嘛全部成功、
要嘛全部不生效」的意義。

## 專案結構

```
com.juitlearn.example.unit08
├── Unit08Application.java            應用程式進入點（@SpringBootApplication）
├── controller/
│   ├── TransferController            REST API：/accounts、/transfer（@RestController）
│   └── TransferViewController        JSP 畫面：/web/accounts（@Controller）
├── service/
│   ├── TransferService               轉帳邏輯，用 @Transactional 管理交易
│   └── TransferException             轉帳失敗時丟出的例外（觸發 rollback）
├── repository/AccountRepository      資料存取，繼承 JpaRepository
├── entity/Account                    對應 account 資料表的 JPA Entity
└── config/
    ├── DataInitializer               啟動時塞入 alice／bob 兩個示範帳戶
    └── StartupLinkPrinter            啟動完成後在 terminal 印出入口頁面連結

src/main/resources
├── application.properties            預設設定（H2）；另有 application-mysql／oracle.properties
└── sql/{h2,mysql,oracle}/            三種資料庫的 schema.sql／data.sql

src/main/webapp/WEB-INF/views/        accountList.jsp（樣式在 webapp/css/style.css）
```

依賴方向：`controller` → `service` → `repository` → `entity`。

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

## API 文件（Swagger）

打開 <http://localhost:8080/swagger-ui.html> 可以看到 `Account` 這組
API 的說明並直接測試（對照 `docs/unit-06b-swagger/README.md`）。

## 瀏覽器畫面（JSP）

除了上面的 REST API，這個範例也加了一個可以直接用瀏覽器操作的 JSP 畫面，
把「轉帳＋模擬失敗」做成一個表單，共用同一個 `TransferService`：

- <http://localhost:8080/web/accounts>：帳戶列表 + 轉帳表單，勾選
  「模擬轉帳中途失敗」送出後，可以直接在畫面上看到回滾訊息，以及
  下方餘額確實沒有變動

畫面套用了 `src/main/webapp/css/style.css`（卡片版面、成功／失敗提示框、表單樣式），不是單純的瀏覽器預設樣式。

**注意**：這個專案是 `war` packaging 才能支援 JSP，請用
`mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**打包成
jar/war 後用 `java -jar` 執行——JSP 在可執行 jar/war 中無法運作，
這是 Spring Boot 的已知限制。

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
3. 視自己的帳密調整 `application-mysql.properties` / `application-oracle.properties`
4. 用對應 profile 啟動：
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   # 或
   mvn spring-boot:run -Dspring-boot.run.profiles=oracle
   ```
   這兩個 profile 會自動用 `sql/mysql/` 或 `sql/oracle/` 下的腳本建表、灌資料（與
   `CommandLineRunner` 灌入的帳號同名，重複啟動不會產生重複資料）。

## 測試

```bash
mvn test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-08-transaction/README.md](../../docs/unit-08-transaction/README.md)
