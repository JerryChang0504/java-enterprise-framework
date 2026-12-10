# Unit 06 - RESTful API 設計

## 這個範例示範什麼

一個標準 RESTful 風格的會員（Member）API：資源路由
（GET/POST/PUT/DELETE 對應查詢/新增/更新/刪除）、請求與回應分開用
DTO（`MemberRequest`/`MemberResponse`，避免直接暴露 Entity）、
Bean Validation（`@NotBlank`/`@Email`）、以及用 `@RestControllerAdvice`
做統一例外處理（找不到資源回 404、驗證失敗回 400，格式一致）。

## 專案結構

```
com.juitlearn.example.unit06
├── Unit06Application.java            應用程式進入點（@SpringBootApplication）
├── controller/
│   ├── MemberController              REST API：/api/members（@RestController）
│   └── MemberViewController          JSP 畫面：/web/members（@Controller）
├── service/MemberService             業務邏輯（@Service）
├── repository/MemberRepository       資料存取，繼承 JpaRepository
├── entity/Member                     對應 member 資料表的 JPA Entity
├── dto/                              MemberRequest（請求）、MemberResponse（回應）
├── exception/                        MemberNotFoundException、GlobalExceptionHandler（統一錯誤回應）
└── config/                           WebConfig（開放 CORS 給 React 開發伺服器）、StartupLinkPrinter（啟動後印出入口連結）

src/main/resources
├── application.properties            預設設定（H2）；另有 application-mysql／oracle.properties
└── sql/{h2,mysql,oracle}/            三種資料庫的 schema.sql／data.sql

src/main/webapp
├── WEB-INF/views/                    memberList.jsp、memberForm.jsp
└── css/style.css                     畫面樣式
```

依賴方向：`controller` → `service` → `repository` → `entity`；`dto` 隔開對外格式與內部 Entity。

## 怎麼執行

1. 用 VS Code 開啟 `unit-06-restful-api/`
2. 執行 `Unit06Application.java` 或 `mvn spring-boot:run`
3. 範例請求：
   ```bash
   # 新增
   curl -X POST http://localhost:8080/api/members \
     -H "Content-Type: application/json" \
     -d '{"name":"Alice","email":"alice@example.com"}'

   # 查全部
   curl http://localhost:8080/api/members

   # 查詢不存在的 id，會回 404 + 統一格式錯誤訊息
   curl -i http://localhost:8080/api/members/999
   ```

## API 文件（Swagger）

`MemberController` 已經加上完整的 Swagger 註解，啟動後打開
<http://localhost:8080/swagger-ui.html> 可以看到 `Member` 這組 API 的
完整說明，並直接在網頁上測試每一支端點。這是 unit-06b-swagger 的練習
案例，詳見 `docs/unit-06b-swagger/README.md`。

## 瀏覽器畫面（JSP）

除了上面的 REST API，這個範例也加了一個可以直接用瀏覽器操作的 JSP 畫面，
共用同一個 `MemberService`：

- <http://localhost:8080/web/members>：會員列表，可以刪除
- <http://localhost:8080/web/members/new>：新增會員表單

畫面套用了 `src/main/webapp/css/style.css`（卡片版面、按鈕、表格樣式），不是單純的瀏覽器預設樣式。

**注意**：這個專案是 `war` packaging 才能支援 JSP，請用
`mvn spring-boot:run` 或直接在 IDE 執行主程式，**不要**打包成
jar/war 後用 `java -jar` 執行——JSP 在可執行 jar/war 中無法運作，
這是 Spring Boot 的已知限制。

## 切換資料庫

預設直接用 H2 記憶體資料庫執行，不需要另外安裝，Hibernate 會依
`Member` entity 自動建表（等同 `src/main/resources/sql/h2/schema.sql`，
測試資料在 `sql/h2/data.sql`，皆為參考用腳本，預設不會自動載入）。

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
   這兩個 profile 會自動用 `sql/mysql/` 或 `sql/oracle/` 下的腳本建表、灌資料。

## 測試

```bash
mvn test
```

共 5 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-06-restful-api/README.md](../../docs/unit-06-restful-api/README.md)
