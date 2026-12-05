# Unit 08 - 交易管理（@Transactional）

## 這個範例示範什麼

兩個帳戶（`alice` 餘額 1000、`bob` 餘額 500）之間的轉帳，`transfer()`
方法標上 `@Transactional`。當 `fail=true` 時會在扣款完成、入帳之前
故意丟出例外，藉此觀察 Spring 是否把整筆交易（含已經執行的扣款）
回滾，讓資料庫回到轉帳前的狀態——這就是交易管理「要嘛全部成功、
要嘛全部不生效」的意義。

## 怎麼執行

1. 用 VS Code 開啟 `unit-08-transaction/`
2. 執行 `Unit08Application.java` 或 `mvn spring-boot:run`
3. 先查看初始餘額：`curl http://localhost:8080/accounts`
4. 正常轉帳（應該成功，alice 減少、bob 增加）：
   ```bash
   curl -X POST "http://localhost:8080/transfer?from=alice&to=bob&amount=100"
   ```
5. 模擬中途失敗（應該回滾，兩邊餘額都不變）：
   ```bash
   curl -X POST "http://localhost:8080/transfer?from=alice&to=bob&amount=100&fail=true"
   curl http://localhost:8080/accounts
   ```

## 對應講義

[docs/unit-08-transaction/notes.md](../../docs/unit-08-transaction/notes.md)
