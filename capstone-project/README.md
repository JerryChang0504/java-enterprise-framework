# 期末實作專案：迷你電商系統（個人專題）

每位學員**獨立完成**一個前後端分離的迷你電商，串起整個課程的技能：分層、JPA、REST、Transaction、Spring Security + JWT、自動化測試、React、Docker。

## 先看哪一份文件？

1. [`docs/spec.md`](docs/spec.md)：**專案規格**——功能需求、資料庫 ER 圖、API 規格、前端頁面、測試要求、容器化驗收、時程與評分。開始前請完整讀過一次。
2. 本頁下方的「程式碼放在哪裡」。
3. 容器化怎麼做：先在自己電腦跑過 [`examples/unit-18-container-deploy`](../examples/unit-18-container-deploy/README.md)。

## 程式碼放在哪裡

前後端分別放在獨立的 Repository：

- 後端（Java / Spring Boot）：[capstone-backend](https://github.com/JerryChang0504/capstone-backend)
- 前端（React）：[capstone-frontend](https://github.com/JerryChang0504/capstone-frontend)

以上是**學員自己的**專案 repo。本資料夾另外放**講師參考實作**（與課程章節、`examples/` 分開，章節不含專題程式碼）：

| 資料夾 | 內容 | 執行與測試 | 說明文件 |
|---|---|---|---|
| [`frontend/`](frontend/README.md) | React 18 + Vite + Bootstrap 5，8 個頁面（規格 7 頁＋後台訂單）、JWT、假後端／真後端切換 | `npm install && npm run dev`（假後端）；連真後端用 `npm run dev:api`（需先啟動 backend）；`npm test`（39 個） | [`docs/frontend.md`](docs/frontend.md)、[TESTING.md](frontend/TESTING.md) |
| [`backend/`](backend/README.md) | Spring Boot + JWT + JPA，預設 MySQL（`h2` profile 免資料庫） | `docker compose up -d` 後 `mvn spring-boot:run`；`mvn test`（30 個） | [`docs/backend.md`](docs/backend.md)、[TESTING.md](backend/TESTING.md) |

專題用到的技巧在哪一章學，見 [`docs/techniques.md`](docs/techniques.md)。

## 驗收一句話

在乾淨環境執行 `docker compose up`，就能從瀏覽器完成**註冊、登入、下單**；`mvn test` 與 `npm test` 都要通過。

## 技術棧備註

- 延續 `examples/` 的規則（見 [`docs/unit-06b-swagger/README.md`](../docs/unit-06b-swagger/README.md)）：後端從建立專案起就加入 `springdoc-openapi-starter-webmvc-ui`，不要等到後期才補 Swagger。
- 登入與授權見 [unit-08b](../docs/unit-08b-security-jwt/README.md)，測試見 [unit-06c](../docs/unit-06c-testing/README.md)。

## docs/ 內容

| 檔案 | 說明 | 狀態 |
|---|---|---|
| `spec.md` | 專案規格（含 ER 圖、API、評分） | 已提供 |
| `frontend.md`、`backend.md` | 講師參考實作的講義（規格對應、權限、錯誤處理、練習） | 已提供 |
| `techniques.md` | 專題用到的技巧索引（對應各單元章節） | 已提供 |
| `api-spec.md` 或 `openapi.yaml` | 你自己這組實作後的 API 規格（前後端共用契約） | 由學員在第 14 週依 `spec.md` 草擬 |
| `architecture.md` | 系統架構說明 | 由學員撰寫 |
