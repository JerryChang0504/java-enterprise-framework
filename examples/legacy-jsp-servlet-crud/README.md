# legacy-jsp-servlet-crud

**前置參考專案，不是課程單元**——這個專案代表「傳統 J2EE 開發方式」：Servlet + JSP + 手寫 JDBC，**完全不使用 Spring**（本 repo 唯一一個不是 Spring Boot 的範例），目的是當作後面切換到 Spring MVC 的對照基準。

它示範的是跟 [`examples/unit-04-layering-jpa`](../unit-04-layering-jpa) **完全相同的 Product CRUD（id／name／price）**，刻意用同一個資料模型，方便直接並排比較「以前怎麼寫」跟「用 Spring MVC + Spring Data JPA 之後怎麼寫」。

> 這裡用的是現代的 `jakarta.servlet.*` 命名空間（Jakarta EE 9+ / Servlet 6.0），而不是老 J2EE 時代的 `javax.servlet.*`——這本身也是一個教學點：為了跟本 repo 其他範例共用一致的 Tomcat 10.1.x／Jakarta 命名空間，傳統寫法也要先完成這一步搬遷，這通常是企業真的要把老專案「升級」到新 Java 版本時第一個會遇到的事。

## 建議閱讀順序

| 步驟 | 章節 | 目的 |
|------|------|------|
| 1 | [這個範例示範什麼](#這個範例示範什麼) | 知道要學什麼 |
| 2 | [專案架構](#專案架構) | 先有整體地圖：有哪些檔案、各自負責什麼 |
| 3 | [怎麼執行](#怎麼執行) | 先把它跑起來，親眼看到結果 |
| 4 | [程式流程](#程式流程) | 看懂「啟動」與「一次請求」是怎麼跑的 |
| 5 | [核心概念](#核心概念) | 逐一理解 `web.xml`、`WEB-INF`、JDBC／H2 設定 |
| 6 | [畫面與靜態資源](#畫面與靜態資源) | JSP 與 CSS 的放置位置為何不同 |
| 7 | [延伸：改接 MySQL](#延伸改接-mysql) | 實際動手換資料庫，體會「手寫 JDBC」要改哪些地方 |

## 這個範例示範什麼

- **沒有框架**：沒有 Spring IoC 容器、沒有 DI、沒有自動配置。`ProductServlet` 自己 `new` 一個 `ProductDao`，`web.xml` 用宣告式 XML 把 URL 對應到 Servlet。
- **手寫 JDBC**：`ProductDao` 每個方法都自己開 `Connection`、自己寫 SQL、自己 `try-with-resources` 關閉資源，沒有連線池、沒有 ORM。
- **手動路由與轉發**：`ProductServlet` 的 `doGet`/`doPost` 自己依 `action` 參數判斷要做什麼，自己呼叫 `RequestDispatcher.forward(...)` 轉給 JSP，寫入資料後自己 `sendRedirect` 回列表頁（Post/Redirect/Get）。
- **內嵌 Tomcat 啟動**：為了保持「clone 下來就能跑」，`Main.java` 用程式碼內嵌一個 Tomcat（而不是要求你另外裝、設定一個外部 Tomcat 容器），這部分是這個範例唯一比較「現代」的地方。

## 專案架構

### 分層與職責

```mermaid
flowchart LR
    B[瀏覽器]

    subgraph T[內嵌 Tomcat（Main 啟動）]
        W[web.xml<br/>URL → Servlet 對照]
        S[ProductServlet<br/>Controller／路由]
        J[JSP<br/>View／畫面]
        ST[css/style.css<br/>靜態資源]
    end

    subgraph D[資料層]
        DAO[ProductDao<br/>手寫 JDBC]
        U[JdbcUtil<br/>連線設定]
        M[Product<br/>Model]
        H[(H2 in-memory)]
    end

    B -->|HTTP 請求| W --> S
    S -->|呼叫| DAO -->|getConnection| U --> H
    DAO -.回傳.-> M
    S -->|forward 並帶資料| J
    J -->|HTML| B
    B -->|載入 CSS| ST
```

| 層級 | 檔案 | 職責 |
|------|------|------|
| 啟動／容器 | [`Main.java`](src/main/java/com/juitlearn/example/legacy/Main.java) | 初始化 H2、啟動內嵌 Tomcat、掛載 webapp 與 class 檔 |
| 路由設定 | [`web.xml`](src/main/webapp/WEB-INF/web.xml) | 宣告 `/products` 對應到 `ProductServlet` |
| Controller | [`ProductServlet.java`](src/main/java/com/juitlearn/example/legacy/servlet/ProductServlet.java) | 依 `action` 參數分派、呼叫 DAO、轉發 JSP 或重導向 |
| View | [`productList.jsp`](src/main/webapp/WEB-INF/views/productList.jsp)、[`productForm.jsp`](src/main/webapp/WEB-INF/views/productForm.jsp) | 列表頁、新增／編輯共用表單頁 |
| 靜態資源 | [`css/style.css`](src/main/webapp/css/style.css) | 兩支 JSP 共用的樣式 |
| DAO | [`ProductDao.java`](src/main/java/com/juitlearn/example/legacy/dao/ProductDao.java) | 手寫 JDBC：SQL、`PreparedStatement`、資源關閉 |
| 連線工具 | [`JdbcUtil.java`](src/main/java/com/juitlearn/example/legacy/util/JdbcUtil.java) | 集中管理連線字串／帳號／密碼與 `getConnection()`，`Main` 與 `ProductDao` 共用 |
| Model | [`Product.java`](src/main/java/com/juitlearn/example/legacy/model/Product.java) | 商品資料物件（id／name／price） |
| 資料庫腳本 | [`sql/h2`](src/main/resources/sql/h2)、`sql/mysql`、`sql/oracle` | 建表與測試資料；預設只執行 H2 |

### 目錄結構

```
legacy-jsp-servlet-crud
├── pom.xml
└── src/main
    ├── java/com/juitlearn/example/legacy
    │   ├── Main.java                 啟動入口
    │   ├── servlet/ProductServlet.java
    │   ├── dao/ProductDao.java
    │   ├── util/JdbcUtil.java        連線設定與 getConnection()
    │   └── model/Product.java
    ├── resources/sql/{h2,mysql,oracle}/   schema.sql、data.sql
    └── webapp
        ├── css/style.css             靜態資源（瀏覽器可直接存取）
        └── WEB-INF                   容器保護區（瀏覽器無法直接存取）
            ├── web.xml
            └── views/productList.jsp、productForm.jsp
```

## 怎麼執行

這個專案 **不是** Spring Boot 專案，沒有 `mvn spring-boot:run`，用下面兩種方式擇一：

1. **在 VS Code 直接執行**：打開 `src/main/java/com/juitlearn/example/legacy/Main.java`，在 `public static void main` 上方按 `Run`。
2. **用 Maven 指令**：在這個資料夾下執行
   ```bash
   mvn compile exec:java
   ```

> 需要 JDK 17 以上，且 8080 埠沒被佔用。腳本與 `target/classes` 都用相對路徑，所以要在專案資料夾下啟動。

啟動後開瀏覽器到：

```
http://localhost:8080/products
```

可以新增、編輯、刪除商品，資料存在 H2 in-memory 資料庫（`sql/h2/schema.sql` + `sql/h2/data.sql` 啟動時會自動建表、灌測試資料，重啟後資料會重置）。`sql/mysql/`、`sql/oracle/` 底下是對應 MySQL／Oracle 的 DDL／DML，供需要接真實資料庫時參考，`Main.java` 預設只會執行 H2 的腳本。

## 程式流程

> 以下圖表使用 Mermaid 語法。GitHub 會直接渲染；VS Code 需安裝 **Markdown Preview Mermaid Support** 外掛才看得到。

### 1. 啟動流程（`Main`）

```mermaid
flowchart TD
    A[main 啟動] --> B[initDatabase<br/>連線 jdbc:h2:mem:legacydb]
    B --> C[執行 schema.sql 建表]
    C --> D[執行 data.sql 灌測試資料]
    D --> E[建立內嵌 Tomcat, port 8080]
    E --> F[addWebapp: 根目錄指向 src/main/webapp]
    F --> G[掛載 target/classes 到 WEB-INF/classes]
    G --> H[tomcat.start]
    H --> I[await 等待請求]
```

### 2. 請求處理流程（`ProductServlet` 手動分派）

```mermaid
flowchart TD
    U[瀏覽器] -->|GET /products| G{doGet<br/>action?}
    G -->|new| F1[showForm product=null]
    G -->|edit| F2[findById 後 showForm]
    G -->|其他| L[showList: findAll]
    F1 --> JF[forward productForm.jsp]
    F2 --> JF
    L --> JL[forward productList.jsp]

    U -->|POST /products| P{doPost<br/>action?}
    P -->|delete| D[productDao.deleteById]
    P -->|update| UP[productDao.update]
    P -->|其他| I[productDao.insert]
    D --> R[sendRedirect /products]
    UP --> R
    I --> R
    R -->|Post/Redirect/Get| U
```

### 3. 新增商品時序圖（跨層呼叫）

```mermaid
sequenceDiagram
    participant B as 瀏覽器
    participant S as ProductServlet
    participant D as ProductDao
    participant H as H2 資料庫
    participant J as productList.jsp

    B->>S: POST /products (name, price)
    S->>D: insert(product)
    D->>H: INSERT INTO ...
    H-->>D: OK
    S-->>B: 302 redirect /products
    B->>S: GET /products
    S->>D: findAll()
    D->>H: SELECT ...
    H-->>D: ResultSet
    D-->>S: List<Product>
    S->>J: forward (request 屬性 products)
    J-->>B: HTML 列表
```

## 核心概念

### web.xml 的用途

[`src/main/webapp/WEB-INF/web.xml`](src/main/webapp/WEB-INF/web.xml) 是傳統 Java Web 應用的**部署描述檔（Deployment Descriptor）**，Tomcat 啟動 webapp 時會讀它，用宣告式 XML 告訴容器「有哪些 Servlet、對應哪些 URL」。這個專案只用到最基本的兩段設定：

```xml
<servlet>
    <servlet-name>ProductServlet</servlet-name>
    <servlet-class>com.juitlearn.example.legacy.servlet.ProductServlet</servlet-class>
</servlet>

<servlet-mapping>
    <servlet-name>ProductServlet</servlet-name>
    <url-pattern>/products</url-pattern>
</servlet-mapping>
```

| 元素 | 作用 |
|------|------|
| `<web-app version="6.0">` | 宣告遵循 Servlet 6.0／Jakarta EE 9+ 規格，與 Tomcat 10.1.x 對應 |
| `<display-name>` | webapp 的顯示名稱（僅供管理工具顯示） |
| `<servlet>` | **註冊** Servlet：替 `ProductServlet` 類別取一個名字，容器會負責 `new` 並管理它的生命週期 |
| `<servlet-mapping>` | **路由**：把 URL `/products` 對應到上面註冊的 Servlet |

**請求怎麼找到 Servlet**：瀏覽器請求 `http://localhost:8080/products` → Tomcat 依 `<url-pattern>` 比對到 `ProductServlet` → 依 HTTP 方法呼叫 `doGet` 或 `doPost`。

**對照 Spring MVC**：`web.xml` 做的事，在 Spring MVC 裡由 Controller 上的 `@RequestMapping`／`@GetMapping`／`@PostMapping` 取代，不再需要獨立的 XML 檔；Spring Boot 更連 `DispatcherServlet` 的註冊都自動完成。

> 補充：Servlet 3.0 之後也可以用 `@WebServlet("/products")` 註解取代 `web.xml`。這個範例刻意保留 XML 寫法，是為了呈現傳統 J2EE 的樣貌。

### 為什麼 JSP 要放在 WEB-INF

JSP 放在 `src/main/webapp/WEB-INF/views/` 底下，而不是 `webapp/` 根目錄，是刻意的：**`WEB-INF` 底下的檔案，瀏覽器無法用 URL 直接存取**，這是 Servlet 規格規定的容器保護區。

- 請求 `http://localhost:8080/WEB-INF/views/productList.jsp` 會得到 404。
- 若 JSP 放在 `webapp/` 根目錄，瀏覽器可以直接請求它，繞過 Servlet 直接執行。

這個專案的 JSP 依賴 Servlet 先準備資料（例如 `showList` 先把 `products` 放進 request 屬性）。JSP 若能被直接存取，會在沒有資料的情況下執行而出錯，使用者也能跳過 Servlet 的流程直接開啟表單頁。

放進 `WEB-INF` 之後，JSP 只能被伺服器內部的 `RequestDispatcher.forward(...)` 轉發，唯一入口一定是 `/products` 的 Servlet，這就是 Front Controller 模式。

**對照 Spring MVC**：ViewResolver 常設定 `prefix=/WEB-INF/views/`、`suffix=.jsp`，原因相同。

### H2 資料庫設定在哪

這個專案沒有 `application.properties`，連線設定直接寫在 Java 程式碼裡：

| 位置 | 內容 |
|------|------|
| [`pom.xml`](pom.xml) | `com.h2database:h2:2.2.224` 依賴 |
| [`JdbcUtil.java`](src/main/java/com/juitlearn/example/legacy/util/JdbcUtil.java) | **唯一**的連線設定處：預設 `H2_URL = "jdbc:h2:mem:legacydb;DB_CLOSE_DELAY=-1"`，帳號 `sa`、密碼空字串；`getConnection()` 依 `DB_TYPE` 旗標用 `DriverManager` 每次新開一條連線（旗標也能切成 MySQL，見[延伸：改接 MySQL](#延伸改接-mysql)） |
| [`ProductDao.java`](src/main/java/com/juitlearn/example/legacy/dao/ProductDao.java) | 每個方法呼叫 `JdbcUtil.getConnection()` 取得連線，用完以 try-with-resources 關閉 |
| [`Main.java`](src/main/java/com/juitlearn/example/legacy/Main.java) `initDatabase()` | 啟動時同樣呼叫 `JdbcUtil.getConnection()`，依序執行 `schema.sql`、`data.sql` |

- `mem:legacydb` 表示 in-memory 資料庫，重啟後資料消失。
- `DB_CLOSE_DELAY=-1` 讓資料庫在 JVM 存活期間不會因為最後一條連線關閉而被刪除；少了它，`Main` 初始化完關掉連線，資料就沒了。
- 連線設定集中在 `JdbcUtil` 一處，換資料庫時只要改這個類別。這是傳統專案常見的手寫工具類別；Spring Boot 則由 `application.properties` 的 `spring.datasource.*` 加自動配置的 `DataSource` 取代它。

## 畫面與靜態資源

兩支 JSP 共用 [`css/style.css`](src/main/webapp/css/style.css)，用 `<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">` 載入。

**CSS 放在 `webapp/css/`，JSP 放在 `WEB-INF/views/`，位置刻意不同**：

| 類型 | 位置 | 瀏覽器能直接用 URL 存取？ | 原因 |
|------|------|---------------------------|------|
| JSP | `WEB-INF/views/` | 不行 | 需要 Servlet 先準備資料，只能被 forward |
| CSS／圖片／JS | `webapp/css/` 等 | 可以 | 是靜態檔，瀏覽器必須能直接下載 |

若把 CSS 也放進 `WEB-INF`，瀏覽器會拿到 404，頁面就沒有樣式。

## 延伸：改接 MySQL

程式已內建 H2／MySQL 兩套設定，用 [`JdbcUtil.java`](src/main/java/com/juitlearn/example/legacy/util/JdbcUtil.java) 頂端的 **`DB_TYPE` 旗標**切換，預設是 `h2`（免安裝）。

### 切換步驟

1. **準備 MySQL**：安裝並啟動 MySQL（預設 `localhost:3306`）。不必手動建資料庫，連線字串帶了 `createDatabaseIfNotExist=true`，會自動建立 `legacydb`。
2. **改帳號密碼**：打開 `JdbcUtil.java`，把 `MYSQL_USER`／`MYSQL_PASSWORD` 改成你自己的（預設密碼 `your-password` 只是佔位字串，連線會被拒絕）。
3. **切換旗標**，二擇一：

   | 方式 | 做法 |
   |------|------|
   | 啟動參數（不改程式碼） | `mvn compile exec:java -Ddb.type=mysql`；VS Code 則在 `launch.json` 的 `vmArgs` 加上 `-Ddb.type=mysql` |
   | 改程式碼 | 把 `System.getProperty("db.type", "h2")` 的預設值 `"h2"` 改成 `"mysql"` |

換回 H2 只要拿掉參數（或把預設值改回 `"h2"`）。

### 旗標一次切換了哪些東西

| 項目 | H2 | MySQL |
|------|----|-------|
| 連線字串／帳號／密碼 | `H2_*` 常數 | `MYSQL_*` 常數 |
| SQL 腳本資料夾 | `sql/h2/` | `sql/mysql/` |
| 驅動（`pom.xml`） | `h2` | `mysql-connector-j`（`runtime` 範圍，已預先加入） |
| 資料保留 | 重啟後消失（in-memory） | 重啟後保留 |

`ProductDao`、Servlet、JSP **完全不用動**：`ProductDao` 裡的 SQL 都是標準寫法（`SELECT`／`INSERT`／`UPDATE`／`DELETE` 加 `?` 參數），這是 DAO 分層的好處。JDBC 驅動由 `DriverManager` 自動載入，不必手寫 `Class.forName`。

### 注意事項

- **測試資料只灌一次**：MySQL 資料會保留，所以 `Main.initDatabase()` 只在 `product` 資料表是空的時候才執行 `data.sql`，避免每次啟動都重複新增。
- **密碼不要提交到版本庫**：範例為了教學直接寫在程式碼裡；正式專案應改由環境變數或設定檔提供。
- 連不上時的常見訊息：`Communications link failure` ＝ MySQL 沒啟動或埠不對；`Access denied` ＝ 帳號密碼錯誤。

**對照 Spring Boot**：只要改 `application.properties` 的 `spring.datasource.*` 並加驅動依賴，不用改任何 Java 程式碼，也不用自己寫腳本執行器與旗標。

## 測試

```bash
mvn test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/legacy-jsp-servlet-crud/README.md](../../docs/legacy-jsp-servlet-crud/README.md)

## 接下來

這個專案就是「以前」。接下來上課會先看 [`examples/legacy-spring-mvc-crud`](../legacy-spring-mvc-crud)，一樣是這個 `Product` CRUD，但換成 classic Spring Framework（IoC 容器、`@Controller`、`JdbcTemplate`）——不過還沒有 Spring Boot，容器組裝、內嵌伺服器啟動仍然是手動的，可以先看「Spring 框架本身解決了什麼」。之後再進到 [`examples/unit-04-layering-jpa`](../unit-04-layering-jpa)，改用 Spring Boot + Spring Data JPA 寫同一個 CRUD——這時候可以現場對照：少寫了哪些程式碼（連線管理、SQL、路由設定、容器組裝、伺服器啟動），哪些事框架（或 Spring Boot）自動幫你做掉了。
