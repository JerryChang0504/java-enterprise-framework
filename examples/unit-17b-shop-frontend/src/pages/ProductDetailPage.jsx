import { useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAsync } from '../components/useAsync.js';
import { useCart } from '../context/CartContext.jsx';
import { shopApi } from '../api/shopApi.js';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * /products/:id 商品詳情（F3）：名稱、價格、庫存、說明。404 顯示友善訊息。
 * @returns {JSX.Element} 詳情頁
 */
export default function ProductDetailPage() {
  const { id } = useParams();
  const { dispatch } = useCart();
  const load = useCallback(() => shopApi.getProduct(id), [id]);
  const { data: p, loading, error } = useAsync(load);

  if (loading) return <p className="muted">載入中…</p>;
  if (error) return <><p className="alert error" role="alert">{error}</p><Link to="/">← 回商品列表</Link></>;
  const soldOut = p.quantity <= 0;
  return (
    <section className="detail card">
      <div className="thumb big" style={{ background: productVisual(p).background }} aria-hidden="true">
        <span className="thumb-icon">{productVisual(p).icon}</span>
      </div>
      <div>
        <h1>{p.name}</h1>
        <p className="price big">{formatPrice(p.price)}</p>
        <p>{p.description}</p>
        <p className={soldOut ? 'stock out' : 'stock'}>{soldOut ? '已售完' : `庫存 ${p.quantity}`}</p>
        <button className="btn" disabled={soldOut} onClick={() => dispatch({ type: 'add', product: p })}>加入購物車</button>
        <p><Link to="/">← 回商品列表</Link></p>
      </div>
    </section>
  );
}
