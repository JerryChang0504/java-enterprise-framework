# Unit 12 - JSX 與元件化思維

## 這個範例示範什麼

把一份「個人簡介」頁面拆解成三個元件：

- `Header`：純粹的標題區塊，不需要 props
- `ProfileCard`：透過 Props（`name`/`title`/`bio`/`skills`）接收內容，示範元件可重用
- `Footer`：透過 `children` props 顯示標籤內夾的內容

練習重點是「拆分思維」——同一個 `ProfileCard` 元件，只要換傳進去的 props，就能顯示不同人的簡介。

## 專案結構

```
src/
├── main.jsx                  進入點，把 <App /> 掛到 #root
├── App.jsx                   組合畫面的根元件
├── index.css                 全域樣式
└── components/               可重用的 UI 元件
    ├── Header.jsx            頁首
    ├── ProfileCard.jsx       接收 props 的個人資料卡
    └── Footer.jsx            頁尾
```

## 怎麼執行

```bash
npm install
npm run dev
```

打開終端機顯示的網址（預設 `http://localhost:5173`）。

## 延伸練習

試著在 `App.jsx` 裡多渲染一個 `<ProfileCard>`，傳入不同的姓名與技能，觀察同一個元件如何重複使用。

## 測試

```bash
npm test
```

共 4 個自動化測試。含流程圖、逐步操作、預期結果、故意弄壞程式的驗證實驗與失敗排查，請看 **[TESTING.md](TESTING.md)**。

## 對應講義

[docs/unit-12-react-basics/README.md](../../docs/unit-12-react-basics/README.md)
