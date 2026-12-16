import { Link } from 'react-router-dom';
import { Button, Card } from 'react-bootstrap';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * 商品卡片（React-Bootstrap 的 Card / Button 元件）：示意圖、名稱、價格與「加入購物車」；
 * 庫存 ≤ 5 顯示「僅剩 N 件」，為 0 時蓋上斜斜的「已售完」印章。
 * @param {{product: {id:number,name:string,price:number,quantity:number}}} props 商品
 * @returns {JSX.Element} 卡片
 */
export default function ProductCard({ product }) {
  const { dispatch } = useCart();
  const { isAdmin } = useAuth();
  const soldOut = product.quantity <= 0;
  const low = !soldOut && product.quantity <= 5;
  const { icon, background } = productVisual(product);
  return (
    <Card as="article" className={soldOut ? 'h-100 product sold-out' : 'h-100 product'}>
      <Link to={`/products/${product.id}`} className="thumb card-img-top" style={{ background }} aria-hidden="true" tabIndex={-1}>
        <span className="thumb-icon">{icon}</span>
        {soldOut && <span className="stamp">已售完</span>}
      </Link>
      <Card.Body className="d-flex flex-column">
        <Card.Title as="h3" className="h6 mb-1"><Link to={`/products/${product.id}`} className="text-reset text-decoration-none">{product.name}</Link></Card.Title>
        {low && <p className="text-danger fw-bold small mb-0">僅剩 {product.quantity} 件</p>}
        {product.categories?.length > 0 && (
          <div className="d-flex flex-wrap gap-1 mt-1" aria-label="商品分類">
            {product.categories.map((c) => <span key={c.id} className="badge rounded-pill text-bg-light border">{c.name}</span>)}
          </div>
        )}
        <div className="d-flex justify-content-between align-items-center mt-auto pt-3">
          <p className="price mb-0">{formatPrice(product.price)}</p>
          {!isAdmin && (
          <Button size="sm" disabled={soldOut} onClick={() => dispatch({ type: 'add', product })}>
            {soldOut ? '缺貨' : '加入購物車'}
          </Button>
          )}
        </div>
      </Card.Body>
    </Card>
  );
}
