# Java 企業框架實務

[![Examples Smoke Test](https://github.com/JerryChang0504/java-enterprise-framework/actions/workflows/examples-smoke-test.yml/badge.svg)](https://github.com/JerryChang0504/java-enterprise-framework/actions/workflows/examples-smoke-test.yml)

以 **Spring 技術棧**（Spring Framework、Spring Boot、Spring MVC、Spring Data JPA、MyBatis、AOP、Spring Batch）＋ **React 前端**為主軸的全端企業級開發課程，總時數 **96 小時**（32 堂，每堂 3 小時）。

本 Repository 為課程教材 Repo，內含講義、課堂範例、練習題，以及期末實作專案的入口文件。期末實作專案的程式碼放在另外兩個獨立 Repo：

- 後端：[capstone-backend](https://github.com/JerryChang0504/capstone-backend)
- 前端：[capstone-frontend](https://github.com/JerryChang0504/capstone-frontend)

## 目錄結構

```text
java-enterprise-framework/
├─ docs/
│  ├─ unit-00-env-setup/ ~ unit-18-react-build-deploy/   # 教學講義：逐單元說明文件（含 unit-03b-lombok、unit-06b-swagger、unit-18-container-deploy）
│  ├─ appendix/            # 附錄：DB 連線設定、MySQL／Oracle 安裝、Java 工具語法
│  └─ supplementary/       # 補充教材：設計模式、Stream API、Logger 等進階主題
├─ examples/       # 課堂範例：每個單元一個獨立、可直接 clone 執行的 Maven 或 Vite 專案，規則見 examples/README.md
├─ exercises/      # 把 96 小時課程排成 16 週（每週 6 小時）的實務練習計畫
└─ capstone-project/
   ├─ README.md    # 連結到 capstone-backend / capstone-frontend
   └─ docs/        # 專案規格、API 文件、ER 圖（前後端共用）
```

## 課程單元

| 階段 | 單元 | 主題 | 預估時數 |
|---|---|---|---|
| 環境與版控 | unit-00 | 環境設定、Git 介紹 | 6 小時（2 堂） |
| Spring 核心與 Boot | unit-01 ~ 02 | Spring 框架介紹、SpringBoot 介紹 | 6 小時（2 堂） |
| Web 層與模板引擎 | unit-03、unit-03b、unit-04 ~ 05 | SpringMVC（JSP）、**Lombok 安裝與實務應用**、專案分層與 JPA 連線、Thymeleaf | 18 小時（6 堂） |
| API 與資料存取 | unit-06、unit-06b、unit-07 | RESTful API、**API 文件化（Swagger／OpenAPI）**、資料庫操作技術（JdbcTemplate／Spring Data JPA／MyBatis 概覽） | 15 小時（5 堂） |
| 進階整合 | unit-08 ~ 10 | Transaction、AOP、Spring Batch（精簡版） | 9 小時（3 堂） |
| React 基礎與環境 | unit-11 ~ 13 | React 開發環境建置、JSX 與元件化思維、State／事件處理與表單 | 9 小時（3 堂） |
| Hooks 與路由 | unit-14 ~ 15 | Hooks 進階、React Router 路由管理 | 6 小時（2 堂） |
| 狀態管理與前後端整合 | unit-16 ~ 18 | Context API、串接後端 RESTful API、專案架構與部署基礎 | 12 小時（4 堂） |
| 前後端整合實作 | capstone | 需求確認、API 規格設計、前後端串接開發、部署與 Demo | 15 小時（5 堂） |
| **總計** | — | — | **96 小時（32 堂）** |

各單元對應的講義原始連結，請見 `docs/` 下各 `unit-NN/README.md`。

### 前置參考專案（不計入時數）

給 J2EE 背景學員的暖身對照，在正式進入 unit-03 SpringMVC 之前先看：

1. [`examples/legacy-jsp-servlet-crud`](examples/legacy-jsp-servlet-crud)：純 Servlet + JSP + 手寫 JDBC，完全沒有 Spring。
2. [`examples/legacy-spring-mvc-crud`](examples/legacy-spring-mvc-crud)：classic Spring Framework（IoC／DI／`@Controller`／`JdbcTemplate`），但不使用 Spring Boot。

兩者接續到 `unit-04-layering-jpa`（Spring Boot + Spring Data JPA），組成「手寫 → Spring 框架 → Spring Boot」的三階段教學階梯，細節見 [`examples/README.md`](examples/README.md)。

### 補充範例（不計入時數）

- [`examples/supplementary-google-oauth2-login`](examples/supplementary-google-oauth2-login)：Google OAuth2／OpenID Connect 登入（Spring Security + Thymeleaf + MySQL）。首次登入自動建立使用者並記錄登入紀錄；啟動時建表與載入初始資料、關閉時刪表。講義與規格書（流程圖、API、資料庫、Google OAuth 認證）見 [`docs/supplementary/google-oauth2-login`](docs/supplementary/google-oauth2-login/README.md)。
- [`examples/supplementary-totp-2fa`](examples/supplementary-totp-2fa)：TOTP 雙因素認證（Spring Security + Thymeleaf + MySQL）。帳號密碼登入後再輸入 Authenticator 的 6 位數動態碼；含綁定（QR Code）、錯誤次數上限與停用流程；啟動時建表與建立示範使用者、關閉時刪表。講義與規格書（流程圖、端點、資料庫、TOTP）見 [`docs/supplementary/totp-2fa`](docs/supplementary/totp-2fa/README.md)。

### 容器化實作範例（unit-18 延伸，不另計時數）

- [`examples/unit-18-container-deploy`](examples/unit-18-container-deploy)：**React + Spring Boot + MySQL**，三個容器用 `docker compose` 一次啟動。clone 後只要裝好 Docker，進入該資料夾執行 `docker compose up --build` 即可（不需要 JDK／Node／MySQL，也不需要 `.env`），細節與前置條件見該範例 README。講義見 [`docs/unit-18-container-deploy`](docs/unit-18-container-deploy/README.md)。

### 本課程的幾個貫穿規則

- **從 unit-03b 開始**：所有範例的 Entity／DTO／POJO 都改用 **Lombok**（`@Getter`/`@Setter`/`@NoArgsConstructor`/`@AllArgsConstructor`，視需要加 `@Builder`/`@Data`）撰寫，不再手寫樣板 getter/setter/建構子。
- **從 unit-06b 開始**：所有有對外 REST API 的範例都加上 `springdoc-openapi`，啟動後可直接開 `/swagger-ui.html` 測試 API。
- **unit-03（含 exp-login-lab）、unit-04、unit-06、unit-07、unit-08**：除了 REST API，也各自提供一個 **JSP 前端畫面**（`war` 打包 + JSTL），讓學員能直接用瀏覽器操作，不是只能呼叫 API。
- **所有範例**：每個類別都有 Javadoc／JSDoc 說明用途，每個方法都有標準註解，Entity／DTO／props／state 等「使用物件」也都有欄位說明，詳見 `examples/README.md` 的程式碼註解規範。

以上規則、每個範例的獨立專案結構與檢查清單，詳見 [`examples/README.md`](examples/README.md)。

## 每週實務練習

如果上課頻率是「一週一次、一次 6 小時」，上面的 96 小時／32 堂課程表可以剛好排成 **16 週**（每週 2 堂）。
`exercises/README.md` 已經把每週對應到哪些單元、以及當週該做的實務練習（都是延伸當週的 `examples/` 範例，
不是另一套獨立教材）整理成表格，詳見 [`exercises/README.md`](exercises/README.md)。

## 自動化測試（CI）

`.github/workflows/examples-smoke-test.yml` 會在每次 push／PR 時，對每個 Maven 範例先跑 `mvn test`（每個範例都有自動化測試與 `TESTING.md` 圖文測試說明，總表見 `examples/README.md`）再跑 `mvn compile` + 啟動後用 HTTP 請求確認「有正常回應」，對每個 React 範例先跑 `npm test` 再跑 `npm run build` + `npm run preview` 後做同樣的啟動確認，另外有一個 job 對 `unit-18-container-deploy` 跑後端／前端測試與 `docker compose up --build --wait` 的整體啟動確認——也就是本文件開頭提到的「至少確認可以正常啟動」的自動化檢查。這是整個專案第一個真的連得到 Maven Central／npm registry 的環境（開發用的 sandbox 連不到外網，只能等這裡才算真正驗證過建置結果）。新增範例時記得把它加進 workflow 的 matrix 清單，細節見 `examples/README.md`。

## 附錄（docs/appendix/）

- DB 連線設定
- 安裝 MySQL
- 安裝 Oracle
- Java 工具語法
- YAML 與 Properties 設定檔語法對照（範例現已只用 `.properties`，此文件純作語法參考）

## 補充教材（docs/supplementary/）

- 設計模式
- 物件之間的關聯
- Oracle 資料庫使用設定
- 資料驗證
- Java Stream API
- BigDecimal 使用方式
- Logger 日誌
- 專案環境分工與打包
- 圖片呈現方式
- Spring Data JPA 關聯資料
- Java HTTP 後端調用 API
- EC

## 環境需求

- JDK 17+（Spring Boot 3.x / Spring 6 要求）
- Maven 或 Gradle
- Node.js 20 LTS（供 unit-11 ~ 18 React 範例與期末前端專案使用，套件管理工具用 npm，建置工具用 Vite）
- IDE：**VS Code**（開發示範主力，含 Extension Pack for Java、Spring Boot Extension Pack、Lombok Annotations Support、原生 React/JS 支援）；另備 **Spring Tool Suite (STS)** 供 Eclipse 相容性示範，細節見 `docs/unit-00-env-setup/README.md`
