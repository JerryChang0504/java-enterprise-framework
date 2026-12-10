# legacy-spring-mvc-crud

前置參考專案（非課程單元）：用 **classic Spring Framework**（有 Spring，但沒有 Spring Boot）實作跟 [`legacy-jsp-servlet-crud`](../legacy-jsp-servlet-crud) 完全相同的 `Product` CRUD，是「J2EE → Spring MVC」教學階梯的中間一步。

## 建議閱讀順序

| 順序 | 內容 | 說明 |
|---|---|---|
| 1 | 這個範例示範什麼 | 跟前後兩個階段比較起來，這裡新增／拿掉了什麼 |
| 2 | 與 JSP & Servlet 版的差異對照 | 同一個 Product CRUD，兩種寫法逐項比較 |
| 3 | 專案架構 | 檔案、套件與各自職責；根容器／Web 容器的兩階層 |
| 4 | 怎麼執行 | 兩種啟動方式、連接埠、預設資料庫 |
| 5 | 程式流程 | 啟動流程、一次請求怎麼被處理 |
| 6 | 核心概念 | XML 設定怎麼對應到 Spring Boot 的自動配置 |
| 7 | 畫面與靜態資源 | JSP／CSS 放哪裡、為什麼 |
| 8 | 延伸：改接 MySQL | 切換資料庫的步驟 |
| 9 | 對應講義、接下來 | 連結到 README.md 與下一步 |

## 這個範例示範什麼

這是「J2EE 背景學員」教學階梯的**第二步**：

1. [`legacy-jsp-servlet-crud`](../legacy-jsp-servlet-crud)：純 Servlet + JSP + 手寫 JDBC，完全沒有 Spring。
2. **`legacy-spring-mvc-crud`（這裡）**：換成 classic Spring Framework——有 IoC 容器、DI、`@Controller`、`JdbcTemplate`，但**沒有 Spring Boot**，容器要自己用 XML 組裝，內嵌伺服器要自己手動啟動。
3. [`unit-04-layering-jpa`](../unit-04-layering-jpa)：Spring Boot + Spring Data JPA，連「容器怎麼啟動」都被自動化掉。

跟第 1 步比，這裡**拿掉了**：

- 手寫的 `ProductDao`（自己開連線、寫 `PreparedStatement`、解析 `ResultSet`）→ 改用 `JdbcTemplate` + `RowMapper`。
- `ProductServlet` 用 `action` 參數手動判斷要做哪個操作 → 改用 `@GetMapping`/`@PostMapping` 各自獨立、宣告式的路由。
- 手動 `new ProductDao()` → 改由 Spring 容器透過建構子注入。

跟第 3 步（Spring Boot）比，這裡**還留著**（也是這個範例存在的意義）：

- 沒有 `@SpringBootApplication`：容器要靠 `web.xml` 的 `ContextLoaderListener` + 兩份 XML（`applicationContext.xml`、`dispatcher-servlet.xml`）手動組裝。
- 沒有內嵌 Tomcat 自動配置：`Main.java` 仍然要像 `legacy-jsp-servlet-crud` 一樣，自己手動建立、設定 Tomcat。
- 沒有 `spring.sql.init` 自動執行 SQL 腳本：`Main.java` 仍要自己用原始 JDBC 跑 `schema.sql`/`data.sql`。
- 沒有 `application.yml`／`spring-boot-starter-parent`：每個 Spring 依賴的版本都要自己在 `pom.xml` 寫清楚。

## 與 JSP & Servlet 版（legacy-jsp-servlet-crud）的差異對照

兩個專案做的是**同一件事**（同一張 `product` 表、同樣的列表／新增／編輯／刪除畫面、同一份 `style.css`），差別只在「誰來負責這些工作」。

### 一覽表

