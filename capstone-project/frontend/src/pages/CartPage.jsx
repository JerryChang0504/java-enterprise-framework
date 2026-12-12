import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCart } from '../context/CartContext.jsx';
import { shopApi } from '../api/shopApi.js';
import { errorMessage } from '../api/http.js';
import { formatPrice } from '../utils/jwt.js';
import { productVisual } from '../utils/productVisual.js';

/**
 * /cart 購物車與結帳（F4、F5）。
 * 結帳送出 POST /api/orders；409 庫存不足時顯示後端訊息並保留購物車；成功才清空並導向訂單頁。
 * 未登入按結帳 → 導向登入頁，登入後回到購物車。
 * @returns {JSX.Element} 購物車頁
 */
export default function CartPage() {
  const { items, total, dispatch } = useCart();
  const { user, isAdmin } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  // 管理員不購物：直接輸入 /cart 也導回首頁
  if (isAdmin) return <Navigate to="/" replace />;

  /** 結帳。 */
  async function checkout() {
    if (!user) return navigate('/login', { state: { from: '/cart' } });
    setBusy(true); setError('');
    try {
      await shopApi.createOrder({ items: items.map((i) => ({ productId: i.productId, quantity: i.quantity })) });
      dispatch({ type: 'clear' });
      navigate('/orders', { state: { justOrdered: true } });
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setBusy(false);
    }
  }

  if (items.length === 0) {
    return (
      <section className="empty text-center py-5">
        <h1 className="h3 fw-bold">購物車</h1>
        <p className="text-secondary">購物車是空的，先去挑一件喜歡的商品吧。</p>
        <Link to="/" className="btn btn-primary">逛逛商品</Link>
      </section>
    );
  }
  return (
    <section>
      <h1 className="h3 fw-bold mb-3">購物車</h1>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <div className="row g-4 align-items-start">
        <div className="col-lg-8">
          <ul className="list-group">
            {items.map((i) => {
              const v = productVisual({ id: i.productId, name: i.name });
              return (
                <li key={i.productId} className="list-group-item cart-row d-flex flex-wrap align-items-center gap-3 py-3">
                  <span className="cart-thumb" style={{ background: v.background }} aria-hidden="true">{v.icon}</span>
                  <div className="flex-grow-1">
                    <strong className="d-block">{i.name}</strong>
                    <span className="text-secondary small">{formatPrice(i.price)}</span>
                  </div>
                  <div className="input-group input-group-sm stepper" style={{ width: 130 }}>
                    <button type="button" className="btn btn-outline-secondary" aria-label={`減少 ${i.name}`} onClick={() => dispatch({ type: 'setQty', productId: i.productId, quantity: i.quantity - 1 })}>−</button>
                    <input type="number" className="form-control text-center" min="1" max={i.stock} aria-label={`${i.name} 數量`} value={i.quantity}
                      onChange={(e) => dispatch({ type: 'setQty', productId: i.productId, quantity: Number(e.target.value) || 1 })} />
                    <button type="button" className="btn btn-outline-secondary" aria-label={`增加 ${i.name}`} onClick={() => dispatch({ type: 'setQty', productId: i.productId, quantity: i.quantity + 1 })}>+</button>
                  </div>
                  <span className="fw-bold text-end" style={{ width: 96 }}>{formatPrice(i.price * i.quantity)}</span>
                  <button className="btn btn-link btn-sm text-secondary" onClick={() => dispatch({ type: 'remove', productId: i.productId })}>移除</button>
                </li>
              );
            })}
          </ul>
        </div>
        <aside className="col-lg-4">
          <div className="card summary">
            <div className="card-body">
              <h2 className="h5">訂單摘要</h2>
              <p className="d-flex justify-content-between align-items-baseline my-3">合計 <strong className="fs-3" data-testid="cart-total">{formatPrice(total)}</strong></p>
              <button className="btn btn-accent w-100 py-2" disabled={busy} onClick={checkout}>{busy ? '送出中…' : user ? '結帳' : '登入後結帳'}</button>
              <p className="small text-secondary mt-3 mb-0">結帳時會檢查庫存，任何一項不足，整筆訂單都不會成立。</p>
            </div>
          </div>
        </aside>
      </div>
    </section>
  );
}
