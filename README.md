# Java 企業框架實務

[![Examples Smoke Test](https://github.com/JerryChang0504/java-enterprise-framework/actions/workflows/examples-smoke-test.yml/badge.svg)](https://github.com/JerryChang0504/java-enterprise-framework/actions/workflows/examples-smoke-test.yml)

以 **Spring 技術棧**（Spring Framework、Spring Boot、Spring MVC、Spring Data JPA、Spring Security + JWT、AOP）＋ **React 前端** ＋ **Docker 容器化**為主軸的全端企業級開發課程，總時數 **96 小時**（32 堂，每堂 3 小時），最後以一個**個人完成的迷你電商專題**收尾。

這是課程教材 Repository：講義、可直接執行的課堂範例、每週練習，以及期末專題的規格文件都在這裡。

## 你會學到什麼

- 後端：Spring Boot 分層架構、JPA、RESTful API、Swagger 文件、Transaction、AOP、Spring Security + JWT、自動化測試
- 前端：React 18（Hooks、Router、Context）、串接後端 API、前端測試
- 交付：用 Docker／`docker compose` 一個指令啟動前端＋後端＋資料庫

> 適合已經學過 Java EE（Servlet／JSP）的學員；課程會用「手寫 → Spring 框架 → Spring Boot」的對照幫你從舊技術銜接過來。

## 開始之前：環境需求

- JDK 17+（Spring Boot 3.x / Spring 6 要求）
- Maven 3.6.3+
- Node.js 20 LTS（React 範例與期末前端使用，套件管理用 npm，建置工具用 Vite）
- Git
- Docker（只有 unit-18 容器化與期末專題驗收需要）
- IDE：**VS Code**（開發示範主力，含 Extension Pack for Java、Spring Boot Extension Pack、Lombok Annotations Support、原生 React/JS 支援）；另備 **Spring Tool Suite (STS)** 供 Eclipse 相容性示範，細節見 [`docs/unit-00-env-setup/README.md`](docs/unit-00-env-setup/README.md)

## 快速開始：5 分鐘跑起第一個範例

```bash
git clone https://github.com/JerryChang0504/java-enterprise-framework.git
cd java-enterprise-framework/examples/unit-02-springboot-intro
mvn spring-boot:run     # 啟動後，terminal 會印出可點擊的網址
mvn test                # 另開終端機：跑這個範例的自動化測試
```

每個範例都是**獨立專案**，請**進到該範例資料夾內**執行指令（不要在 repo 根目錄執行）。React 範例改用 `npm install && npm run dev`，測試用 `npm test`。

## 每個單元怎麼學

```mermaid
flowchart LR
    A["1. 讀講義<br/>docs/unit-NN"] --> B["2. 跑範例<br/>examples/unit-NN"]
    B --> C["3. 跑測試<br/>看 TESTING.md"]
    C --> D["4. 做本週練習<br/>exercises/README.md"]
    D --> E["5. 累積到期末專題<br/>capstone-project"]
```

1. **講義**：`docs/unit-NN-*/README.md`，先看學習目標與課堂重點。
2. **範例**：`examples/unit-NN-*/README.md`，照「怎麼執行」跑起來。
3. **測試**：每個範例都有 `TESTING.md`（流程圖＋逐步操作＋預期結果＋失敗排查），總表在 [`examples/README.md`](examples/README.md#所有範例的測試總覽)。
4. **練習**：每週一個，規格在 [`exercises/README.md`](exercises/README.md)。
5. **期末專題**：見下方。

## 課程地圖

總時數 96 小時＝32 堂；一週上課一次（一次 2 堂）共 **16 週**。每週做什麼見 [`exercises/README.md`](exercises/README.md)。

| 階段 | 單元 | 主題 | 堂數／時數 |
|---|---|---|---|
| 環境與版控 | unit-00 | 環境設定、Git（課前自學＋課堂示範） | 1 堂／3 小時 |
| Spring 核心與 Boot | unit-01 ~ 02 | Spring 框架介紹（IoC／DI）、Spring Boot 介紹 | 2 堂／6 小時 |
| Web 層與模板引擎 | unit-03、03b、04 ~ 05 | SpringMVC（JSP）、**Lombok**、專案分層與 JPA、Thymeleaf | 5 堂／15 小時 |
| API、文件、測試與資料存取 | unit-06、06b、**06c**、07 | RESTful API、**Swagger／OpenAPI**、**自動化測試（JUnit 5、Mockito、MockMvc）**、資料庫操作（以 Spring Data JPA 為主） | 6 堂／18 小時 |
| 交易、AOP 與安全 | unit-08、09、**08b** | Transaction、AOP、**Spring Security + JWT** | 4 堂／12 小時 |
| React 基礎與環境 | unit-11 ~ 13 | 開發環境建置、JSX 與元件化、State／事件／表單 | 3 堂／9 小時 |
| Hooks 與路由 | unit-14 ~ 15 | Hooks 進階、React Router | 2 堂／6 小時 |
| 狀態管理、整合與容器化 | unit-16 ~ 18 | Context API、串接後端 API、**容器化（Docker／compose）** | 4 堂／12 小時 |
| 期末專題 | capstone | 需求確認、後端、前端、容器化與 Demo | 5 堂／15 小時 |
| **總計** | — | — | **32 堂／96 小時** |

> 與舊版課表的差別（為了不增加時數而調整）：unit-00、unit-03、unit-07 各縮短 1 堂；Spring Batch（unit-10）改為補充教材；新增 unit-06c 測試與 unit-08b 安全，unit-18 改為容器化。細節見 [`exercises/README.md`](exercises/README.md)。
> unit-06c、unit-08b 都已提供講義與可執行範例（[`unit-06c-testing`](examples/unit-06c-testing)、[`unit-08b-security-jwt`](examples/unit-08b-security-jwt)）。期末專題前端另有參考實作 [`unit-17b-shop-frontend`](examples/unit-17b-shop-frontend)（7 個頁面、JWT 串接、內建假後端，講義 [`docs/unit-17b-shop-frontend`](docs/unit-17b-shop-frontend/README.md)），對應後端為 [`unit-17c-shop-backend`](examples/unit-17c-shop-backend)（Spring Boot + JWT + MySQL，講義 [`docs/unit-17c-shop-backend`](docs/unit-17c-shop-backend/README.md)）；前端用 `npm run dev` / `npm run dev:api` 切換假後端與真後端。unit-18 另有 `unit-18-react-build-deploy`（React 建置產物）可當作容器化前的暖身閱讀。

各單元講義的原始連結，請見 `docs/` 下各 `unit-NN/README.md`。

## 期末專題：迷你電商（個人完成）

- 規格（功能、ER 圖、API、測試要求、評分）：[`capstone-project/docs/spec.md`](capstone-project/docs/spec.md)
- 入口說明與程式碼 Repo：[`capstone-project/README.md`](capstone-project/README.md)
- 後端：[capstone-backend](https://github.com/JerryChang0504/capstone-backend)；前端：[capstone-frontend](https://github.com/JerryChang0504/capstone-frontend)
- 驗收：在乾淨環境執行 `docker compose up`，能從瀏覽器完成註冊、登入、下單；`mvn test`、`npm test` 通過。

## 本課程的幾個貫穿規則

- **從 unit-03b 開始**：Entity／DTO／POJO 都用 **Lombok**（`@Getter`/`@Setter`/`@NoArgsConstructor`/`@AllArgsConstructor`），不再手寫樣板程式。
- **從 unit-06b 開始**：有 REST API 的範例都附 Swagger，啟動後開 `/swagger-ui.html` 就能測 API。
- **每個範例都有測試**：用 `mvn test`／`npm test` 執行，`TESTING.md` 會教你怎麼跑、怎麼看結果、失敗時怎麼排查。
- **JSP 範例**（unit-03 含 exp-login-lab、unit-04、unit-06、unit-07、unit-08）：另有 JSP 畫面讓你直接用瀏覽器操作。
- **每個類別與方法都有說明註解**（Java 用 Javadoc，React 用 JSDoc），可以當作閱讀範例的導覽。

規則細節、獨立專案結構與新增範例的檢查清單，見 [`examples/README.md`](examples/README.md)。

## 目錄結構

```text
java-enterprise-framework/
├─ docs/
│  ├─ unit-00-env-setup/ ~ unit-18-*/   # 教學講義：逐單元說明（含 03b、06b、06c、08b、18-container-deploy）
│  ├─ appendix/            # 附錄：DB 連線設定、MySQL／Oracle 安裝、Java 工具語法
│  └─ supplementary/       # 補充教材：設計模式、Stream API、Logger 等進階主題
├─ examples/       # 課堂範例：每個單元一個獨立、可直接 clone 執行的 Maven 或 Vite 專案
├─ exercises/      # 16 週課表與每週實務練習（含規格）
└─ capstone-project/
   ├─ README.md    # 期末專題入口與前後端 Repo 連結
   └─ docs/        # 專案規格（spec.md）、之後的 API 文件、ER 圖
```

## 先修暖身與補充範例（不計入 96 小時）

### 前置參考專案：給 J2EE 背景的學員

在進入 unit-03 之前先看，用同一個 `Product` 題目對照三種寫法：

1. [`examples/legacy-jsp-servlet-crud`](examples/legacy-jsp-servlet-crud)：純 Servlet + JSP + 手寫 JDBC，完全沒有 Spring。
2. [`examples/legacy-spring-mvc-crud`](examples/legacy-spring-mvc-crud)：classic Spring Framework（IoC／DI／`@Controller`／`JdbcTemplate`），不使用 Spring Boot。
3. [`examples/unit-04-layering-jpa`](examples/unit-04-layering-jpa)：Spring Boot + Spring Data JPA。

### 容器化實作範例（unit-18）

- [`examples/unit-18-container-deploy`](examples/unit-18-container-deploy)：**React + Spring Boot + MySQL**，三個容器用 `docker compose` 一次啟動。clone 後只要裝好 Docker，進入該資料夾執行 `docker compose up --build`（不需要 JDK／Node／MySQL，也不需要 `.env`）。講義見 [`docs/unit-18-container-deploy`](docs/unit-18-container-deploy/README.md)。

### 補充範例

- [`examples/supplementary-google-oauth2-login`](examples/supplementary-google-oauth2-login)：Google OAuth2／OpenID Connect 登入（Spring Security + Thymeleaf + MySQL）。講義與規格書見 [`docs/supplementary/google-oauth2-login`](docs/supplementary/google-oauth2-login/README.md)。
- [`examples/supplementary-totp-2fa`](examples/supplementary-totp-2fa)：TOTP 雙因素認證（Spring Security + Thymeleaf + MySQL），含綁定（QR Code）、錯誤次數上限與停用流程。講義與規格書見 [`docs/supplementary/totp-2fa`](docs/supplementary/totp-2fa/README.md)。
- Spring Batch（`unit-10-spring-batch`）：改為補充教材，自學即可。

## 附錄與補充教材

- DB 連線設定
- 安裝 MySQL
- 安裝 Oracle
- Java 工具語法
- YAML 與 Properties 設定檔語法對照（範例現已只用 `.properties`，此文件純作語法參考）

### 補充教材（docs/supplementary/）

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

## 給維護者：自動化測試（CI）

`.github/workflows/examples-smoke-test.yml` 會在每次 push／PR 時：

- 每個 Maven 範例先跑 `mvn test`，再 `mvn compile`，啟動後用 HTTP 請求確認「有正常回應」
- 每個 React 範例先跑 `npm test`，再 `npm run build` + `npm run preview` 啟動確認
- `unit-18-container-deploy` 另有一個 job：後端／前端測試與 `docker compose up --build --wait` 的整體確認

開發用的 sandbox 連不到外網，建置結果以這裡為準。新增範例時要把它加進 workflow 的 matrix 並附上 `TESTING.md`，細節見 [`examples/README.md`](examples/README.md)。