| 面向 | `legacy-jsp-servlet-crud`（Servlet + JSP） | `legacy-spring-mvc-crud`（classic Spring，這裡） |
|---|---|---|
| 物件建立與依賴 | 手動 `new ProductDao()`，自己管理 | Spring IoC 容器建立 Bean，以建構子 DI 注入 |
| 請求入口 | 一支 `ProductServlet`（在 `web.xml` 註冊） | `DispatcherServlet`（前端控制器），再分派給 `@Controller` |
| 路由方式 | 讀 `action` 參數，用 `if / else if` 判斷：`?action=edit` | `@GetMapping("/edit")`、`@PostMapping("/delete")` 等，由 URL＋HTTP 方法宣告式比對 |
| 取得請求參數 | `request.getParameter("price")` 再自己 `Double.valueOf(...)` | `@RequestParam Long id`、`@ModelAttribute Product product` 自動轉型與綁定 |
| 傳資料給畫面 | `request.setAttribute(...)` | `Model.addAttribute(...)` |
| 選擇畫面 | `request.getRequestDispatcher("/WEB-INF/views/x.jsp").forward(...)` | 回傳字串 `"productList"`，由 `InternalResourceViewResolver` 補上前後綴 |
| 寫入後導回列表 | `response.sendRedirect(contextPath + "/products")` | `return "redirect:/products"` |
| 資料存取 | 手寫 JDBC：開連線 → `PreparedStatement` → 解析 `ResultSet` → 關連線 | `JdbcTemplate` + `RowMapper`，連線與資源由 Spring 開關 |
| 取得連線 | `JdbcUtil.getConnection()`（靜態工具類） | `DataSource` Bean，注入 `JdbcTemplate` |
| 分層 | Servlet → Dao（兩層） | Controller → Service → Dao（三層，可再加 `@Transactional`） |
| 切換 H2／MySQL | `JdbcUtil` 讀 `db.type` 切換連線字串 | Spring Bean Profile（`<beans profile="mysql">`），`Main.java` 把 `db.type` 轉成 `spring.profiles.active` |
| 設定檔 | 只有 `web.xml` | `web.xml` + `applicationContext.xml` + `dispatcher-servlet.xml` |
| 靜態資源（CSS） | Tomcat 內建 default servlet 直接處理，不用設定 | `DispatcherServlet` 映射 `/` 會蓋掉 default servlet，需宣告 `<mvc:resources>` |
| 啟動方式 | `Main.java` 手動組裝內嵌 Tomcat、初始化資料庫 | **相同**——Spring Framework 不管容器怎麼跑起來 |

### 同一個動作的程式碼對照（刪除商品）

**Servlet 版**：自己判斷動作、自己取參數、自己導向。

```java
String action = request.getParameter("action");
if ("delete".equals(action)) {
    Long id = Long.valueOf(request.getParameter("id"));
    productDao.deleteById(id);
}
response.sendRedirect(request.getContextPath() + "/products");
```

**Spring MVC 版**：路由、參數轉型、導向都用宣告取代。

```java
@PostMapping("/delete")
public String delete(@RequestParam Long id) {
    productService.delete(id);
    return "redirect:/products";
}
```

### 這個差異帶來什麼

- **少寫的樣板**：`action` 的 `if / else`、參數轉型、`forward`／`sendRedirect`、JDBC 開關連線，全部由框架接手。
- **更好擴充**：每個動作是獨立方法，新增功能不必改動一支越來越長的 `doGet`／`doPost`；Dao 與 Service 透過 DI 組裝，可以替換、測試。
- **新增的學習成本**：多了 IoC 容器、兩層容器、XML 設定、`DispatcherServlet` 的行為（例如上述靜態資源問題）——這些是「框架幫你做事」的代價，也是往 Spring Boot 前進時會被進一步自動化的部分。
- **沒有改變的**：HTTP、Servlet 容器（Tomcat）、JSP 與 JSTL 畫面、SQL 本身。`DispatcherServlet` 本質上就是一支 Servlet，Spring MVC 是建立在 Servlet 之上的，不是取代它。

## 專案架構

