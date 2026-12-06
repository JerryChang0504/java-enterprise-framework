import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import './index.css';

/**
 * 應用程式進入點（entry point）。
 * 把 <App /> 掛載到 index.html 裡的 <div id="root"></div>。
 */
createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
