# 18. 容器化與部署基礎（Docker / docker compose）

> 對應範例：[`examples/unit-18-container-deploy`](../../examples/unit-18-container-deploy/README.md)（前端＋後端＋MySQL，clone 後 `docker compose up --build` 即可執行）。
> 時數：1 堂（3 小時）。接續 [`unit-18-react-build-deploy`](../unit-18-react-build-deploy/README.md) 的「建置與反向代理」概念，這堂把它真正容器化。

## 學習目標

- 說出容器與虛擬機的差異，以及「為什麼專案要容器化」
- 分辨 image、container、volume、network 四個名詞
- 能讀懂並撰寫多階段 Dockerfile（Spring Boot、React）
- 能用 `docker compose` 啟動「前端＋後端＋資料庫」，並處理啟動順序、環境變數、資料持久化
- 把期末專題包成「clone 後一行 `docker compose up` 就能跑」

## 先備知識

學員已會跑 Spring Boot（`mvn spring-boot:run`）與 React（`npm run dev`）、連 MySQL。這堂課不是教新框架，而是「把已經會的東西打包成可重現的環境」。

## 課程進行（3 小時）

| 時間 | 內容 | 形式 |
|---|---|---|
| 0:00–0:20 | 為什麼容器化（痛點：「我電腦可以跑」） | 講解 |
| 0:20–0:50 | Docker 基本觀念與常用指令 | 講解＋示範 |
| 0:50–1:30 | 後端／前端 Dockerfile（多階段建置） | 逐行講解 |
| 1:30–2:10 | docker compose：三個服務串起來 | 講解＋示範 |
| 2:10–2:50 | **課堂實作**：範例的操作練習 1～6（見範例 README「操作練習」） | 實作 |
| 2:50–3:00 | 小結與期末專題要求（`docker compose up` 驗收） | 討論 |

## 1. 為什麼要容器化

常見狀況：同一份專案，在 A 電腦可以跑，在 B 電腦因為 JDK 版本、MySQL 版本、環境變數不同而失敗。容器把「程式＋執行環境」一起打包，讓每個人、每台機器跑起來都一樣。

學過 Java EE 的同學可以這樣類比：以前把 WAR 丟進 Tomcat，還要確認 Tomcat／JDK 版本對不對；現在連「Tomcat＋JDK＋設定」都包進同一個箱子。

### 容器 vs 虛擬機

```mermaid
flowchart TB
    subgraph VM["虛擬機（VM）"]
        direction TB
        A1[App] --> G1[完整客體作業系統]
        A2[App] --> G2[完整客體作業系統]
        G1 --> H[Hypervisor]
        G2 --> H
        H --> HW1[硬體 / 主機作業系統]
    end
    subgraph CT["容器（Container）"]
        direction TB
        B1[App + 依賴] --> E[Docker Engine]
        B2[App + 依賴] --> E
        E --> HW2[主機作業系統核心（共用）]
    end
```

容器共用主機核心，不需要整套作業系統，所以**啟動快（秒級）、體積小、同一台機器可跑很多個**。

## 2. 四個核心名詞

| 名詞 | 比喻 | 說明 |
|---|---|---|
| image（映像） | 安裝光碟／食譜 | 唯讀的打包結果，由 Dockerfile 建出來，可重複使用 |
| container（容器） | 用光碟裝出來的執行中電腦 | image 跑起來的實例，可啟動、停止、刪除 |
| volume | 外接硬碟 | 容器外的儲存空間，容器刪除資料仍在（資料庫必用） |
| network | 內部網路 | compose 自動建立，容器之間用「服務名稱」互連 |

```mermaid
flowchart LR
    DF[Dockerfile] -->|docker build| IM[(image)]
    IM -->|docker run| CO[container]
    CO -->|資料寫入| VO[(volume)]
    REG[(Registry<br/>Docker Hub)] <-->|pull / push| IM
```

## 3. 常用指令

| 指令 | 用途 |
|---|---|
| `docker version` | 確認安裝成功 |
| `docker compose up --build` | 建置並啟動全部服務（前景，Ctrl+C 停止） |
| `docker compose up -d` | 背景啟動 |
| `docker compose ps` | 看服務狀態（含 healthy） |
| `docker compose logs -f backend` | 持續看後端 log |
| `docker compose exec db mysql -ushop -pshop_pw shop` | 進入資料庫容器下 SQL |
| `docker compose down` / `down -v` | 停止並移除容器／連資料一起刪 |
| `docker images` / `docker ps -a` | 看映像／所有容器 |

