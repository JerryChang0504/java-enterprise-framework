# Unit 18：容器化（Docker / docker compose）實作範例

> 前端（React + nginx）＋ 後端（Spring Boot）＋ 資料庫（MySQL），**clone 之後一行指令就能跑**。

## 0. clone 之後要做什麼才能跑？

**只有一個前置條件：電腦裝好 Docker。** 不需要安裝 JDK、Maven、Node、MySQL，也**不需要建立 `.env`**（所有設定都有預設值）。

| 項目 | 說明 |
|---|---|
| 必要軟體 | Docker Desktop（Windows／macOS）或 Docker Engine + Compose v2（Linux），並且**先啟動 Docker**（確認 `docker version` 的 Client 與 Server 兩段都有輸出） |
| Windows | Docker Desktop 需啟用 WSL 2 |
| 需要空著的埠號 | `3000`（前端）、`8080`（後端／Swagger）、`3307`（MySQL）；被占用時複製 `.env.example` 為 `.env` 改埠號 |
| 需要 `.env` 嗎 | 不需要；要改密碼或埠號時才複製 `.env.example` 為 `.env` |
| 需要手動建資料庫／建表嗎 | 不需要；第一次啟動時 MySQL 自動執行 `db/mysql/*.sql` |
| 需要網路嗎 | 第一次需要（下載 mysql、temurin、nginx、node、maven 映像與 Maven／npm 依賴）；之後同一台電腦可離線重啟 |
| 第一次啟動多久 | 約 3～8 分鐘（視網路與電腦速度，為估計值）；之後再啟動約 1 分鐘內 |
| 建議資源 | Docker 可用記憶體 4 GB 以上 |
| 怎麼確認成功 | `docker compose ps` 三個服務都是 `healthy`／`running`，瀏覽器開 http://localhost:3000 看到 10 件商品 |

```bash
git clone https://github.com/JerryChang0504/java-enterprise-framework.git
cd java-enterprise-framework/examples/unit-18-container-deploy
docker compose up --build
```

## 1. 這個範例示範什麼

- 用 **Dockerfile** 把後端（多階段建置）與前端（Vite build + nginx）各自包成映像檔
- 用 **docker compose** 一次啟動三個服務，並處理「啟動順序」（等資料庫健康才啟動後端）
- 容器之間用「服務名稱」互連、資料用 **volume** 持久化、設定用**環境變數**傳入（不把密碼寫進映像）
- 資料庫初始化 SQL 掛進 MySQL 容器，**第一次啟動自動建表與塞資料**
- 順便示範測試：後端 11 個（Mockito／MockMvc／@DataJpaTest），前端 3 個（Vitest）

## 2. 啟動與使用

```bash
# 在 examples/unit-18-container-deploy 目錄下
docker compose up --build
```

第一次會下載映像並編譯，約 3～8 分鐘（視網速）。看到三個服務都 `healthy`／`Started` 後：

| 網址 | 說明 |
|---|---|
| http://localhost:3000 | 前端畫面（搜尋、新增商品） |
| http://localhost:8080/swagger-ui.html | 後端 API 文件（可直接 Try it out） |
| http://localhost:8080/actuator/health | 後端健康檢查 |
| localhost:3307 | MySQL（帳號 `shop`／密碼 `shop_pw`，資料庫 `shop`）可用 DBeaver 連線 |

停止與清理：

```bash
docker compose down          # 停止並移除容器（資料保留在 volume）
docker compose down -v       # 連資料一起刪掉（下次啟動會重新執行 init SQL）
```

![前端畫面](docs/images/app-screenshot.png)

![Swagger 畫面](docs/images/swagger-screenshot.png)

## 3. 整體架構

```mermaid
flowchart LR
    B[瀏覽器] -->|"http://localhost:3000"| N
    subgraph compose["docker compose 網路"]
        N["frontend 容器<br/>nginx：靜態檔 + 反向代理"] -->|"/api/* 轉送<br/>http://backend:8080"| S["backend 容器<br/>Spring Boot"]
        S -->|"JDBC<br/>jdbc:mysql://db:3306/shop"| D[("db 容器<br/>MySQL 8.4")]
    end
    V[("volume: db-data")] --- D
    I["db/mysql/*.sql"] -.->|"首次啟動自動執行"| D
    B -.->|"http://localhost:8080/swagger-ui.html"| S
```

重點：瀏覽器**只跟 nginx 講話**，`/api` 由 nginx 轉給後端，所以前端程式碼只寫相對路徑 `/api/...`，不會有 CORS 問題。

## 4. 啟動流程（為什麼要 healthcheck）

```mermaid
sequenceDiagram
    participant C as docker compose
    participant DB as db (MySQL)
    participant BE as backend
    participant FE as frontend (nginx)
    C->>DB: 啟動，掛載 init SQL
    DB->>DB: 首次：建表 + 塞初始資料
    loop healthcheck 每 5 秒
        C->>DB: mysqladmin ping
    end
    DB-->>C: healthy
    C->>BE: 啟動（depends_on: db healthy）
    BE->>DB: 連線
    loop healthcheck
        C->>BE: GET /actuator/health
    end
    BE-->>C: healthy
    C->>FE: 啟動（depends_on: backend healthy）
    FE-->>C: 可使用 http://localhost:3000
```

若只用 `depends_on` 不加 `condition: service_healthy`，compose 只等「容器開始跑」，MySQL 還在初始化時後端就去連線，會直接失敗。

## 5. 專案結構