```text
legacy-spring-mvc-crud/
├─ pom.xml                                   # 純 Maven jar 專案，手動列出每個 Spring jar 的版本
├─ src/main/java/com/juitlearn/example/legacyspring/
│  ├─ Main.java                              # 內嵌 Tomcat 啟動進入點（手動組裝，模式同 legacy-jsp-servlet-crud）
│  ├─ controller/ProductController.java      # @Controller，宣告式路由
│  ├─ service/ProductService.java            # 新增的業務邏輯層
│  ├─ dao/ProductDao.java                    # 用 JdbcTemplate 存取資料庫
│  └─ model/Product.java                     # Lombok POJO
├─ src/main/resources/
│  ├─ applicationContext.xml                 # 根容器：DataSource／JdbcTemplate／Service／Dao
│  └─ sql/{h2,mysql,oracle}/{schema,data}.sql
└─ src/main/webapp/
   ├─ css/style.css                          # 與 legacy-jsp-servlet-crud 共用同一份樣式
   └─ WEB-INF/
      ├─ web.xml                             # 宣告 ContextLoaderListener + DispatcherServlet
      ├─ dispatcher-servlet.xml              # Web 容器：Controller 掃描、ViewResolver
      └─ views/{productList,productForm}.jsp
```

### 兩層容器

```mermaid
flowchart TB
    subgraph Root["根容器（ContextLoaderListener 載入 applicationContext.xml）"]
        DS[DataSource]
        JT[JdbcTemplate]
        SVC[ProductService]
        DAO[ProductDao]
        DS --> JT --> DAO --> SVC
    end
    subgraph Web["Web 容器（DispatcherServlet 載入 dispatcher-servlet.xml）"]
        CTRL[ProductController]
        VR[InternalResourceViewResolver]
    end
    CTRL -->|注入| SVC
    CTRL --> VR
```

Web 容器是根容器的**子容器**：Controller 可以注入根容器裡的 Bean（Service），但根容器看不到 Controller——這是傳統 Spring Web 應用程式的標準分層，Spring Boot 把這兩層合併簡化掉了。

## 怎麼執行

與 `legacy-jsp-servlet-crud` 完全相同的兩種方式：

1. **VS Code**：直接對 `Main.java` 的 `main` 方法按「Run」。
2. **命令列**：在這個專案目錄下執行 `mvn compile exec:java`。

啟動後瀏覽器開 <http://localhost:8080/products>。預設連 H2 in-memory 資料庫，不用先裝任何資料庫。

## 程式流程

### 啟動流程

```mermaid
sequenceDiagram
    participant Main
    participant JDBC as 原始 JDBC
    participant Tomcat as 內嵌 Tomcat
    participant Spring as Spring 容器

    Main->>Main: 讀取 db.type，設定 spring.profiles.active
    Main->>JDBC: 執行 schema.sql / data.sql
    Main->>Tomcat: 建立內嵌 Tomcat，掛載 target/classes
    Tomcat->>Spring: 載入 web.xml → ContextLoaderListener 建立根容器
    Tomcat->>Spring: DispatcherServlet 建立 Web 容器
    Main->>Tomcat: tomcat.start() + await()
```

### 一次請求的流程（以「編輯商品」為例）

```mermaid
sequenceDiagram
    participant Browser
    participant Dispatcher as DispatcherServlet
    participant Controller as ProductController
    participant Service as ProductService
    participant Dao as ProductDao（JdbcTemplate）
    participant View as productForm.jsp

    Browser->>Dispatcher: GET /products/edit?id=1
    Dispatcher->>Controller: 比對 @GetMapping("/edit")
    Controller->>Service: findById(1)
    Service->>Dao: findById(1)
    Dao-->>Service: Product
    Service-->>Controller: Product
    Controller->>View: model.addAttribute("product", ...) → 轉發
    View-->>Browser: 渲染後的 HTML
```

## 核心概念

### XML 設定 vs. Spring Boot 自動配置

