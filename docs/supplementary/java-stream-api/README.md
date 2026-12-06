# Java Stream API

> 原始講義：https://hackmd.io/@Guybrush/SkiJt_Myxl

## 學習目標

- 熟悉 Stream 的三段式操作流程
- 能運用常見中間／終端操作與分組、轉 Map 等實務寫法

## 課堂重點

- Stream API 是 Java 8 加入、用來處理 List／Set 等集合的宣告式寫法，像管線一樣把操作串接起來
- 三個步驟：建立 Stream → 套用中間操作（如 `filter()`、`map()`）→ 以終端操作結束（如 `forEach()`、`collect()`、`count()`）
- 常見中間操作：
  - `filter()` 篩選符合條件的元素，複雜條件可用區塊式 Lambda
  - `map()` 把每個元素轉換成另一種形式（例如把物件清單轉成某個欄位的清單）
  - `distinct()` 去除重複、`sorted()` 排序
  - 方法參考（如 `String::toUpperCase`）是等效 Lambda 的簡寫
- 常見終端操作：
  - `forEach()` 對每個元素執行動作
  - `collect()` 把結果收集成 List、Map 等結構
  - `count()` 回傳元素數量
  - `anyMatch()`／`allMatch()` 判斷是否有任一／全部元素符合條件
  - `findFirst()`／`findAny()` 取得其中一個元素
  - `reduce()` 把元素合併成單一結果
- 常見實務寫法：
  - 分組：`Collectors.groupingBy()` 依欄位把清單分組成 Map
  - 清單轉 Map：`Collectors.toMap()` 需要 key mapper 與 value mapper，`Function.identity()` 代表直接用元素本身當 value
  - Key 重複時：需要提供合併函式（merge function），例如保留第一筆值，否則 `toMap()` 會丟例外

## 常見問題

- `toMap()` 遇到重複 Key 沒有提供合併函式時會丟出例外，記得視情境補上第三個參數
