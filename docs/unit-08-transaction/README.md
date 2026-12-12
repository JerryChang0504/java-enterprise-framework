# Transaction 交易管理

> 原始講義：https://hackmd.io/jxhfIFn2Smy359WDjuyx9Q

## 學習目標

- 理解交易的 ACID 特性
- 熟悉 `@Transactional` 的使用方式、限制與傳播規則

## 課堂重點

- 交易是確保資料完整性與一致性的機制，尤其是在資料庫操作中
- ACID：
  - 原子性（Atomicity）：所有步驟要嘛全部成功、要嘛全部失敗，任何錯誤都會觸發回滾
  - 一致性（Consistency）：交易前後資料都必須符合商業規則與限制
  - 隔離性（Isolation）：並行交易彼此不互相干擾，未提交的異動對其他交易不可見
  - 持久性（Durability）：已提交的異動即使當機或斷電也會持久保存
- 編程式交易管理：開發者自己寫程式碼控制開始、提交、回滾
- 聲明式交易管理：透過設定（通常是 `@Transactional` 註解）自動處理交易邊界，底層以 AOP 包裝方法呼叫來開始、提交或回滾交易
- `@Transactional` 可標在類別或方法上定義交易邊界；交易範圍內應只放必要的操作，交易太長容易造成逾時
- `rollbackFor`：預設只有 RuntimeException 會觸發回滾，用 `rollbackFor = {Exception.class}` 可讓所有例外類型都觸發回滾
- Timeout：設定逾時秒數可中止長時間執行的交易，有助於避免阻塞、資源占用與死鎖
- 代理限制：同一個類別內部呼叫會繞過代理，交易不會生效；private 方法也不會被代理，無法套用交易行為
- 交易傳播規則（Propagation）：
  - `REQUIRED`（預設）：加入現有交易，沒有就新建
  - `REQUIRES_NEW`：一律新開交易，並暫停外層交易，適合記錄日誌或發送通知
  - `SUPPORTS`／`NOT_SUPPORTED`／`NEVER`／`MANDATORY`：控制是否使用、可選、禁止或必須要有交易
  - `NESTED`：用儲存點（Savepoint）實現部分回滾，JPA 不支援

## 最小範例：轉帳要嘛全成功、要嘛全回滾

```java
@Service
public class TransferService {
    private final AccountRepository accounts;
    public TransferService(AccountRepository accounts) { this.accounts = accounts; }

    @Transactional                                   // 方法開始 = 開啟交易；正常結束 = commit；丟 RuntimeException = rollback
    public void transfer(Long fromId, Long toId, int amount) {
        Account from = accounts.findById(fromId).orElseThrow();
        Account to = accounts.findById(toId).orElseThrow();
        from.setBalance(from.getBalance() - amount);   // ① 扣款
        if (from.getBalance() < 0) throw new IllegalStateException("餘額不足");   // ② 這裡失敗，①會一起復原
        to.setBalance(to.getBalance() + amount);       // ③ 入帳
    }
}
```

```mermaid
flowchart TD
    S["呼叫 transfer()"] --> B["開始交易"]
    B --> D["① 扣款"] --> C{"② 餘額足夠？"}
    C -- 是 --> I["③ 入帳"] --> OK["commit：兩筆都生效"]
    C -- 否，丟例外 --> RB["rollback：扣款也復原"]
```

拿掉 `@Transactional` 再丟例外，扣款就留在資料庫裡了——這就是交易要保護的事。

## 常見問題

- 想做「無論外層是否失敗都要記錄」的日誌，可以用 `REQUIRES_NEW` 讓日誌寫入獨立成另一個交易

## 範例對應

- 範例：`examples/unit-08-transaction`（`/accounts`、`/transfer`，JSP 畫面可勾選「模擬中途失敗」看回滾），執行方式與測試見該資料夾的 `README.md`、`TESTING.md`
- 練習：[`exercises/README.md`](../../exercises/README.md) 第 8 週
