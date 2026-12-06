# 06. RESTful API

> 原始講義：https://hackmd.io/FpBqe-uXRsyGdB_AQdGy7w

## 學習目標

- 理解前後端分離與 RESTful 設計原則
- 熟悉常用回應格式、狀態碼與 CORS 設定

## 課堂重點

- 前後端分離：前後端各自獨立開發、測試、部署，各自選擇技術棧（如前端 React／Vue／Angular，後端 Spring Boot／Django）
- JSON 是前後端交換資料的主流格式：字串與屬性名稱都需用雙引號，最外層須是單一物件或單一陣列
- RESTful 設計：每個資源有唯一 URI，資源命名用名詞而非動詞；用標準 HTTP 方法表達操作（GET／POST／PUT／PATCH／DELETE）；REST 是無狀態的，每次請求需攜帶完整所需資訊
- 常見 HTTP 狀態碼：200（成功）、201（已建立）、400（請求錯誤）、401（未驗證）、403（禁止存取）、404（找不到）、405（方法不允許）、500（伺服器錯誤）；實務上團隊常有自己的慣例，優先依團隊規範
- `@ResponseBody` 把方法回傳值轉成 JSON 等格式；`@RestController` 是 `@Controller` + `@ResponseBody` 的組合
- 測試工具：Postman、Swagger UI；可用 SpringDoc OpenAPI 整合 Swagger UI（依 Spring Boot 版本選對應套件版本），`@Operation` 可設定 API 的摘要、說明與分類標籤
- REST 常用註解：`@GetMapping`／`@PostMapping`／`@PutMapping`／`@DeleteMapping`／`@PatchMapping`；參數註解：`@PathVariable`、`@RequestParam`、`@RequestBody`；`ResponseEntity` 可完整控制回應內容、狀態碼與標頭
- 統一回應格式：有些團隊固定回傳 HTTP 200，實際結果放在 body 裡，讓前端統一在成功分支處理；常見做法是設計通用的 `ApiResponse<T>` 包裝，搭配 success／error 靜態工廠方法
- CORS：瀏覽器同源政策預設擋掉跨來源請求，需由伺服器端開放；出現「缺少 `Access-Control-Allow-Origin`」錯誤即是此問題；解法包含 `@CrossOrigin`、全域 `CorsRegistry` 設定、或 `CorsFilter`；若使用 Session Cookie，後端要開 `allowCredentials`、前端要設 `withCredentials`

## 常見問題

- 前端回報「CORS 錯誤」時，先確認後端是否正確設定允許的來源與是否需要攜帶憑證

## 範例對應

`examples/unit-06-restful-api` 除了 `/api/members` 這組 REST API，也加了
一組瀏覽器可直接操作的 JSP 畫面（`/web/members`），共用同一個
`MemberService`；`/api/members` 這組 API 同時也是 unit-17 React 範例串接
的對象，三種呈現方式（REST JSON、JSP 畫面、React 前端）剛好可以拿來對照
「同一個後端，不同前端」的概念。

`Member` Entity 已改用 Lombok（`@Getter`/`@Setter` + `@NoArgsConstructor`）撰寫，詳見 `docs/unit-03b-lombok/README.md`。
