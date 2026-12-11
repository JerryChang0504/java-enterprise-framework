# Examples 建置規則

## 給學員：怎麼使用 examples/

1. 先看自己要上的單元，打開該範例的 `README.md`，照「怎麼執行」跑起來。
2. 想確認程式有沒有壞，進到範例資料夾執行 `mvn test`（React 範例用 `npm test`），詳細步驟看範例的 `TESTING.md`；全部範例的測試指令與數量在下方[所有範例的測試總覽](#所有範例的測試總覽)。
3. 每個範例都是獨立專案，**請進到該範例資料夾內**執行指令。

下面的內容是「寫範例的人」要遵守的規則；只是上課的話，讀到「所有範例的測試總覽」就夠了。

本資料夾下每一個範例（`unit-NN-xxx/`、`unit-03-springmvc/exp-login-lab/`、`unit-05-thymeleaf/exp-book-lab/` 等）都必須是**獨立、可直接 clone 下來用 VS Code 打開並執行**的 Maven 專案，不依賴其他資料夾。

### 前置參考專案（非課程單元）

給從 J2EE 背景過來的學員準備了**兩個前置暖身對照專案**，都不是編號的課程單元，**不計入 96 小時的時數表**，用的都是跟 `unit-04-layering-jpa` 完全相同的 `Product` domain，組成一個三階段的教學階梯：

1. **`legacy-jsp-servlet-crud/`**：純 Servlet + JSP + 手寫 JDBC（`web.xml` 宣告式路由、內嵌 Tomcat 啟動），完全沒有 Spring。
2. **`legacy-spring-mvc-crud/`**：classic Spring Framework（IoC 容器、DI、`@Controller`、`JdbcTemplate`、XML 設定），**但不使用 Spring Boot**——容器組裝、內嵌伺服器啟動、資料庫初始化都還是手動的。
3. **`unit-04-layering-jpa`**：Spring Boot + Spring Data JPA，容器與內嵌伺服器都被自動配置掉。

這三個專案刻意讓學員能依序對照：「完全手寫」→「Spring 框架解決了 DI／MVC／JdbcTemplate，但容器組裝與伺服器啟動還是手動」→「Spring Boot 連容器組裝、伺服器啟動、資料庫初始化都自動化」。因此下面大部分規則（Spring Boot 版本基準、`com.juitlearn.example.<unitNN>` 套件命名等）**不適用**於這兩個前置專案的資料夾，這是刻意的例外，不是遺漏。

### 補充範例（非課程單元）

有兩個補充範例，都不計入 96 小時，且都是 Spring Security + Thymeleaf + Spring Data JPA 的登入類範例：

- **`supplementary-google-oauth2-login/`**：Google OAuth2／OIDC 登入，講義在 `docs/supplementary/google-oauth2-login/`。
- **`supplementary-totp-2fa/`**：帳號密碼 + TOTP 雙因素認證，講義在 `docs/supplementary/totp-2fa/`。資料庫為 `totp_demo`，沒有外部金鑰，只需要資料庫密碼（同樣用環境變數或被忽略的 `config/application.properties`，範本 `config/application.properties.example`）；初始使用者由 `DataInitializer` 在啟動時建立（BCrypt 雜湊無法寫死在 SQL 腳本）。

這兩個範例共通的刻意例外：

- **資料庫預設用 MySQL，不是 H2**（登入使用者與登入紀錄要真的寫進 MySQL）：SQL 放在 `sql/mysql/`，由 `spring.sql.init` 在啟動時執行 `schema.sql`（DROP + CREATE）與 `data.sql`（初始測試資料），應用關閉時由 `DatabaseShutdownCleaner` 執行 `drop.sql` 刪表。學員只需先建立資料庫 `google_login_demo`。
- **金鑰不進版控**：`application.properties` 只放 `${GOOGLE_CLIENT_ID:...}` 這類 placeholder；真實值用環境變數（`GOOGLE_CLIENT_ID`、`GOOGLE_CLIENT_SECRET`、`DB_USERNAME`、`DB_PASSWORD`），或放在被 `.gitignore` 忽略的 `config/application.properties`（範本 `config/application.properties.example`，Spring Boot 自動讀取工作目錄下的 `config/`）。優先順序：環境變數 > `config/` 檔 > placeholder。
- 因為需要 MySQL，CI 用獨立的 `maven-mysql-example` job（service container）而不是 `maven-examples` matrix。

其餘規則（Lombok、springdoc、Javadoc、`StartupLinkPrinter`、只用 `application.properties`）照常適用。

## 固定規則

1. **每個範例都是一個完整的 Maven 專案**，至少包含：
   ```text
   unit-NN-xxx/
   ├─ pom.xml
   ├─ src/main/java/com/juitlearn/example/unitNN/
   │  └─ UnitNNApplication.java     # @SpringBootApplication 進入點
   ├─ src/main/resources/
   │  └─ application.properties
   └─ README.md                      # 這個範例在示範什麼、怎麼執行
   ```
2. **版本基準統一**：JDK 17、Spring Boot 3.5.x（`spring-boot-starter-parent`）、Maven 3.6.3+。所有範例的 `pom.xml` 都從同一套版本基準出發，不同範例只差在加的 starter 依賴不同。
3. **套件命名**：`com.juitlearn.example.<unitNN>`，與 `capstone-backend` 用的 `com.juitlearn.capstone` 區分開來，避免學員搞混「這是範例」還是「這是期末專案」。
4. **用 VS Code 開啟即可執行**：裝好 Extension Pack for Java 後，開啟任一 `unit-NN-xxx/` 資料夾，VS Code 會自動偵測 `pom.xml` 並在 `UnitNNApplication.java` 上方顯示 `Run` / `Debug` 按鈕；或在終端機下 `mvn spring-boot:run` 也可以。
5. **每個範例的 README.md** 固定包含「這個範例示範什麼」「怎麼執行」「對應講義」三段，`對應講義` 連回 `docs/unit-NN-xxx/README.md`。
6. **資料庫型範例預設用 H2（in-memory）**，不要求學員先裝 MySQL/Oracle 才能跑範例；需要串接真實資料庫的教學另外在 `docs/appendix/` 說明。
7. **不要把多個單元的程式碼混在同一個 Maven 專案裡**——每堂課獨立一個可執行專案，學員可以單獨 clone/複製其中一個資料夾出去用，不會抓到不相干的依賴。
8. 有資料表的範例在 `src/main/resources/sql/{h2,mysql,oracle}/` 底下備有三種資料庫的 DDL/DML，預設跑 H2，`mysql`/`oracle` Spring profile 可切換。
9. `unit-03-springmvc`（含 `exp-login-lab`）、`unit-04-layering-jpa`、`unit-06-restful-api`、`unit-07-db-access`、`unit-08-transaction` 這幾個範例除了 REST API，也各自提供一個 **JSP 前端畫面**（`war` packaging + JSP／JSTL），讓學員可以直接用瀏覽器操作，而不是只能呼叫 API。這幾個專案必須用 `mvn spring-boot:run` 或在 VS Code 直接執行主程式查看，**不能**用打包後的可執行 jar/war 直接跑——JSP 在可執行 jar/war 中無法運作，這是 Spring Boot 的已知限制。每個有 JSP 畫面的範例（含兩個前置參考專案 `legacy-jsp-servlet-crud`、`legacy-spring-mvc-crud`）都要在 `src/main/webapp/css/style.css`（放在 `WEB-INF` 外，才能用 URL 直接載入）準備一份簡單美化樣式（卡片版面、按鈕、表格、表單、成功／錯誤提示框），用 `<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">` 引入，不要只留瀏覽器預設樣式；各專案的 CSS 各自獨立維護（符合規則 1 的獨立性），不互相引用。
10. 如果這個範例有對外的 REST API（`@RestController`），**從 unit-06b-swagger 之後的範例都要加上 `springdoc-openapi-starter-webmvc-ui`** 並補上基本 Swagger 註解（至少 `@Tag` + 每個端點的 `@Operation`），讓範例啟動後都能直接開 `/swagger-ui.html` 查看與測試 API；純 JSP 畫面用的 `@Controller`（回傳 HTML，非 JSON）不需要加這些註解。目前已套用：`unit-06-restful-api`（完整示範，含 DTO 的 `@Schema`）、`unit-06c-testing`、`unit-07-db-access`、`unit-08-transaction`、`unit-08b-security-jwt`（含 Bearer token 設定）、`unit-09-aop`。`unit-04-layering-jpa` 因早於 unit-06b，不在此規則範圍內。
11. **程式碼註解規範**：每個類別（`Controller`／`Service`／`Repository`／`Entity`／DTO／`Config`／`@SpringBootApplication` 進入點等）最上方都要有 Javadoc 說明這個類別的用途；每個方法（含 `private`）都要有 Javadoc，說明功能，並視情況補上 `@param`、`@return`（`void` 方法不用寫 `@return`）；Entity／DTO 這類「使用物件」的每個欄位也要有一行註解說明代表什麼意思。例如：

   ```java
   /**
    * 會員資料存取物件（Entity）。
    * 對應資料庫的 member 資料表。
    */
   @Entity
   public class Member {

       /** 會員主鍵（自動遞增）。 */
       @Id
       @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       /** 會員姓名。 */
       private String name;
   }

   /**
    * 依 Email 查詢會員。
    *
    * @param email 要查詢的 Email
    * @return 符合的會員；若找不到則回傳 Optional.empty()
    */
   public Optional<Member> findByEmail(String email) { ... }
   ```
12. **從 `unit-03b-lombok` 開始，範例裡的 Entity／DTO／POJO 都要用 Lombok 註解撰寫**（`@Getter`/`@Setter`/`@NoArgsConstructor`/`@AllArgsConstructor`，DTO／純 POJO 可視需要加 `@Builder`／`@Data`），不要再手寫樣板的 getter/setter/建構子。JPA Entity 避免直接用 `@Data`——它一併產生的 `equals()`/`hashCode()`/`toString()` 在關聯延遲載入（lazy loading）下容易誤判或意外觸發查詢，改用 `@Getter`+`@Setter`+`@NoArgsConstructor`+`@AllArgsConstructor` 組合。目前已套用：`unit-04-layering-jpa`（`Product`）、`unit-05-thymeleaf/exp-book-lab`（`Book`）、`unit-06-restful-api`（`Member`）、`unit-06b-swagger`（`Task`）、`unit-07-db-access`（`Customer`）、`unit-06c-testing`（`Member`）、`unit-08-transaction`（`Account`）、`unit-08b-security-jwt`（`AppUser`、`Member`）、`unit-10-spring-batch`（`MemberRecord`）。`unit-01`～`unit-03` 因早於 unit-03b，不在此規則範圍內（可自由練習改寫，非強制）。
13. **每個 Spring Boot 範例只用 `application.properties`**（含 `application-mysql.properties`／`application-oracle.properties` 等 profile 檔），**不要再附 `application.yml`**。本課程原本每個範例同時維護 `.yml` 與 `.properties` 兩份（Spring Boot 同一位置同時讀到兩種格式時 `.properties` 會蓋過 `.yml` 的同名設定），但兩份檔案各自獨立、沒有單一事實來源，容易長期不同步，所以後來把 `.yml` 全部拿掉，只留下實際生效的 `.properties`。YAML／Properties 的語法對照教材仍保留在 `docs/appendix/yaml-vs-properties/README.md`，純作參考用。前置參考專案（`legacy-jsp-servlet-crud`、`legacy-spring-mvc-crud`）不是 Spring Boot 專案，從一開始就沒有 `application.yml`，不適用這條規則。
14. **每個有 Web 畫面／端點的 Spring Boot 範例，啟動完成後要在 terminal 印出入口頁面連結**：在 `config/` 套件下放一個 `StartupLinkPrinter`（`@Component`，實作 `ApplicationListener<WebServerInitializedEvent>`），用事件取得內嵌 Tomcat 實際的連接埠，印出 `http://localhost:<port><入口路徑>`（有 springdoc 的範例多印一行 Swagger UI），學員在 VS Code／終端機直接點擊即可開啟。純 console 範例（`unit-01-spring-intro`、`unit-10-spring-batch`）沒有 Web，不需要。兩個前置參考專案（`legacy-jsp-servlet-crud`、`legacy-spring-mvc-crud`）本來就在 `Main.java` 啟動後自行印出連結；React 範例由 Vite（`npm run dev`／`npm run preview`）自己印出 Local 網址，不用另外處理。

## 所有範例的測試總覽

每個範例都附有自動化測試與一份 `TESTING.md`（測試範圍圖、測試流程圖、逐步操作與預期結果、「故意弄壞一行程式」驗證實驗、失敗排查）。在範例資料夾內執行下表的指令即可。

| 範例 | 測試指令 | 測試數 | 測試流程說明 |
|---|---|---|---|
| `unit-01-spring-intro` | `mvn test` | 3 | [TESTING.md](unit-01-spring-intro/TESTING.md) |
| `unit-02-springboot-intro` | `mvn test` | 2 | [TESTING.md](unit-02-springboot-intro/TESTING.md) |
| `unit-03-springmvc` | `mvn test` | 2 | [TESTING.md](unit-03-springmvc/TESTING.md) |
| `unit-03-springmvc/exp-login-lab` | `mvn test` | 5 | [TESTING.md](unit-03-springmvc/exp-login-lab/TESTING.md) |
| `unit-03b-lombok` | `mvn test` | 4 | [TESTING.md](unit-03b-lombok/TESTING.md) |
| `unit-04-layering-jpa` | `mvn test` | 5 | [TESTING.md](unit-04-layering-jpa/TESTING.md) |
| `unit-05-thymeleaf` | `mvn test` | 2 | [TESTING.md](unit-05-thymeleaf/TESTING.md) |
| `unit-05-thymeleaf/exp-book-lab` | `mvn test` | 4 | [TESTING.md](unit-05-thymeleaf/exp-book-lab/TESTING.md) |
| `unit-06-restful-api` | `mvn test` | 5 | [TESTING.md](unit-06-restful-api/TESTING.md) |
| `unit-06b-swagger` | `mvn test` | 4 | [TESTING.md](unit-06b-swagger/TESTING.md) |
| `unit-06c-testing` | `mvn test` | 23（20 個方法，含 1 個參數化） | [TESTING.md](unit-06c-testing/TESTING.md) |
| `unit-07-db-access` | `mvn test` | 4 | [TESTING.md](unit-07-db-access/TESTING.md) |
| `unit-08-transaction` | `mvn test` | 5 | [TESTING.md](unit-08-transaction/TESTING.md) |
| `unit-08b-security-jwt` | `mvn test` | 13 | [TESTING.md](unit-08b-security-jwt/TESTING.md) |
| `unit-09-aop` | `mvn test` | 3 | [TESTING.md](unit-09-aop/TESTING.md) |
| `unit-10-spring-batch` | `mvn test` | 3 | [TESTING.md](unit-10-spring-batch/TESTING.md) |
| `legacy-jsp-servlet-crud` | `mvn test` | 4 | [TESTING.md](legacy-jsp-servlet-crud/TESTING.md) |
| `legacy-spring-mvc-crud` | `mvn test` | 4 | [TESTING.md](legacy-spring-mvc-crud/TESTING.md) |
| `supplementary-google-oauth2-login` | `mvn test` | 5 | [TESTING.md](supplementary-google-oauth2-login/TESTING.md) |
| `supplementary-totp-2fa` | `mvn test` | 5 | [TESTING.md](supplementary-totp-2fa/TESTING.md) |
| `unit-11-react-env-setup` | `npm test` | 2 | [TESTING.md](unit-11-react-env-setup/TESTING.md) |
| `unit-12-react-basics` | `npm test` | 4 | [TESTING.md](unit-12-react-basics/TESTING.md) |
| `unit-13-react-state-events` | `npm test` | 5 | [TESTING.md](unit-13-react-state-events/TESTING.md) |
| `unit-14-react-hooks` | `npm test` | 5 | [TESTING.md](unit-14-react-hooks/TESTING.md) |
| `unit-15-react-router` | `npm test` | 6 | [TESTING.md](unit-15-react-router/TESTING.md) |
| `unit-16-react-context` | `npm test` | 4 | [TESTING.md](unit-16-react-context/TESTING.md) |
| `unit-17-react-api-integration` | `npm test` | 8 | [TESTING.md](unit-17-react-api-integration/TESTING.md) |
| `unit-17b-shop-frontend` | `npm test` | 24 | [TESTING.md](unit-17b-shop-frontend/TESTING.md) |
| `unit-17c-shop-backend` | `mvn test` | 20 | [TESTING.md](unit-17c-shop-backend/TESTING.md) |
| `unit-18-react-build-deploy` | `npm test` | 5 | [TESTING.md](unit-18-react-build-deploy/TESTING.md) |
| `unit-18-container-deploy` | `backend: mvn test／frontend: npm test` | 14 | [TESTING.md](unit-18-container-deploy/TESTING.md) |

測試慣例：Maven 範例使用 `spring-boot-starter-test`（JUnit 5、Mockito、AssertJ、MockMvc），預設用 H2 記憶體資料庫，不需另外安裝資料庫；React 範例使用 Vitest + jsdom + React Testing Library，執行 `npm test`（`package.json` 有 `test` 腳本，`src/setupTests.js` 負責載入 jest-dom 並在每個測試後清理畫面）。JSP 畫面無法由 MockMvc 渲染，測試改驗證 view 名稱與 model。

## 新增範例時的檢查清單（Maven／Spring Boot 範例）

- [ ] `pom.xml` 可以單獨被識別為一個 Maven 專案（`groupId`/`artifactId`/`version` 都有填）
- [ ] 有一個可以直接執行的 `@SpringBootApplication` 進入點
- [ ] `README.md` 有寫「怎麼執行」
- [ ] 沒有引用到 `examples/` 以外的程式碼
- [ ] 若有對外 REST API，從 unit-06b 之後的範例要加上 `springdoc-openapi-starter-webmvc-ui` 並補上基本 Swagger 註解
- [ ] 每個類別、每個方法都有 Javadoc；Entity／DTO 的每個欄位都有一行註解說明
- [ ] 若有 Entity／DTO／POJO，從 unit-03b 之後的範例要用 Lombok 註解撰寫，不手寫樣板 getter/setter/建構子
- [ ] 只有 `application.properties`（含 profile 檔），沒有 `application.yml`
- [ ] 有 Web 端點的範例有 `StartupLinkPrinter`，啟動後會在 terminal 印出入口頁面連結
- [ ] 已加進 `.github/workflows/examples-smoke-test.yml` 的 Maven matrix 清單（`maven-examples` job），讓 CI 自動跑 `mvn test`、`mvn compile` + 啟動 smoke test
- [ ] 有自動化測試與 `TESTING.md`（圖＋文字＋操作步驟），並加進上方「所有範例的測試總覽」表

## React 範例建置規則（unit-11～18）

本資料夾下 `unit-11-react-env-setup/` 到 `unit-18-react-build-deploy/` 是 React 前端課程的範例，規則與上面的 Maven 範例平行、精神一致：**每個範例都是一個獨立、可直接 clone 下來執行的 Vite + React 專案**，不依賴其他資料夾。

1. **版本基準統一**：Node.js 20 LTS、套件管理工具用 npm、建置工具用 Vite，React 18（函式型元件 + Hooks，不使用 Class Component）。
2. **每個範例都是一個完整的 Vite 專案**，至少包含：
   ```text
   unit-NN-xxx/
   ├─ package.json       # scripts: dev / build / preview
   ├─ vite.config.js
   ├─ index.html
   ├─ src/
   │  ├─ main.jsx
   │  └─ App.jsx
   └─ README.md           # 這個範例在示範什麼、怎麼執行、對應講義
   ```
3. **安裝與執行**：`npm install && npm run dev`（開發伺服器，預設 `http://localhost:5173`）；需要打包驗證時用 `npm run build && npm run preview`。
4. **套件命名**：資料夾／`package.json` 的 `name` 統一用 `unit-NN-<slug>`（例如 `unit-13-react-state-events`），與 Maven 範例的 `com.juitlearn.example.<unitNN>` 命名精神一致，方便對照。
5. **不要把多個單元的程式碼混在同一個 Vite 專案裡**——每堂課獨立一個可執行專案，沒有 `node_modules` 以外的共用程式碼，學員可以單獨複製其中一個資料夾出去用。
6. 需要串接本課程後端 API 的範例（`unit-17-react-api-integration`）用 `.env` / `import.meta.env.VITE_API_BASE_URL` 管理後端網址，不寫死在程式碼中；對應的後端範例已開放 CORS（見 `unit-06-restful-api` 的 `WebConfig`）。
7. **程式碼註解規範**：與 Java 範例精神一致。每個元件（Component）、自訂 Hook、工具函式最上方都要有 JSDoc 說明用途；函式／Hook 要補上 `@param`、`@returns`；重要的「使用物件」（props 的形狀、state 物件、Context 的 value 物件）也要用 JSDoc 或行內註解說明欄位意義。例如：

   ```jsx
   /**
    * 待辦事項卡片元件。
    * @param {Object} props
    * @param {{id: number, title: string, done: boolean}} props.todo - 單筆待辦事項物件
    * @param {(id: number) => void} props.onToggle - 切換完成狀態的 callback
    */
   function TodoItem({ todo, onToggle }) { ... }

   /**
    * 自訂 Hook：封裝 API 呼叫的 loading／error／data 狀態。
    * @param {string} url - 要呼叫的 API 路徑
    * @returns {{data: any, loading: boolean, error: Error|null}}
    */
   function useFetch(url) { ... }
   ```

### 新增範例時的檢查清單（React 範例）

- [ ] `package.json` 的 `name` 與資料夾名稱一致，`dev`/`build`/`preview` 腳本齊全
- [ ] 有一個可以直接 `npm run dev` 看到畫面的進入點
- [ ] `README.md` 有寫「怎麼執行」
- [ ] 沒有引用到 `examples/` 以外的程式碼或共用 `node_modules`
- [ ] 每個元件／Hook／工具函式都有 JSDoc；重要的 props／state／Context 物件都有欄位說明
- [ ] 已加進 `.github/workflows/examples-smoke-test.yml` 的 React matrix 清單（`react-examples` job），讓 CI 自動跑 `npm test`、`npm run build` + `npm run preview` 啟動 smoke test
- [ ] `package.json` 有 `test` 腳本（Vitest），並有 `TESTING.md`（圖＋文字＋操作步驟），加進「所有範例的測試總覽」表

## 容器化範例（unit-18-container-deploy）

`unit-18-container-deploy/` 是刻意的例外：它不是單一 Maven 或 Vite 專案，而是「前端＋後端＋資料庫」的 `docker compose` 組合，**不計入 96 小時時數**，與其他範例仍保持獨立（不引用 `examples/` 以外的程式碼）。

- 結構：`backend/`（Spring Boot 3.5 + Lombok + springdoc + MySQL，仍遵守 Javadoc／`StartupLinkPrinter`／只用 `application.properties` 等規則）、`frontend/`（Vite + React 18，規則同 React 範例）、`db/mysql/`（compose 掛載給 MySQL 容器的初始化 SQL）、`docker-compose.yml`。
- **clone 即跑**：所有設定用 `${變數:-預設值}`，不需建立 `.env`；`.env.example` 只在要改密碼／埠號時使用。
- 例外一：`frontend/` **有 commit `package-lock.json`**（Dockerfile 用 `npm ci` 讓映像建置可重現）；其他 React 範例仍不提供 lockfile。
- 例外二：`backend/` 另有 `h2` profile（`mvn spring-boot:run -Dspring-boot.run.profiles=h2`）供沒裝 Docker 時開發；`sql/h2/` 內容與 `db/mysql/` 相同。
- 例外三：本範例的測試分三層（後端 `mvn test`、前端 `npm test`、compose 冒煙測試），`TESTING.md` 一併說明；測試用的 `package-lock.json` 也只有這個範例有。
- CI：不在 `maven-examples`／`react-examples` matrix，由獨立的 `container-example` job 負責（跑測試、`docker compose up --build --wait`、檢查前端與經過 nginx 轉送的 API）。

## 自動化測試（CI）

`.github/workflows/examples-smoke-test.yml` 對 matrix 清單裡的每個範例做「至少能正常啟動」的自動化檢查：

- **Maven 範例**：先跑 `mvn test`（含 `exp-*` 實驗專案），再 `mvn compile` 編譯成功後，用對應指令啟動（`spring-boot-maven-plugin` 存在就跑 `mvn spring-boot:run`，否則跑 `mvn compile exec:java`——涵蓋兩個不是 Spring Boot 的 legacy 基準專案），接著在 60 秒內持續對 `http://localhost:8080/` 發 HTTP 請求，只要有任何回應（不論狀態碼）就視為啟動成功。
  - **例外**：如果這個範例是 Spring Boot 專案（有 `spring-boot-maven-plugin`）但**沒有** `spring-boot-starter-web` 依賴（例如 `unit-01-spring-intro`、`unit-10-spring-batch` 這種純 `CommandLineRunner`／Spring Batch Job，沒有內嵌伺服器、跑完本來就會自己結束的範例），CI 會改成看「能不能在 60 秒內正常結束（exit code 0）」，而不是去等一個永遠不會出現的 HTTP 回應——新增這類範例不用額外設定，CI 會自動用 `grep pom.xml` 判斷。
- **需要資料庫的範例**（`supplementary-google-oauth2-login`、`supplementary-totp-2fa`）：放在獨立的 `maven-mysql-example` job（自己的 matrix，每個範例帶自己的資料庫名稱），以 MySQL service container 提供資料庫，流程與上面相同（`mvn compile` → `spring-boot:run` → 60 秒內回應檢查）。
- **React 範例**：先跑 `npm test`，再 `npm run build` 成功後，跑 `npm run preview` 並在 40 秒內對 `http://localhost:4173/` 做同樣的 HTTP 回應檢查。因為 React 範例都沒有 commit `package-lock.json`，`actions/setup-node` 沒有開 npm 依賴快取（開了會因為找不到 lockfile 直接報錯讓這個 step 失敗）。

GitHub Actions runner 有完整對外網路，所以這是整個專案第一個真的連得到 Maven Central／npm registry、能做到實際編譯與啟動驗證的環境（平常開發用的 sandbox 連不到外網，只能等這裡才算真正驗證過）。失敗時會把啟動過程的 log 存成 workflow artifact，方便除錯。
- **容器化範例**：`unit-18-container-deploy` 由獨立的 `container-example` job 驗證——後端 `mvn test`、前端 `npm ci && npm test`，再用 `docker compose up --build --wait` 啟動全部服務，確認 `http://localhost:3000/` 與經 nginx 轉送的 `/api/products` 都有正常回應，最後 `docker compose down -v`。
