# 範例：exp-login-lab

> 原始講義：https://hackmd.io/55dkut16QE6cqAbymyNU4g

## 這個範例示範什麼

一個最小化、原創重寫的登入／登出流程：Thymeleaf 登入表單 → Controller 用
`LoginService`（示範用的寫死帳密判斷）驗證 → 驗證成功把使用者名稱放進
`HttpSession` 並導向歡迎頁，驗證失敗則顯示錯誤訊息並留在登入頁；歡迎頁
提供登出連結清除 Session。對應講義裡原本還有註冊、大頭貼上傳、連線真實
MySQL 等內容，這裡先聚焦在登入／登出這條最核心的流程，其餘延伸功能可以
當作練習自己加上去。

## 怎麼執行

1. 用 VS Code 開啟 `unit-03-springmvc/exp-login-lab/`（跟上層 `unit-03-springmvc/`
   是兩個獨立專案，分開開啟）
2. 執行 `ExpLoginLabApplication.java` 或 `mvn spring-boot:run`
3. 瀏覽器打開 <http://localhost:8080/>，用帳號 `aaa` / 密碼 `111` 登入，
   登入成功會導到歡迎頁，可以點登出回到登入頁

## 對應講義

[docs/unit-03-springmvc/notes.md](../../../docs/unit-03-springmvc/notes.md)
