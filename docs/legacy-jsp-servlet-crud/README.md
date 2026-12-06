# 前置參考：傳統 J2EE 開發方式（Servlet + JSP + JDBC）

> 這不是一個課程單元，沒有編號、沒有排進 96 小時的時數表——它是給「從 J2EE 背景過來」的學員，在正式進入 `unit-03-springmvc` 之前的一個暖身對照。

## 為什麼要有這個前置專案

很多學員過去是用 Servlet + JSP + 手寫 JDBC（甚至更早的 Struts、純 Servlet）開發 Web 應用程式。如果一開始就直接教 Spring MVC、Spring Data JPA，學員會看到一堆「自動發生」的事（自動路由、自動建表、自動注入），卻不知道這些自動化到底省掉了什麼、又是怎麼運作的。

所以在進入 Spring 之前，先用大家熟悉的傳統寫法做一次完整的 CRUD（`examples/legacy-jsp-servlet-crud`），之後進到 `unit-04-layering-jpa` 示範同一個 Product CRUD 改用 Spring MVC + Spring Data JPA 怎麼寫，兩邊直接並排比較。

## 課堂重點

這個前置專案刻意保留了傳統 J2EE 開發裡幾個「手動」的痛點，上課時可以一項一項點出來：

- **手寫 SQL、手動管理 Connection**：`ProductDao` 每個方法都要自己呼叫 `JdbcUtil.getConnection()` 取得連線、自己寫 SQL，並用 `try-with-resources` 關閉；真實專案裡通常還要再加連線池（例如 HikariCP）才能用在生產環境，這個範例為了單純示範，沒有做到那一步。對照 Spring Data JPA：連線管理、SQL 產生全部由框架處理，開發者只要定義 `interface XxxRepository extends JpaRepository<...>` 就有了 CRUD。
- **連線設定要自己集中管理、換資料庫要自己做切換**：連線字串、帳號、密碼集中寫在 `util/JdbcUtil`（傳統專案常見的 `DBUtil` 手寫工具類別），並用 `DB_TYPE` 旗標（或啟動參數 `-Ddb.type=mysql`）在 H2 與 MySQL 之間切換；連線字串、SQL 腳本資料夾都得自己對應，`ProductDao`、Servlet、JSP 則完全不用動（這是 DAO 分層的好處）。對照 Spring Boot：只要改 `application.properties` 的 `spring.datasource.*` 並加驅動依賴，不用寫任何切換程式碼。
- **JSP 要藏在 `WEB-INF`、靜態資源要放外面**：JSP 依賴 Servlet 先準備資料，所以放在 `WEB-INF/views/`（瀏覽器無法直接用 URL 存取，只能被 `forward`），這就是 Front Controller 模式；CSS／圖片／JS 則放在 `webapp/css/` 這類 `WEB-INF` 之外，瀏覽器才下載得到。對照 Spring MVC：ViewResolver 的 `prefix=/WEB-INF/views/` 是同一個道理。
- **手動轉發與重導向**：`ProductServlet` 的 `doGet`/`doPost` 自己判斷 `action` 參數、自己呼叫 `RequestDispatcher.forward(...)`、自己 `response.sendRedirect(...)`。對照 Spring MVC：方法回傳一個字串就能決定是要 `forward`（回傳 view 名稱）還是 `redirect`（`"redirect:/xxx"`），框架幫你處理底層細節。
- **`web.xml` 宣告式路由**：URL 跟 Servlet 的對應關係寫在 XML 設定檔裡，新增一個路由要去改 `web.xml`。對照 Spring MVC：路由直接寫在 Controller 方法的 `@GetMapping`/`@PostMapping` 上，程式碼跟路由定義在同一個地方，不用跳到另一份設定檔。
- **沒有依賴注入（DI）**：`ProductServlet` 自己 `new ProductDao()`；元件之間的相依關係要自己手動建立、自己管理生命週期。對照 Spring：容器自動建立物件、自動注入相依，物件的生命週期交給 Spring 管理。
- **沒有自動配置**：這個範例要自己寫一支 `Main.java` 組裝內嵌 Tomcat、自己指定資源路徑、自己處理 class loader 委派（包含指定 webapp 的父 class loader，否則用 `mvn exec:java` 啟動時 webapp 會找不到 Tomcat 自己的類別，所有網址都回 404）——這些在 Spring Boot 裡都是 `spring-boot-starter-web` 一個依賴就自動處理好的事。

## 練習案例

對應範例：`examples/legacy-jsp-servlet-crud`（完整可執行的 Servlet + JSP + JDBC CRUD，domain 跟 `unit-04-layering-jpa` 的 `Product` 完全相同）。

建議的課堂流程：

1. 先 clone、執行 `examples/legacy-jsp-servlet-crud`，帶著學員看過一次新增／編輯／刪除的完整流程，逐一點出上面幾個「手動」的地方。
2. （選做）把 `JdbcUtil` 的 `DB_TYPE` 旗標切成 `mysql`（啟動參數 `-Ddb.type=mysql`），體會「換資料庫要動哪些地方」。
3. 接著進入 `unit-03-springmvc`，正式開始介紹 Spring MVC 的基本概念。
4. 到 `unit-04-layering-jpa` 時，回頭對照同一個 `Product` CRUD，數一數少寫了多少程式碼。

## 延伸閱讀

- `docs/unit-03-springmvc/README.md`——Spring MVC 的 `@Controller`、路由解析方式
- `examples/unit-04-layering-jpa`——同一個 Product CRUD 的 Spring MVC + Spring Data JPA 版本
