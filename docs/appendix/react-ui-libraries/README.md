# 附錄：React UI 套件怎麼選、怎麼用

> 對應範例：[`examples/unit-17b-shop-frontend`](../../../examples/unit-17b-shop-frontend)（導覽列與商品卡片已改用 React-Bootstrap）。

## 1. 先決定：要不要用 UI 套件？

```mermaid
flowchart TD
    A[要做畫面] --> B{需要自己的品牌風格?}
    B -- 是，且要完全客製 --> C[shadcn/ui + Tailwind<br/>或自寫 CSS]
    B -- 否，要快速做出完整後台 --> D{公司/專題已有規範?}
    D -- Material --> E[MUI]
    D -- 企業後台、表格表單多 --> F[Ant Design]
    D -- 沒有，學員已會 Bootstrap --> G[React-Bootstrap]
```

## 2. 五套常用套件一覽

| 套件 | 官方網站（原始文件） | 安裝 | 特色 |
|---|---|---|---|
| React-Bootstrap | https://react-bootstrap.github.io/ | `npm i react-bootstrap bootstrap` | Bootstrap 5 的 React 元件版，學習成本最低 |
| MUI (Material UI) | https://mui.com/material-ui/getting-started/ | `npm i @mui/material @emotion/react @emotion/styled` | Material 風格，元件最齊全 |
| Ant Design | https://ant.design/docs/react/introduce | `npm i antd` | 企業後台；表格、表單、分頁功能完整，有中文文件 |
| shadcn/ui | https://ui.shadcn.com/docs | `npx shadcn@latest init`（需 Tailwind） | 元件原始碼複製進專案，可完全改寫 |
| Chakra UI | https://chakra-ui.com/docs/get-started | `npm i @chakra-ui/react @emotion/react` | 以 props 寫樣式，無障礙佳 |

> 版本更新很快，安裝指令與 Provider 寫法以官方文件為準。

## 3. 同一個「加入購物車」按鈕，五種寫法

```jsx
// React-Bootstrap（本範例採用）
import { Button } from 'react-bootstrap';
<Button variant="primary" size="sm" onClick={add}>加入購物車</Button>

// MUI
import Button from '@mui/material/Button';
<Button variant="contained" size="small" onClick={add}>加入購物車</Button>

// Ant Design
import { Button } from 'antd';
<Button type="primary" size="small" onClick={add}>加入購物車</Button>

// shadcn/ui（元件在你的專案 components/ui/button.tsx）
import { Button } from '@/components/ui/button';
<Button size="sm" onClick={add}>加入購物車</Button>

// Chakra UI
import { Button } from '@chakra-ui/react';
<Button colorPalette="blue" size="sm" onClick={add}>加入購物車</Button>
```

## 4. 本專案的導入範例：class → 元件

只換寫法，版面與測試結果不變（33 個測試全過）。

| 畫面元素 | 原本（Bootstrap class） | 現在（React-Bootstrap） |
|---|---|---|
| 導覽列 | `<nav className="navbar navbar-expand-md">` + 自己用 state 控制收合 | `<Navbar expand="md" collapseOnSelect>` + `<Navbar.Toggle>`，收合自動處理 |
| 導覽連結 | `<NavLink className="nav-link">` | `<Nav.Link as={NavLink} to="/">` |
| 徽章 | `<span className="badge rounded-pill">` | `<Badge pill>` |
| 按鈕 | `<button className="btn btn-primary btn-sm">` | `<Button size="sm">` |
| 商品卡片 | `<article className="card">` + `card-body` | `<Card as="article">` + `<Card.Body>` / `<Card.Title>` |

重點觀念：
- `as={Link}`：讓元件渲染成 react-router 的 `Link`，維持單頁導覽（不重新載入頁面）。
- 用 `as` 渲染成非 `<a href>` 時，React-Bootstrap 會補 `role="button"`；要保持連結語意（也方便測試用 `getByRole('link')`）就加 `role="link"`。
- 仍需引入 Bootstrap CSS（`import 'bootstrap/dist/css/bootstrap.min.css'`），React-Bootstrap 只提供元件，不含樣式。

## 5. 選型建議

- 課堂示範、學員剛學 React：**React-Bootstrap**。
- 期末專題想做後台表格：可自選 **Ant Design** 或 **MUI**。
- 想要現代、可完全客製的外觀：**shadcn/ui**，但要先學 Tailwind，列為補充閱讀。
