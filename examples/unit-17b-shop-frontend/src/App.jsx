import { Route, Routes } from 'react-router-dom';
import ErrorBoundary from './components/ErrorBoundary.jsx';
import Navbar from './components/Navbar.jsx';
import RequireAuth from './components/RequireAuth.jsx';
import ProductListPage from './pages/ProductListPage.jsx';
import ProductDetailPage from './pages/ProductDetailPage.jsx';
import CartPage from './pages/CartPage.jsx';
import LoginPage from './pages/LoginPage.jsx';
import RegisterPage from './pages/RegisterPage.jsx';
import OrdersPage from './pages/OrdersPage.jsx';
import AdminProductsPage from './pages/AdminProductsPage.jsx';

/**
 * 根元件：導覽列 + 路由表（規格 §5 的 7 個頁面）。
 * 受保護頁面用 RequireAuth 包起來；整個路由區用 ErrorBoundary 包住，渲染錯誤時顯示備援畫面。
 * @returns {JSX.Element} 應用程式畫面
 */
export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <ErrorBoundary>
        <Routes>
          <Route path="/" element={<ProductListPage />} />
          <Route path="/products/:id" element={<ProductDetailPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/orders" element={<RequireAuth><OrdersPage /></RequireAuth>} />
          <Route path="/admin/products" element={<RequireAuth admin><AdminProductsPage /></RequireAuth>} />
          <Route path="*" element={<p className="muted">404：找不到頁面</p>} />
        </Routes>
        </ErrorBoundary>
      </main>
      <footer className="footer">Unit 17b · 迷你電商前端（教學用）</footer>
    </>
  );
}
