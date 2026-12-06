import { useState } from 'react';

/**
 * 根元件：Vite 預設模板的最小示範。
 * 目的只是確認「環境裝好了、npm run dev 跑得起來」，
 * 內容刻意保持簡單，重點是練習從 0 建立一個 Vite + React 專案。
 * 內部用 useState 管理一個簡單的點擊次數計數器，驗證元件能正常重新渲染。
 * @returns {JSX.Element} 顯示歡迎訊息與點擊計數器的畫面
 */
function App() {
  const [count, setCount] = useState(0);

  return (
    <div style={{ fontFamily: 'sans-serif', textAlign: 'center', marginTop: '4rem' }}>
      <h1>Unit 11：React 開發環境建置</h1>
      <p>如果你看到這個畫面，代表 Vite 開發伺服器已經成功啟動！</p>
      <button onClick={() => setCount((prev) => prev + 1)}>
        你點擊了 {count} 次
      </button>
      <p style={{ color: '#888', marginTop: '2rem' }}>
        修改 <code>src/App.jsx</code> 並存檔，畫面會立刻熱更新（HMR），不需要重新整理瀏覽器。
      </p>
    </div>
  );
}

export default App;
