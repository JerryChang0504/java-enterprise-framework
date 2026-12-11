import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';

/**
 * 頂部導覽列：商標、頁面連結、購物車件數徽章、登入/登出。
 * @returns {JSX.Element} 導覽列
 */
export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();

  return (
    <header className="nav">
      <Link to="/" className="brand">迷你<em>商店</em></Link>
      <nav>
        <NavLink to="/" end>商品</NavLink>
        {user && <NavLink to="/orders">我的訂單</NavLink>}
        {isAdmin && <NavLink to="/admin/products">後台</NavLink>}
      </nav>
      <div className="nav-right">
        <Link to="/cart" className="cart-link" aria-label="購物車">
          購物車 <span className="badge" data-testid="cart-count">{count}</span>
        </Link>
        {user ? (
          <>
            <span className="muted">{user.name}</span>
            <button className="btn ghost" onClick={() => { logout(); navigate('/'); }}>登出</button>
          </>
        ) : (
          <Link to="/login" className="btn">登入</Link>
        )}
      </div>
    </header>
  );
}
