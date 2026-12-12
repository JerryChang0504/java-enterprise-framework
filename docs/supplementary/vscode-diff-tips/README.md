# 補充：VS Code 差異比較的使用與設定

> 本篇不屬於 96 小時課程，是 IDE 使用技巧的補充。

## 1. 學習目標

- 在 VS Code 看出「改了什麼」，commit 前自己先檢查一遍。
- 把差異比較切成**左右並排**（左：舊版，右：新版）。
- 知道哪些設定與外掛可以讓比較更順手。

## 2. 為什麼要看差異

commit 前先看差異，能確認：沒有誤改的檔案、沒有遺留的除錯程式碼、沒有不該提交的帳密。
`git diff` 在終端機也能看，但 VS Code 的畫面更直觀。

## 3. 開啟差異比較

1. 左側點「原始檔控制」（Source Control）圖示。
2. 在「變更」清單點一個檔案，右側就會開啟該檔案的差異比較。

![開啟差異比較](images/01-open-diff.png)
<!-- 預留圖片 1：Source Control 面板點選檔案後出現的差異比較視窗 -->

## 4. 切換左右並排與內嵌檢視

- **並排（Side by Side）**：左邊是修改前，右邊是修改後，最適合逐段對照。
- **內嵌（Inline）**：新舊內容上下交錯在同一欄。

切換方式：差異比較視窗右上角按 `⋯`，勾選或取消「Inline View」。

![Inline View 選項位置](images/02-inline-view-toggle.png)
<!-- 預留圖片 2：右上角 ⋯ 選單中「Inline View」的位置 -->

視窗太窄時，VS Code 會自動改成內嵌檢視；放寬視窗，或參考下一節的設定避免這件事。

## 5. 相關設定

開啟設定：`Ctrl+,`，搜尋 `diffEditor`；或直接編輯 `settings.json`。

| 設定 | 建議值 | 作用 |
|---|---|---|
| `diffEditor.renderSideBySide` | `true` | 預設用左右並排 |
| `diffEditor.useInlineViewWhenSpaceIsLimited` | `false` | 視窗窄時也不要自動改成內嵌 |
| `diffEditor.ignoreTrimWhitespace` | `false` | 不忽略行首行尾空白的差異 |
| `diffEditor.renderIndicators` | `true` | 在變更旁顯示 `+`／`-` 標記 |

```json
{
  "diffEditor.renderSideBySide": true,
  "diffEditor.useInlineViewWhenSpaceIsLimited": false
}
```

![設定畫面](images/03-settings-diffeditor.png)
<!-- 預留圖片 3：設定中搜尋 diffEditor.renderSideBySide 的畫面 -->

> 設定名稱可能隨 VS Code 版本調整；找不到時，在設定搜尋框輸入 `diffEditor` 看有哪些項目。

## 6. 外掛補充（選用）

- **GitLens**：每一行顯示是誰、何時改的，也能比較任意兩個分支或提交。
- **Git Graph**：用圖形化的分支圖瀏覽提交，點提交即可看左右差異。

## 7. 小結與下一步

- 平常用內建差異比較就夠用，記得切成並排。
- commit 前先看一遍差異。
- 想看歷史與分支，再裝 GitLens 或 Git Graph。