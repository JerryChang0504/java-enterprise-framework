import { Link } from 'react-router-dom';
import { useCart } from '../context/CartContext.jsx';
import { formatPrice } from '../utils/jwt.js';

/**
 * 商品卡片：名稱、價格、庫存狀態與「加入購物車」。
 * @param {{product: {id:number,name:string,price:number,quantity:number}}} props 商品
 * @returns {JSX.Element} 卡片
 */
export default function ProductCard({ product }) {
  const { dispatch } = useCart();
  const soldOut = product.quantity <= 0;
  return (
    <article className="card product">
      <div className="thumb" aria-hidden="true">{product.name.slice(0, 1)}</div>
      <h3><Link to={`/products/${product.id}`}>{product.name}</Link></h3>
      <p className="price">{formatPrice(product.price)}</p>
      <p className={soldOut ? 'stock out' : 'stock'}>{soldOut ? '已售完' : `庫存 ${product.quantity}`}</p>
      <button className="btn" disabled={soldOut} onClick={() => dispatch({ type: 'add', product })}>
        加入購物車
      </button>
    </article>
  );
}
