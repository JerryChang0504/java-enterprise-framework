# TOTP 雙因素認證：圖文測試步驟

> 對應範例：[`examples/supplementary-totp-2fa`](../../../examples/supplementary-totp-2fa)　原理與規格：[講義](README.md)

照著本頁由上往下做，約 5 分鐘可以走完「綁定 → 兩步驟登入 → 錯誤防護」。

## 測試流程總覽

```mermaid
flowchart TD
    P([事前準備：啟動應用、手機裝 Authenticator]) --> S1[步驟 1 開首頁]
    S1 --> S2[步驟 2 用 alice 登入]
    S2 --> S3[步驟 3 點「設定雙因素認證」]
    S3 --> S4[步驟 4 手機掃 QR Code]
    S4 --> S5[步驟 5 輸入 6 位數，啟用]
    S5 --> S6[步驟 6 登出再登入，停在第二步]
    S6 --> S7{步驟 7 動態碼正確？}
    S7 -- 錯誤 --> S8[步驟 8 顯示錯誤，連錯 5 次強制登出]
    S7 -- 正確 --> OK([進入個人頁，測試完成])
```

## 事前準備

1. 啟動應用（建庫與密碼設定見[範例 README](../../../examples/supplementary-totp-2fa/README.md#怎麼執行)）：
   ```bash
   cd examples/supplementary-totp-2fa
   mvn spring-boot:run
   ```
2. 手機安裝 **Google Authenticator** 或 **Microsoft Authenticator**（Play 商店／App Store，免費，不需要向任何單位申請）。
3. 手機時間設為「自動」。時間誤差超過約 30 秒，動態碼就會被拒絕。

## 步驟 1：開啟首頁

瀏覽器開 <http://localhost:8080/>，按「登入」。

![首頁：登入按鈕與示範帳號](images/01-home.png)

## 步驟 2：用 alice 登入（第一步：帳號密碼）

帳號 `alice`、密碼 `password123`，按「登入」。

![帳號密碼登入頁](images/02-login.png)

alice 還沒啟用雙因素認證，所以**直接進入個人頁**，狀態顯示「未啟用」。

![啟用前的個人頁](images/03-profile-before.png)

## 步驟 3：點「設定雙因素認證」

頁面會顯示 QR Code 和一串文字密鑰。

![綁定頁：QR Code 與密鑰](images/04-setup-qr.png)

> 請掃**你自己螢幕上**的 QR Code。上圖只是範例，它的密鑰已經作廢。

## 步驟 4：用手機掃描 QR Code

![手機 App 操作示意圖](images/phone-app.svg)

1. 開啟 Authenticator，按「＋」。
2. 選「掃描 QR 碼」，對準電腦螢幕。
3. App 清單出現 **TOTP Demo : alice**，下方是每 30 秒更換的 6 位數。

掃不到時：改選「輸入設定金鑰」，帳號填 `alice`，金鑰貼上綁定頁的文字密鑰，類型選「時間型」。

## 步驟 5：輸入 6 位數，確認啟用

把手機上**目前顯示**的 6 位數填進網頁欄位，按「確認並啟用」。看到下面的黃色提示、狀態變成「已啟用」就成功了。

![啟用成功](images/05-enabled.png)

## 步驟 6：登出，再登入一次

按「登出」，重新用 `alice`／`password123` 登入。這次**不會**直接進個人頁，而是停在第二步：

![第二步：輸入動態碼](images/06-verify.png)

順便試試：此時在網址列直接輸入 `http://localhost:8080/profile`，仍然會被導回這一頁。

## 步驟 7：輸入正確的動態碼

輸入手機上目前的 6 位數，按「驗證」→ 進入個人頁，登入完成。

## 步驟 8：測試錯誤防護

登出後重新登入，在第二步**故意輸入錯誤的數字**（例如 `000000`）：

![動態碼錯誤](images/07-verify-error.png)

連續錯 5 次會被強制登出，必須從帳號密碼重新開始：

![錯誤次數過多，強制登出](images/08-locked.png)

## 另一個帳號：bob（已預先綁定，手動輸入金鑰）

不想走綁定流程，可以直接測第二步：

1. Authenticator 按「＋」→「輸入設定金鑰」。
2. 帳號填 `bob`，金鑰填 `JBSWY3DPEHPK3PXP`，類型選「時間型」，儲存。
3. 網頁用 `bob`／`password123` 登入，輸入 App 上 `bob` 那一筆的 6 位數。

## 驗證資料庫

```sql
USE totp_demo;
SELECT username, totp_secret, totp_enabled FROM app_user;
```

| 時間點 | alice 的 `totp_secret` | alice 的 `totp_enabled` |
|---|---|---|
| 步驟 5 之前 | `NULL` | 0 |
| 步驟 5 之後 | 一串 32 字元密鑰 | 1 |

最後在執行應用的終端機按 **Ctrl+C**，資料表會被刪除（印出「已刪除資料表 app_user」）；下次啟動回到初始狀態。手機 App 裡的舊帳戶可以直接刪掉，重新綁定即可。

## 常見問題

| 現象 | 原因與解法 |
|---|---|
| 動態碼一直錯 | 手機時間沒同步：設為自動。或看錯帳戶（alice／bob 各有一筆） |
| 剛輸入就過期 | App 倒數快結束時，等下一組再輸入 |
| 重啟應用後 alice 的碼失效 | 重啟會重建資料表，alice 回到未啟用；刪掉 App 裡舊的那筆，重新掃描 |
| 掃不到 QR Code | 調高螢幕亮度、放大瀏覽器畫面，或改用「輸入設定金鑰」 |
