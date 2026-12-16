import { Route, Routes } from 'react-router-dom';
import VersionInfo from './components/VersionInfo.jsx';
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
import AdminOrdersPage from './pages/AdminOrdersPage.jsx';
import AdminCategoriesPage from './pages/AdminCategoriesPage.jsx';
import ForgotPasswordPage from './pages/ForgotPasswordPage.jsx';
import ResetPasswordPage from './pages/ResetPasswordPage.jsx';

/**
 * 根元件：導覽列 + 路由表（規格 §5 的 7 個頁面，另加後台全部訂單 /admin/orders）。
 * 受保護頁面用 RequireAuth 包起來；整個路由區用 ErrorBoundary 包住，渲染錯誤時顯示備援畫面。
 * @returns {JSX.Element} 應用程式畫面
 */
export default function App() {
  return (
    <>
      <Navbar />
      <main className="container py-4">
        <ErrorBoundary>
        <Routes>
          <Route path="/" element={<ProductListPage />} />
          <Route path="/products/:id" element={<ProductDetailPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/reset-password" element={<ResetPasswordPage />} />
          <Route path="/orders" element={<RequireAuth><OrdersPage /></RequireAuth>} />
          <Route path="/admin/products" element={<RequireAuth admin><AdminProductsPage /></RequireAuth>} />
          <Route path="/admin/orders" element={<RequireAuth admin><AdminOrdersPage /></RequireAuth>} />
          <Route path="/admin/categories" element={<RequireAuth admin><AdminCategoriesPage /></RequireAuth>} />
          <Route path="*" element={<p className="text-secondary">404：找不到頁面</p>} />
        </Routes>
        </ErrorBoundary>
      </main>
      <footer className="footer container row py-4 mt-4 mx-auto small text-secondary">
        <div className="col-md-6">
          <strong>迷你商店</strong>
          <p>教學用的電商範例，資料為虛構。</p>
        </div>
        <div className="col-md-3">
          <strong>購物說明</strong>
          <p>配送與運費</p>
          <p>退換貨規則</p>
        </div>
        <div className="col-md-3">
          <strong>課程</strong>
          <p>期末專題前端與後端參考實作</p>
          <VersionInfo />
        </div>
      </footer>
    </>
  );
}
