import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import './index.css';

// 這是整個 React 應用程式的進入點：
// 把 <App /> 掛載（mount）到 index.html 裡的 <div id="root"></div>
createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
