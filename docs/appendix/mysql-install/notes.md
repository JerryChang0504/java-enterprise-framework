# 安裝 MySQL

> 原始講義：https://hackmd.io/srqrxMo6RzuxTLOkY-2esg

## 學習目標

- 能在 Windows 上完成 MySQL 的安裝與移除

## 課堂重點

- 安裝：至 MySQL 官方 Community Downloads 頁面下載安裝檔，頁面上可選擇「No thanks, just start my download」略過登入
- 安裝類型選擇 **Custom**，勾選安裝 **Server** 與 **Workbench** 元件後執行安裝
- 依安裝精靈指示完成其餘步驟，包含設定 root 密碼（範例使用 `root` 作示範密碼，僅適合本機練習，正式環境應使用高強度密碼）
- 完成後點選 Finish 結束安裝流程
- 移除／重灌前建議先徹底移除舊版 MySQL：從 Windows 應用程式清單解除安裝相關程式，刪除 `C:\ProgramData`、`C:\Program Files` 以及使用者設定檔下 `AppData\Roaming` 內殘留的 MySQL 資料夾，然後重新開機

## 常見問題

- 若安裝後仍無法正常連線，優先確認是否有殘留的舊版安裝檔案未清乾淨
