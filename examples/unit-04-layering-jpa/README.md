# Unit 04 - 專案分層結構

## 這個範例示範什麼

標準的四層結構：`controller` 接 HTTP 請求 → `service` 放商業邏輯 →
`repository`（繼承 `JpaRepository`）做資料存取 → `entity` 對應資料表，
用一個簡單的 `Product` 示範「查全部」「新增一筆」兩個動作，資料庫用
H2 記憶體資料庫，不用另外安裝。

## 怎麼執行

1. 用 VS Code 開啟 `unit-04-layering-jpa/`
2. 執行 `Unit04Application.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/products> 查看目前的清單（一開始是空的）
4. 用 Postman 或 `curl` 新增一筆：
   ```bash
   curl -X POST "http://localhost:8080/products?name=Keyboard&price=990"
   ```
   再重新整理 `/products` 應該就能看到剛新增的資料

## 對應講義

[docs/unit-04-layering-jpa/notes.md](../../docs/unit-04-layering-jpa/notes.md)
