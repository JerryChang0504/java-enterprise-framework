# legacy-spring-mvc-crud 講義

## 為什麼需要這個中間步驟

對從 J2EE 背景過來的學員來說，直接從「純 Servlet + JSP + 手寫 JDBC」跳到「Spring Boot + Spring Data JPA」，中間少了一大段台階：學員很難分辨「這是 **Spring 框架**本身帶來的好處」還是「這是 **Spring Boot** 的自動配置帶來的好處」。

`legacy-spring-mvc-crud` 刻意只引入 Spring Framework（IoC 容器、DI、Spring MVC、JdbcTemplate），**不用 Spring Boot**，讓兩種好處可以分開看清楚：

- 先看 Spring Framework 解決了什麼（這份講義的重點）；
- 再到 `unit-04-layering-jpa` 看 Spring Boot 多解決了什麼。

## Spring Framework 解決了什麼（對照 legacy-jsp-servlet-crud）

| 手動痛點（legacy-jsp-servlet-crud） | Spring Framework 的解法 |
|---|---|
| `ProductServlet` 裡 `new ProductDao()` 手動建立物件 | IoC 容器管理物件生命週期，`@Autowired` 建構子注入 |
| 手寫 `JdbcUtil.getConnection()` + try-with-resources + `PreparedStatement` | `JdbcTemplate` 封裝連線開關與例外處理，只需要寫 SQL 與 `RowMapper` |
| 一支 Servlet 用 `action` 參數手動 `if/else` 分派 | `@GetMapping`/`@PostMapping` 宣告式路由，URL 本身就是意圖 |
| `request.getParameter(...)` 逐一取值組物件 | `@ModelAttribute` 自動把表單欄位綁定成物件 |
| 沒有分層，Servlet 直接呼叫 Dao | Controller → Service → Dao 三層職責分工 |

> **小提醒**：這個專案的 `ProductService`／`ProductController`／`ProductDao` 建構子上都刻意明確寫了 `@Autowired`，但其實只要類別只有唯一一個建構子，Spring 4.3 起會自動偵測、自動注入，寫不寫 `@Autowired` 結果一樣（詳見 `docs/unit-01-spring-intro/README.md`「課堂重點」）。這裡保留明確寫法純粹是教學考量，讓學員先看到最原始、不會被誤會的注入寫法；後面 `unit-04-layering-jpa` 開始的 Spring Boot 範例就都省略了，對照起來更容易理解這個細節。

## Spring Framework 仍然沒解決什麼（留給 Spring Boot）

- **容器怎麼啟動**：還是要靠 `web.xml` 宣告 `ContextLoaderListener`／`DispatcherServlet`，容器本身要用兩份 XML（`applicationContext.xml`、`dispatcher-servlet.xml`）手動組裝；Spring Boot 把這些都收進 `@SpringBootApplication` 一行裡。
- **內嵌伺服器**：`Main.java` 仍然要像 `legacy-jsp-servlet-crud` 一樣手動建立內嵌 Tomcat、掛載 `target/classes`、處理 class loader 問題；Spring Boot 的內嵌容器是自動配置好的。
- **資料庫初始化**：Spring Framework 沒有 `spring.sql.init` 這種機制，`Main.java` 還是要自己用最原始的 JDBC 執行 `schema.sql`/`data.sql`。
- **依賴版本管理**：`pom.xml` 裡每一個 Spring jar（`spring-webmvc`、`spring-jdbc`、`spring-context`）都要自己寫版本號；Spring Boot 的 `spring-boot-starter-parent` 用 BOM 統一管理，版本衝突的機率因此大幅降低。

## 練習案例（建議課堂流程）

1. 先重新看一次 `legacy-jsp-servlet-crud` 的 `ProductDao`，請學員指出「如果用 JdbcTemplate 改寫，可以省掉哪幾行」。
2. 對照 `legacy-spring-mvc-crud` 的 `ProductDao`，確認學員的猜測。
3. 請學員在 `ProductService` 新增一個簡單的驗證規則（例如價格不可為負數），體會「商業邏輯該放在 Service，不是 Controller 或 Dao」。
4. 對照 `applicationContext.xml` 的兩個 `<beans profile="...">` 區塊，請學員手動切換 `db.type` 啟動一次 MySQL（若環境允許），觀察 Bean Profile 跟後面 Spring Boot 的 `application-mysql.properties` 有什麼異同。
5. 最後銜接到 `unit-04-layering-jpa`：請學員先猜「如果換成 Spring Boot，`web.xml`、`dispatcher-servlet.xml`、`Main.java` 裡手動組裝內嵌 Tomcat 的那段還需要嗎？」，再實際打開 `unit-04-layering-jpa` 驗證答案。

## 延伸閱讀

- [Spring Framework 官方文件 — Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)
- [Spring Framework 官方文件 — Environment and Profiles](https://docs.spring.io/spring-framework/reference/core/beans/environment.html)
- [Spring Framework 官方文件 — Data Access with JdbcTemplate](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html)
- 回頭對照：[`docs/legacy-jsp-servlet-crud/README.md`](../legacy-jsp-servlet-crud/README.md)
