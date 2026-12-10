# Unit 18 Container Deploy：測試流程說明

> 對應範例：[`examples/unit-18-container-deploy`](README.md)　｜　對應講義：[講義](../../docs/unit-18-container-deploy/README.md)

## 1. 這份測試在驗證什麼

這個範例有**三層**測試，由小到大：

| 層級 | 位置 | 指令 | 數量 | 需要 Docker？ |
|---|---|---|---|---|
| 後端單元／切片測試 | `backend/` | `mvn test` | 11 個 | 不需要（H2 記憶體資料庫） |
| 前端元件測試 | `frontend/` | `npm test` | 3 個 | 不需要 |
| 整體冒煙測試（smoke） | 本資料夾 | `docker compose up --build --wait` + `curl` | 2 個網址 | **需要** |

### 測試範圍圖

```mermaid
flowchart LR
    subgraph L1["第 1 層：mvn test（backend）"]
        A1["JUnit / Mockito"]:::tool --> S["ProductService"]:::real
        A2["MockMvc"]:::tool --> C["ProductController"]:::real
        A3["@DataJpaTest"]:::tool --> R["ProductRepository"]:::real
        R --> H2[("H2 記憶體資料庫")]:::real
    end
    subgraph L2["第 2 層：npm test（frontend）"]
        B1["Vitest + Testing Library"]:::tool --> UI["React 元件"]:::real
        B1 -.-> F["fetch（假的）"]:::fake
    end
    subgraph L3["第 3 層：docker compose（整體）"]
        CU["curl"]:::tool --> NG["nginx :3000"]:::real --> BE["Spring Boot :8080"]:::real --> DB[("MySQL")]:::real
    end
    classDef tool fill:#dbeafe,stroke:#2563eb,color:#111
    classDef real fill:#dcfce7,stroke:#16a34a,color:#111
    classDef fake fill:#fef9c3,stroke:#ca8a04,color:#111
```

圖例：🟦 測試工具　🟩 真的被執行的程式　🟨 被「假物件」取代的部分。

## 2. 測試流程

```mermaid
flowchart TD
    A["clone 專案"] --> B["backend：mvn test"]
    B --> C["frontend：npm install 後 npm test"]
    C --> D{"兩者都綠燈？"}
    D -- 否 --> X["看第 6 節排查"]
    X --> B
    D -- 是 --> E["docker compose up --build --wait"]
    E --> F["curl 檢查 :3000 與 /api/products"]
    F --> G{"都回 200？"}
    G -- 是 --> H["完成：docker compose down -v"]
    G -- 否 --> I["docker compose logs 查原因"]
    I --> X
```

這個流程與 GitHub Actions 的 `container-example` 工作完全相同（見 `.github/workflows/examples-smoke-test.yml`），所以你本機跑得過，CI 也會過。

## 3. 逐步操作

### 前置條件

- 第 1 層：JDK 17、Maven 3.6.3+
- 第 2 層：Node 20+、npm
- 第 3 層：Docker（先啟動，`docker version` 要同時看到 Client 與 Server）；埠 3000／8080／3307 未被占用

### 第 1 層：後端測試

```bash
cd examples/unit-18-container-deploy/backend
mvn test
```

預期：

```text
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

只重跑一個：`mvn test -Dtest=ProductServiceTest#listClampsPageAndSize`

### 第 2 層：前端測試

```bash
cd examples/unit-18-container-deploy/frontend
npm install        # 第一次需要（本範例有 package-lock.json，Docker 也用 npm ci）
npm test
```

預期：

```text
 Test Files  1 passed
      Tests  3 passed
```

### 第 3 層：整體冒煙測試

```bash
cd examples/unit-18-container-deploy
docker compose up --build --wait      # 等三個服務都 healthy（第一次約 3～8 分鐘）
curl -i http://localhost:3000/                # 預期 HTTP/1.1 200（前端頁面）
curl -i http://localhost:3000/api/products    # 預期 HTTP/1.1 200，JSON 內有商品
docker compose down -v                # 清乾淨
```

> 注意：`docker compose up` 的結果在本專案由 GitHub Actions 驗證；請在你自己的電腦上實際跑一次確認。

## 4. 驗證「測試真的有用」：故意弄壞一行程式

**後端：**

1. 開啟 `backend/src/main/java/.../ProductService.java`，把 `MAX_PAGE_SIZE = 50` 改成 `500`
2. 執行 `mvn test`，預期紅燈：`ProductServiceTest.listClampsPageAndSize`
3. 還原後再跑，回到全綠

**前端：**

1. 開啟 `frontend/src/` 內顯示庫存的元件，把 `庫存 ${p.quantity}` 改成 `存量 ${p.quantity}`
2. 執行 `npm test`，預期紅燈：商品列表顯示庫存的那個測試
3. 還原（`git checkout -- <檔案>`）後再跑，回到全綠

## 5. 測試案例清單

測試的完整名稱與說明都寫在原始碼的 Javadoc／`it("…")` 內：

- 後端：`backend/src/test/java/`（`ProductServiceTest`、`ProductControllerTest`、`ProductRepositoryTest` 等，共 11 個）
- 前端：`frontend/src/components/ProductList.test.jsx`（共 3 個）

## 6. 失敗時怎麼排查

| 看到的現象 | 可能原因 | 處理方式 |
|---|---|---|
| `Tests run: N, Failures: 1` | 斷言失敗 | 看 `[ERROR]` 的「類別.方法」與 `expected / but was`，用 `-Dtest=類別#方法` 重跑 |
| `Failed to load ApplicationContext` | Spring 啟動失敗 | 找第一個 `Caused by:` |
| `Found multiple elements`（前端） | 上一個測試的畫面沒清掉 | 確認 `src/setupTests.js` 有 `afterEach(cleanup)` |
| `Cannot connect to the Docker daemon` | Docker 沒啟動 | 啟動 Docker Desktop，`docker version` 確認 |
| `port is already allocated` | 3000／8080／3307 被占用 | 複製 `.env.example` 為 `.env` 改埠號，或關掉占用的程式 |
| `docker compose up --wait` 逾時 | 後端等資料庫太久／建置失敗 | `docker compose logs backend mysql`，看是否 SQL 或連線錯誤 |
| curl 回 502 | nginx 連不到後端 | `docker compose ps` 看 backend 是否 healthy |
| 中文顯示成 `??` | 容器編碼 | Dockerfile 已設定 UTF-8；若自行修改請保留 `-Dfile.encoding=UTF-8` |

## 7. 想多練習？

- 為 `POST /api/products` 的「名稱空白」情境補一個 MockMvc 測試
- 為前端「新增商品失敗」時顯示錯誤訊息補一個測試
- 在 `docker-compose.yml` 加一個 `restart: unless-stopped`，用 `docker kill` 驗證服務會自動重啟

## 8. 相關連結

- [所有範例的測試總覽](../README.md#所有範例的測試總覽)
- [本範例 README](README.md)
