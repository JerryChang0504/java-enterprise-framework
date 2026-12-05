# Java 工具語法

> 原始講義：https://hackmd.io/dlzxaGuuSmWDjykJhwnTVA

## 學習目標

- 熟悉字串與日期互轉的常用寫法

## 課堂重點

- 字串轉日期：用 `SimpleDateFormat` 指定格式（如 `yyyy-MM-dd`）搭配 `parse()` 把字串轉成 `Date`；需捕捉 `ParseException`，解析失敗時印出堆疊並回傳 `null`
- 日期轉字串：同樣用 `SimpleDateFormat` 指定格式，搭配 `format()` 把 `Date` 轉成格式化字串

## 常見問題

- `SimpleDateFormat` 不是執行緒安全的，若在多執行緒環境共用同一個實例要特別小心，建議改用 `DateTimeFormatter`（`java.time` 套件）或每次使用都建立新實例