## 4. Dockerfile：多階段建置

問題：Maven、JDK、Node 只有「建置時」需要，執行時不需要。如果全放進同一個映像，檔案會很大。解法：**多階段建置**——第一階段建置，第二階段只複製成果。

```mermaid
flowchart LR
    subgraph S1["階段 1：build（大）"]
        M["Maven + JDK 17<br/>原始碼"] -->|mvn package| J["app.jar"]
    end
    subgraph S2["階段 2：run（小）"]
        R["JRE 17 alpine"]
    end
    J -->|"COPY --from=build"| R
    R --> OUT["最終映像：JRE + app.jar"]
```

後端（節錄，完整檔見範例 `backend/Dockerfile`）：

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline     # 依賴單獨一層 → 快取
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
COPY --from=build /build/target/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**為什麼 `COPY pom.xml` 要放在 `COPY src` 前面？** Docker 每個指令是一層，內容沒變就用快取。依賴很少變、原始碼常變，把依賴那層放前面，改程式碼時就不用重新下載整包依賴。

前端：Node 建置出 `dist/` 靜態檔，再放進 nginx（`frontend/Dockerfile`）。正式環境只需要靜態伺服器。

## 5. nginx：靜態檔＋反向代理

```mermaid
flowchart LR
    B[瀏覽器] -->|"GET /"| N[nginx]
    B -->|"GET /api/products"| N
    N -->|"/ → 回傳 index.html、js、css"| B
    N -->|"/api/ → proxy_pass http://backend:8080"| S[Spring Boot]
```

好處：瀏覽器只對同一個來源發請求，**不需要設定 CORS**；前端程式碼只寫 `/api/...`，換環境不用改程式。

## 6. docker compose：把三個服務串起來

```mermaid
flowchart LR
    subgraph compose["docker-compose.yml"]
        DB["db<br/>mysql:8.4<br/>volume + init SQL<br/>healthcheck"] 
        BE["backend<br/>build: ./backend<br/>depends_on db healthy"]
        FE["frontend<br/>build: ./frontend<br/>depends_on backend healthy"]
    end
    DB --> BE --> FE
```

必須掌握的五件事：

1. **服務名稱就是主機名稱**：後端連資料庫是 `jdbc:mysql://db:3306/shop`，不是 `localhost`（`localhost` 在容器裡指的是容器自己）。
2. **啟動順序**：`depends_on` 加上 `condition: service_healthy`，並為每個服務寫 healthcheck。
3. **資料持久化**：資料庫資料放 volume；`docker compose down` 不會刪，`down -v` 才會。
4. **初始化 SQL**：掛到 `/docker-entrypoint-initdb.d/`，只在資料目錄為空時執行一次。
5. **設定與機密**：用環境變數傳入（`${DB_PASSWORD:-預設}`），真實密碼放 `.env`（不進版控）。

## 7. 常見錯誤與除錯順序

1. `docker compose ps` 看哪個服務不是 healthy。
2. `docker compose logs <服務>` 看錯誤訊息。
3. 後端連不上資料庫 → 檢查主機名稱是不是 `db`、帳密是否與 MySQL 設定一致。
4. 改了 SQL 沒生效 → `docker compose down -v` 重來。
5. 埠號被占用 → 改 `.env` 的 `WEB_PORT`／`BACKEND_PORT`／`DB_PORT`。

## 8. 課堂實作與練習

- 課堂：完成範例 README「操作練習」的練習 1～6。
- **課後練習**：把 `unit-06-restful-api`（Member API）加上 Dockerfile，並與 MySQL 組成 compose，用 Postman 呼叫成功。
- **期末專題驗收**：在乾淨環境執行 `docker compose up`，即可從瀏覽器完成註冊、登入、下單（容器化部署要求）。

## 常見問題

- **容器跟 VM 到底差在哪？** 容器共用主機核心，只隔離程序與檔案系統，所以更輕量；VM 要跑完整作業系統。
- **為什麼不直接在電腦上安裝 MySQL？** 每個人版本、設定、資料都不同；用容器可以「一行指令得到乾淨且一致的資料庫」，用完 `down -v` 就清掉。
- **Docker Desktop 要付費嗎？** 教育與個人學習使用免費；企業內訓請先確認公司規模條款（詳見 Docker 官方授權說明）。
- **一定要上雲端嗎？** 不用。本單元以本機 `docker compose up` 為驗收標準；雲端部署為期末專題的選配加分。
