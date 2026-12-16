import { useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAsync } from '../components/useAsync.js';
import { useAuth } from '../context/AuthContext.jsx';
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
  const { isAdmin } = useAuth();
  const load = useCallback(() => shopApi.getProduct(id), [id]);
  const { data: p, loading, error } = useAsync(load);

  if (loading) return <p className="text-secondary">載入中…</p>;
  if (error) return <><div className="alert alert-danger" role="alert">{error}</div><Link to="/">← 回商品列表</Link></>;
  const soldOut = p.quantity <= 0;
  return (
    <section className="detail card p-3 p-md-4"><div className="row g-4">
      <div className="col-md-5"><div className="thumb big rounded-3" style={{ background: productVisual(p).background }} aria-hidden="true">
        <span className="thumb-icon">{productVisual(p).icon}</span>
      </div></div>
      <div className="col-md-7">
        <h1 className="h2 fw-bold">{p.name}</h1>
        <p className="price big mb-3">{formatPrice(p.price)}</p>
        {p.categories?.length > 0 && (
          <div className="d-flex flex-wrap gap-2 mb-3" aria-label="商品分類">
            {p.categories.map((c) => <span key={c.id} className="badge rounded-pill text-bg-light border">{c.name}</span>)}
          </div>
        )}
        <p>{p.description}</p>
        <p className={soldOut ? 'text-danger fw-bold' : 'text-success'}>{soldOut ? '已售完' : `庫存 ${p.quantity}`}</p>
        {!isAdmin && <button className="btn btn-primary" disabled={soldOut} onClick={() => dispatch({ type: 'add', product: p })}>加入購物車</button>}
        <p className="mt-3"><Link to="/">← 回商品列表</Link></p>
      </div>
    </div></section>
  );
}
