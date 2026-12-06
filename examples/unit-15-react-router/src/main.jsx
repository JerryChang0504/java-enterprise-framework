import React from 'react';
import { createRoot } from 'react-dom/client';
import { RouterProvider } from 'react-router-dom';
import { router } from './router.jsx';
import './index.css';

/**
 * 應用程式進入點（entry point）。
 * 用 RouterProvider 掛載整個路由設定（router.jsx），而非直接渲染單一 <App />。
 */
createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <RouterProvider router={router} />
  </React.StrictMode>
);
