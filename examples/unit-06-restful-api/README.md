# Unit 06 - RESTful API 設計

## 這個範例示範什麼

一個標準 RESTful 風格的會員（Member）API：資源路由
（GET/POST/PUT/DELETE 對應查詢/新增/更新/刪除）、請求與回應分開用
DTO（`MemberRequest`/`MemberResponse`，避免直接暴露 Entity）、
Bean Validation（`@NotBlank`/`@Email`）、以及用 `@RestControllerAdvice`
做統一例外處理（找不到資源回 404、驗證失敗回 400，格式一致）。

## 怎麼執行

1. 用 VS Code 開啟 `unit-06-restful-api/`
2. 執行 `Unit06Application.java` 或 `mvn spring-boot:run`
3. 範例請求：
   ```bash
   # 新增
   curl -X POST http://localhost:8080/api/members \
     -H "Content-Type: application/json" \
     -d '{"name":"Alice","email":"alice@example.com"}'

   # 查全部
   curl http://localhost:8080/api/members

   # 查詢不存在的 id，會回 404 + 統一格式錯誤訊息
   curl -i http://localhost:8080/api/members/999
   ```

## 對應講義

[docs/unit-06-restful-api/notes.md](../../docs/unit-06-restful-api/notes.md)
