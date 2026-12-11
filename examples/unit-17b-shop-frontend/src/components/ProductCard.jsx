import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * 商品卡片，版型仿咖啡豆包裝上的吊牌：示意圖在上，下方是名稱與價格；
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
    <article className={soldOut ? 'product sold-out' : 'product'}>
      <Link to={`/products/${product.id}`} className="thumb" style={{ background }} aria-hidden="true" tabIndex={-1}>
        <span className="thumb-icon">{icon}</span>
        {soldOut && <span className="stamp">已售完</span>}
      </Link>
      <div className="product-body">
        <h3><Link to={`/products/${product.id}`}>{product.name}</Link></h3>
        {low && <p className="low">僅剩 {product.quantity} 件</p>}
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
