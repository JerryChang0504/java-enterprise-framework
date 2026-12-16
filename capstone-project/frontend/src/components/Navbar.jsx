import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Badge, Button, Container, Nav, Navbar as BsNavbar } from 'react-bootstrap';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';

/**
 * 頂部導覽列（React-Bootstrap 的 Navbar / Nav / Badge / Button 元件）：商標、頁面連結、購物車件數、登入狀態。
 * 權限差異直接反映在這裡：訪客只看到「商品」與登入；會員多「我的訂單」；管理員不買東西，改看「後台」與「全部訂單」（也沒有購物車），
 * 並以角色標籤標示身分。小螢幕的漢堡選單由 `BsNavbar.Toggle` / `collapseOnSelect` 自動處理，
 * 不必自己寫 state。`Nav.Link as={NavLink}` 讓 react-router 的 active 樣式與 Bootstrap 並存。
 * @returns {JSX.Element} 導覽列
 */
export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();

  return (
    <>
      <div className="promo text-center small py-1">全館滿 NT$ 1,000 免運，下單即扣庫存</div>
      <BsNavbar expand="md" bg="white" className="border-bottom" sticky="top" collapseOnSelect>
        <Container>
          <BsNavbar.Brand as={Link} to="/" className="fw-bold">迷你商店</BsNavbar.Brand>
          <BsNavbar.Toggle aria-controls="main-nav" aria-label="展開選單" />
          <BsNavbar.Collapse id="main-nav">
            <Nav className="me-auto">
              <Nav.Link as={NavLink} to="/" end eventKey="home">商品</Nav.Link>
              {user && !isAdmin && <Nav.Link as={NavLink} to="/orders" eventKey="orders">我的訂單</Nav.Link>}
              {isAdmin && <Nav.Link as={NavLink} to="/admin/products" eventKey="admin">後台</Nav.Link>}
              {isAdmin && <Nav.Link as={NavLink} to="/admin/categories" eventKey="admin-categories">分類</Nav.Link>}
              {isAdmin && <Nav.Link as={NavLink} to="/admin/orders" eventKey="admin-orders">全部訂單</Nav.Link>}
            </Nav>
            <div className="d-flex align-items-center gap-3">
              {!isAdmin && (
              <Link to="/cart" className="position-relative text-decoration-none fs-5" aria-label="購物車">
                <span aria-hidden="true">🛒</span>
                <Badge pill className="position-absolute top-0 start-100 translate-middle bg-crema" data-testid="cart-count">{count}</Badge>
              </Link>
              )}
              {user ? (
                <>
                  <span className="who d-flex align-items-center gap-2 small">
                    {user.name}
                    <Badge bg={isAdmin ? 'success' : 'secondary'}>{isAdmin ? '管理員' : '會員'}</Badge>
                  </span>
                  <Button variant="outline-primary" size="sm" onClick={() => { logout(); navigate('/'); }}>登出</Button>
                </>
              ) : (
                <Button as={Link} to="/login" size="sm" role="link">登入</Button>
              )}
            </div>
          </BsNavbar.Collapse>
        </Container>
      </BsNavbar>
    </>
  );
}
