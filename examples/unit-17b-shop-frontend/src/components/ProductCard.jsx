import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * 商品卡片：示意圖（含庫存徽章）、名稱、價格與「加入購物車」。
 * @param {{product: {id:number,name:string,price:number,quantity:number}}} props 商品
 * @returns {JSX.Element} 卡片
 */
export default function ProductCard({ product }) {
  const { dispatch } = useCart();
  const soldOut = product.quantity <= 0;
  const low = !soldOut && product.quantity <= 5;
  const { icon, background } = productVisual(product);
  return (
    <article className="card product">
      <Link to={`/products/${product.id}`} className="thumb" style={{ background }} aria-hidden="true" tabIndex={-1}>
        <span className="thumb-icon">{icon}</span>
        {soldOut && <span className="badge-tag dark">已售完</span>}
        {low && <span className="badge-tag hot">僅剩 {product.quantity} 件</span>}
      </Link>
      <div className="product-body">
        <h3><Link to={`/products/${product.id}`}>{product.name}</Link></h3>
        <div className="product-foot">
          <p className="price">{formatPrice(product.price)}</p>
          <button className="btn small" disabled={soldOut} onClick={() => dispatch({ type: 'add', product })}>
            {soldOut ? '缺貨' : '加入購物車'}
          </button>
        </div>
      </div>
    </article>
  );
}
