import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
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
  const { user } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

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
      <section className="empty">
        <h1>購物車</h1>
        <p className="muted">購物車是空的，先去挑一件喜歡的商品吧。</p>
        <Link to="/" className="btn">逛逛商品</Link>
      </section>
    );
  }
  return (
    <section>
      <h1>購物車</h1>
      {error && <p className="alert error" role="alert">{error}</p>}
      <div className="cart-layout">
        <ul className="cart-list">
          {items.map((i) => {
            const v = productVisual({ id: i.productId, name: i.name });
            return (
              <li key={i.productId} className="cart-row">
                <span className="cart-thumb" style={{ background: v.background }} aria-hidden="true">{v.icon}</span>
                <div className="cart-info">
                  <strong>{i.name}</strong>
                  <span className="muted">{formatPrice(i.price)}</span>
                </div>
                <div className="stepper">
                  <button type="button" aria-label={`減少 ${i.name}`} onClick={() => dispatch({ type: 'setQty', productId: i.productId, quantity: i.quantity - 1 })}>−</button>
                  <input type="number" min="1" max={i.stock} aria-label={`${i.name} 數量`} value={i.quantity}
                    onChange={(e) => dispatch({ type: 'setQty', productId: i.productId, quantity: Number(e.target.value) || 1 })} />
                  <button type="button" aria-label={`增加 ${i.name}`} onClick={() => dispatch({ type: 'setQty', productId: i.productId, quantity: i.quantity + 1 })}>+</button>
                </div>
                <span className="cart-sub">{formatPrice(i.price * i.quantity)}</span>
                <button className="link-btn" onClick={() => dispatch({ type: 'remove', productId: i.productId })}>移除</button>
              </li>
            );
          })}
        </ul>
        <aside className="summary">
          <h2>訂單摘要</h2>
          <p className="total">合計 <strong data-testid="cart-total">{formatPrice(total)}</strong></p>
          <button className="btn block" disabled={busy} onClick={checkout}>{busy ? '送出中…' : user ? '結帳' : '登入後結帳'}</button>
          <p className="hint">結帳時會檢查庫存，任何一項不足，整筆訂單都不會成立。</p>
        </aside>
      </div>
    </section>
  );
}
