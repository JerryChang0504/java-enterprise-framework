import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';

/**
 * 頂部導覽列（Bootstrap navbar）：商標、頁面連結、購物車件數、登入狀態。
 * 權限差異直接反映在這裡：訪客只看到「商品」與登入；會員多「我的訂單」；管理員再多「後台」，
 * 並以角色標籤標示身分。小螢幕時收合成漢堡選單（用 React state 控制，不需要 Bootstrap 的 JS）。
 * @returns {JSX.Element} 導覽列
 */
export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const linkClass = ({ isActive }) => (isActive ? 'nav-link active' : 'nav-link');

  return (
    <>
      <div className="promo text-center small py-1">全館滿 NT$ 1,000 免運，下單即扣庫存</div>
      <nav className="navbar navbar-expand-md bg-white border-bottom sticky-top">
        <div className="container">
          <Link to="/" className="navbar-brand fw-bold">迷你商店</Link>
          <button className="navbar-toggler" type="button" aria-label="展開選單" aria-expanded={open} onClick={() => setOpen(!open)}>
            <span className="navbar-toggler-icon" />
          </button>
          <div className={open ? 'collapse navbar-collapse show' : 'collapse navbar-collapse'} onClick={() => setOpen(false)}>
            <ul className="navbar-nav me-auto">
              <li className="nav-item"><NavLink to="/" end className={linkClass}>商品</NavLink></li>
              {user && <li className="nav-item"><NavLink to="/orders" className={linkClass}>我的訂單</NavLink></li>}
              {isAdmin && <li className="nav-item"><NavLink to="/admin/products" className={linkClass}>後台</NavLink></li>}
            </ul>
            <div className="d-flex align-items-center gap-3">
              <Link to="/cart" className="position-relative text-decoration-none fs-5" aria-label="購物車">
                <span aria-hidden="true">🛒</span>
                <span className="badge rounded-pill position-absolute top-0 start-100 translate-middle bg-crema" data-testid="cart-count">{count}</span>
              </Link>
              {user ? (
                <>
                  <span className="who d-flex align-items-center gap-2 small">
                    {user.name}
                    <span className={isAdmin ? 'badge text-bg-success' : 'badge text-bg-secondary'}>{isAdmin ? '管理員' : '會員'}</span>
                  </span>
                  <button className="btn btn-outline-primary btn-sm" onClick={() => { logout(); navigate('/'); }}>登出</button>
                </>
              ) : (
                <Link to="/login" className="btn btn-primary btn-sm">登入</Link>
              )}
            </div>
          </div>
        </div>
      </nav>
    </>
  );
}