| 這裡手動做的事 | Spring Boot 對應的自動化 |
|---|---|
| `web.xml` 宣告 `ContextLoaderListener`/`DispatcherServlet` | `@SpringBootApplication` 一行內建完成 |
| `applicationContext.xml` 手寫 `DataSource` Bean | `spring.datasource.*` + 自動配置的 `DataSource` |
| `dispatcher-servlet.xml` 手寫 `InternalResourceViewResolver` | `spring.mvc.view.prefix/suffix`（JSP 時） |
| `Main.java` 手動初始化 `schema.sql`/`data.sql` | `spring.sql.init.mode=always` |
| `Main.java` 手動組裝內嵌 Tomcat | 內嵌容器由 Boot 自動啟動，不用自己寫 |
| `pom.xml` 自己列每個 Spring jar 版本 | `spring-boot-starter-parent` 統一管理版本 |

### Bean Profile 切換資料庫

`applicationContext.xml` 用兩個 `<beans profile="...">` 區塊分別定義 H2／MySQL 的 `dataSource`，`Main.java` 啟動時把 `-Ddb.type=mysql` 轉成 `spring.profiles.active=mysql`，兩邊共用同一個旗標——這是 Spring Framework 本身（不需要 Boot）就有的 Profile 機制，Spring Boot 的 `application-{profile}.properties` 是同一套機制的延伸用法。

### 為什麼還需要 Service 層

`legacy-jsp-servlet-crud` 沒有 Service，Servlet 直接呼叫 Dao；這裡刻意加上 `ProductService`，示範 Spring 專案常見的 Controller → Service → Dao 三層分工，方便未來擴充交易邊界（`@Transactional`）、商業規則驗證等，不需要再回頭大改 Controller。

## 畫面與靜態資源

JSP 放在 `WEB-INF/views` 下（瀏覽器不能直接用 URL 存取，必須透過 `InternalResourceViewResolver` 轉發），CSS 放在 `WEB-INF` 外面（瀏覽器需要直接用 URL 載入）——跟 `legacy-jsp-servlet-crud` 的慣例完全相同，兩個專案也直接共用同一份 `style.css`。

**差異：** 因為 `DispatcherServlet` 映射到 `/`，會取代 Tomcat 負責送靜態檔的 default servlet，CSS 請求也會先進 Spring MVC 而回 404。所以 `dispatcher-servlet.xml` 要明確宣告 `<mvc:resources mapping="/css/**" location="/css/"/>`；`legacy-jsp-servlet-crud` 沒有 DispatcherServlet，不需要這行，而 Spring Boot 則預設自動開放 `static` 資料夾。

## 延伸：改接 MySQL

1. 先安裝並啟動 MySQL，依你的環境修改 `applicationContext.xml` 裡 `mysql` profile 的帳號密碼，以及 `Main.java` `initDatabase` 裡對應的帳號密碼（兩處目前都是 `root`/`1234`，故意保持跟 `legacy-jsp-servlet-crud` 一致，方便對照）。
2. 啟動時加上 JVM 參數：`mvn compile exec:java -Ddb.type=mysql`。
3. 不需要改任何 Java 程式碼——`ProductDao`／`ProductService`／`ProductController` 完全不知道資料庫是哪一種。

**注意**：請勿把真實的資料庫密碼提交到版本控制；範例裡的密碼僅供本機測試。

## 測試

```bash
mvn test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

延伸閱讀與課堂練習建議，請見 [`docs/legacy-spring-mvc-crud/README.md`](../../docs/legacy-spring-mvc-crud/README.md)。

## 接下來

這個專案是「中間」。接下來上課會直接拿 [`examples/unit-04-layering-jpa`](../unit-04-layering-jpa) 做同樣的 Product CRUD，但改用 Spring Boot + Spring Data JPA——可以現場對照：從這裡到 Spring Boot，又少寫了哪些程式碼（容器組裝、內嵌伺服器設定、資料庫初始化）。
