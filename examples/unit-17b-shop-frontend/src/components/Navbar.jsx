import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';

/**
 * 頂部導覽列：商標、頁面連結、購物車件數、登入狀態。
 * 權限差異直接反映在這裡：訪客只看到「商品」與登入；會員多「我的訂單」；管理員再多「後台」，
 * 並以角色標籤標示身分。
 * @returns {JSX.Element} 導覽列
 */
export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();

  return (
    <>
      <div className="promo">全館滿 NT$ 1,000 免運，下單即扣庫存</div>
      <header className="nav">
        <Link to="/" className="brand">迷你商店</Link>
        <nav>
          <NavLink to="/" end>商品</NavLink>
          {user && <NavLink to="/orders">我的訂單</NavLink>}
          {isAdmin && <NavLink to="/admin/products">後台</NavLink>}
        </nav>
        <div className="nav-right">
          <Link to="/cart" className="cart-link" aria-label="購物車">
            <span aria-hidden="true">🛒</span>
            <span className="badge" data-testid="cart-count">{count}</span>
          </Link>
          {user ? (
            <>
              <span className="who">
                {user.name}
                <span className={isAdmin ? 'role admin' : 'role'}>{isAdmin ? '管理員' : '會員'}</span>
              </span>
              <button className="btn ghost small" onClick={() => { logout(); navigate('/'); }}>登出</button>
            </>
          ) : (
            <Link to="/login" className="btn small">登入</Link>
          )}
        </div>
      </header>
    </>
  );
}
