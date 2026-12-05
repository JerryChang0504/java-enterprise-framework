# 範例：exp-book-lab

## 這個範例示範什麼

書籍管理 CRUD 的簡化重寫版：列表（含關鍵字搜尋）、新增、刪除、部分
更新（`update` 方法只覆寫有填值的欄位）。為了讓專案能直接 clone 下來
用 H2 記憶體資料庫執行，這版拿掉了原講義中的登入驗證、圖片上傳、
MySQL 連線與分頁，只保留 Controller → Service → Repository 分層與
CRUD 核心邏輯，方便對照講義學習。

> 原始講義：https://hackmd.io/2gpVVQFhQXStnnc8mtLNlw
> （原講義標題誤植為「exp-login-lab」，內容其實是書籍管理 CRUD）

## 怎麼執行

1. 用 VS Code 開啟 `unit-05-thymeleaf/exp-book-lab/`（跟同層的
   `unit-05-thymeleaf` 主專案是各自獨立的專案，請分開開啟）
2. 執行 `ExpBookLabApplication.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/books>

## 對應講義

[docs/unit-05-thymeleaf/notes.md](../../../docs/unit-05-thymeleaf/notes.md)
