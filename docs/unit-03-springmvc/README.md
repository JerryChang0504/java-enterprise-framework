# 03. SpringMVC 介紹

> **課程安排**：unit-03 現為 1 堂（3 小時）。JSP 你在 Java EE 已經學過，課堂只示範 Spring MVC 怎麼對應；`exp-login-lab` 改為課後練習。

> 原始講義：https://hackmd.io/uCpVz44yTS6AIHESROhaHg

## 學習目標

- 認識 MVC 架構與 SpringMVC 的請求處理流程
- 熟悉 Controller 常用註解與資料接收方式
- 理解 Session 的用途與 PRG 模式

## 課堂重點

- MVC 將程式分為 Model（資料與商業邏輯）、View（畫面）、Controller（接收請求並協調流程）三層
- SpringMVC 核心是 DispatcherServlet，搭配 HandlerMapping 找到對應 Controller 方法，再由 View Resolver 決定回傳畫面
- 現代專案多用 Spring Boot（通常搭配 Thymeleaf），但維護舊系統時仍可能遇到傳統 SpringMVC + JSP 的組合
- `@Controller` 標示控制器類別（改用 `@Component` 無法正常運作）；`@RequestMapping` 將 URL 對應到方法，`@GetMapping`／`@PostMapping` 是簡化寫法；方法不符合對應的 HTTP 方法會回傳 405
- 支援 Ant 風格萬用字元（`?`、`*`、`**`），比對越精確優先權越高
- 資料接收：不建議直接用 `HttpServletRequest`（會緊耦合 Servlet API）；`@RequestParam` 取查詢字串／表單參數，`@PathVariable` 取 URL 路徑變數（常用於 RESTful）；表單欄位多時可用 POJO 自動綁定（`@ModelAttribute` 行為）
- `@ModelAttribute` 放在方法上可於每次請求前先準備共用資料；`Model`／`ModelAndView` 用來把資料傳給畫面；`@RequestBody` 用於接收 JSON，常見於前後端分離專案
- 檔案上傳：表單需設定 `enctype`，後端用 `MultipartFile` 接收
- Session：HTTP 無狀態，可用 `@Scope` 搭配 Session 範圍定義 Bean（如購物車），並以代理模式讓 Spring 在呼叫時才取得對應使用者的 Session Bean；登出可呼叫 `invalidate()`，預設存活時間 30 分鐘
- PRG 模式（Post/Redirect/Get）：表單提交後用重定向取代直接回傳頁面，避免重新整理造成重複提交

## 常見問題

- 子主題：`傳統配置 SpringMVC`、`Spring Boot 搭配 JSP`、`範例：exp-login-lab`、Thymeleaf 後續章節，請見同資料夾內對應檔案

## 範例對應

- 範例：`examples/unit-03-springmvc`（含子專案 `exp-login-lab`），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 2 週
- 備註：本單元刻意用 JSP + JSTL 示範，對應「維護舊系統會遇到 SpringMVC + JSP」；unit-05 改用 Thymeleaf，可對照同樣的 Controller 回傳 view 名稱。
