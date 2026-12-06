# 期末實作專案

前後端分離的企業級應用程式，分別以獨立 Repository 管理：

- 後端（Java / Spring Boot）：[capstone-backend](https://github.com/JerryChang0504/capstone-backend)
- 前端（React）：[capstone-frontend](https://github.com/JerryChang0504/capstone-frontend)

本資料夾只放兩個 Repo 共用的專案文件（見 `docs/`），不放程式碼。

## docs/ 內容

- `api-spec.md` 或 `openapi.yaml`：API 規格（前後端共用契約）
- `er-diagram.png`：資料庫 ER 圖
- `architecture.md`：系統架構說明（含兩個 Repo 如何協作）

## 技術棧備註

延續 `examples/` 的規則（見 `docs/unit-06b-swagger/README.md`），`capstone-backend` 從建立起就應該加入 `springdoc-openapi-starter-webmvc-ui`，讓期末專案的 API 也能直接提供 Swagger UI 文件，不要等到後期才補。
