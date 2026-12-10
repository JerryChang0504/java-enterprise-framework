# Unit 11 - React 開發環境建置

## 這個範例示範什麼

這是用 `npm create vite@latest` 建立的最小 React 專案（Vite 官方模板，輕量註解過），目的是確認開發環境（Node.js、npm、Vite）都裝好了，並認識一個 React 專案的基本檔案結構：

- `index.html`：SPA 唯一的 HTML 進入點
- `src/main.jsx`：應用程式進入點，把 `<App />` 掛載到 `#root`
- `src/App.jsx`：根元件，一個簡單的計數器按鈕
- `vite.config.js`：Vite 建置設定

## 怎麼執行

```bash
npm install
npm run dev
```

接著打開終端機顯示的網址（預設 `http://localhost:5173`）。

打包驗證（非必要，練習重點在跑起來即可）：

```bash
npm run build
npm run preview
```

## 建議的 VS Code 擴充套件

- **ES7+ React/Redux/React-Native snippets**：打 `rfc` 快速產生函式型元件骨架
- **Prettier - Code formatter**：統一程式碼格式，建議搭配存檔時自動格式化

## 測試

```bash
npm test
```

共 2 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-11-react-env-setup/README.md](../../docs/unit-11-react-env-setup/README.md)
