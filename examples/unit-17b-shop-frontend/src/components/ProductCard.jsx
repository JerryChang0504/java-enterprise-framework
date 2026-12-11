import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * 商品卡片（Bootstrap card）：示意圖、名稱、價格與「加入購物車」；
 * 庫存 ≤ 5 顯示「僅剩 N 件」，為 0 時蓋上斜斜的「已售完」印章。
 * @param {{product: {id:number,name:string,price:number,quantity:number}}} props 商品
 * @returns {JSX.Element} 卡片
 */
export default function ProductCard({ product }) {
  const { dispatch } = useCart();
  const soldOut = product.quantity <= 0;
  const low = !soldOut && product.quantity <= 5;
  const { icon, background } = productVisual(product);
  return (
    <article className={soldOut ? 'card h-100 product sold-out' : 'card h-100 product'}>
      <Link to={`/products/${product.id}`} className="thumb card-img-top" style={{ background }} aria-hidden="true" tabIndex={-1}>
        <span className="thumb-icon">{icon}</span>
        {soldOut && <span className="stamp">已售完</span>}
      </Link>
      <div className="card-body d-flex flex-column">
        <h3 className="h6 card-title mb-1"><Link to={`/products/${product.id}`} className="text-reset text-decoration-none stretched-link-off">{product.name}</Link></h3>
        {low && <p className="text-danger fw-bold small mb-0">僅剩 {product.quantity} 件</p>}
        <div className="d-flex justify-content-between align-items-center mt-auto pt-3">
          <p className="price mb-0">{formatPrice(product.price)}</p>
          <button className="btn btn-primary btn-sm" disabled={soldOut} onClick={() => dispatch({ type: 'add', product })}>
            {soldOut ? '缺貨' : '加入購物車'}
          </button>
        </div>
      </div>
    </article>
  );
}