```text
examples/unit-18-container-deploy/
├─ docker-compose.yml        # 三個服務的編排（本單元核心）
├─ .env.example              # 想改密碼／埠號時複製成 .env（不建立也能跑）
├─ db/mysql/
│  ├─ 01-schema.sql          # 建表（依檔名順序執行）
│  └─ 02-data.sql            # 初始資料（含 2 筆下架商品）
├─ backend/                  # Spring Boot 3.5 / JDK 17 / Lombok / springdoc
│  ├─ Dockerfile             # 多階段：Maven 建置 → JRE 執行
│  ├─ pom.xml
│  └─ src/{main,test}/...
└─ frontend/                 # React 18 + Vite
   ├─ Dockerfile             # 多階段：Node 建置 → nginx 執行
   ├─ nginx.conf             # 靜態檔 + /api 反向代理
   └─ src/...
```

## 6. 逐段看懂 Dockerfile 與 compose

| 檔案／設定 | 在做什麼 | 為什麼 |
|---|---|---|
| `backend/Dockerfile` 第一階段 `FROM maven... AS build` | 在容器內編譯並打包 jar | 學員電腦不用裝 Maven／JDK 也能 build |
| 先 `COPY pom.xml` 再 `dependency:go-offline` | 單獨一層下載依賴 | pom 沒變就用快取，改程式碼重 build 很快 |
| 第二階段 `FROM ...jre-alpine` + `COPY --from=build` | 只帶 jar 與 JRE | 最終映像小很多、攻擊面小 |
| `USER app` | 非 root 執行 | 基本安全習慣 |
| `frontend/Dockerfile` | `npm ci` → `npm run build` → 靜態檔放進 nginx | 正式環境不需要 Node，只要靜態伺服器 |
| `nginx.conf` 的 `proxy_pass http://backend:8080` | 轉送 API | `backend` 是 compose 網路內的服務名稱 |
| `volumes: db-data` | MySQL 資料放在具名 volume | 容器刪掉重建，資料不會消失 |
| `./db/mysql:/docker-entrypoint-initdb.d` | init SQL | 只在**資料目錄為空**時執行一次 |
| `${DB_PASSWORD:-shop_pw}` | 有 .env 用 .env，沒有用預設 | clone 即跑；正式環境改用 .env／雲端機密管理 |
| `DB_URL: jdbc:mysql://db:3306/...` | 後端連資料庫 | 容器內連資料庫要用服務名 `db`，不是 `localhost` |

## 7. 操作練習（建議課堂實作）

1. `docker compose up --build`，用瀏覽器完成搜尋「滑鼠」。
2. 在畫面新增一筆商品，然後 `docker compose down`（不加 `-v`）再 `up`，確認資料還在 → 理解 **volume**。
3. 改用 `docker compose down -v` 再 `up`，確認資料回到初始 10 筆 → 理解 **init SQL 只在首次執行**。
4. 複製 `.env.example` 為 `.env`，改 `WEB_PORT=4000` 重啟，用 `http://localhost:4000` 開啟。
5. `docker compose logs -f backend` 觀察啟動紀錄；故意把 `DB_PASSWORD` 改錯，觀察後端為何起不來。
6. 進階：`docker compose exec db mysql -ushop -pshop_pw shop -e "select * from product"` 直接查資料庫。

## 8. 不用 Docker 的開發方式

```bash
# 後端：H2 記憶體資料庫（SQL 與 MySQL 版內容相同）
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2      # http://localhost:8080
mvn test                                                # 11 個測試

# 前端：Vite dev server（自動把 /api 轉到 8080）
cd frontend
npm install
npm run dev                                             # http://localhost:5173
npm test                                                # 3 個測試
```

## 9. 常見問題

| 狀況 | 原因與處理 |
|---|---|
| 埠號被占用（`port is already allocated`） | 複製 `.env.example` 為 `.env` 改 `WEB_PORT`／`BACKEND_PORT`／`DB_PORT` |
| 後端一直重啟、log 顯示連不上資料庫 | 確認 `DB_URL` 主機是 `db`；`docker compose logs db` 看 MySQL 是否初始化失敗 |
| 改了 `db/mysql/*.sql` 沒生效 | init SQL 只在資料為空時執行：`docker compose down -v` 後再 `up` |
| 中文變問號 | 已設定 utf8mb4 與 `-Dfile.encoding=UTF-8`；若自行改 compose 請保留 `command: --character-set-server=utf8mb4` |
| Apple Silicon／ARM | 使用的映像（mysql、temurin、nginx、node）都有 arm64 版本，可直接使用 |
| Windows | 安裝 Docker Desktop（教育與個人學習免費）並啟用 WSL 2 |

## 10. 檢查清單與注意事項

- 本範例為教學用：MySQL 密碼預設值寫在 compose 檔是為了「clone 即跑」，**實際專案請用 `.env`／機密管理，不要把真實密碼進版控**。
- `.env` 已列入 `.gitignore`。
- 映像建置時跳過測試（`-DskipTests`）以加快速度；測試請在開發階段執行 `mvn test`、`npm test`。
- h2 profile 與 `h2` 相依僅供免 Docker 開發，不影響容器執行（容器使用 MySQL）。

## 測試

```bash
cd backend && mvn test；cd ../frontend && npm test
```

共 14 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[`docs/unit-18-container-deploy/README.md`](../../docs/unit-18-container-deploy/README.md)（容器 vs VM、image／container／volume／network、多階段 Dockerfile、nginx 反向代理、compose 啟動順序圖）。
