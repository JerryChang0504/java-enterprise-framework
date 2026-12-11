import { useLocation } from 'react-router-dom';
import { shopApi } from '../api/shopApi.js';
import { useAsync } from '../components/useAsync.js';
import { formatPrice } from '../utils/jwt.js';

/**
 * /orders 我的訂單（F6）：列出自己的訂單與明細；結帳成功導向時顯示成功提示。
 * @returns {JSX.Element} 訂單頁
 */
export default function OrdersPage() {
  const { state } = useLocation();
  const { data, loading, error } = useAsync(shopApi.listOrders);
  return (
    <section>
      <h1>我的訂單</h1>
      {state?.justOrdered && <p className="alert ok" role="status">下單成功！</p>}
      {loading && <p className="muted">載入中…</p>}
      {error && <p className="alert error" role="alert">{error}</p>}
      {data && data.length === 0 && <p className="muted">還沒有訂單。</p>}
      {data && data.map((o) => (
        <article className="card order" key={o.id}>
          <header>
            <strong>訂單 #{o.id}</strong>
            <span className="tag">{o.status}</span>
            <span className="muted">{new Date(o.createdAt).toLocaleString()}</span>
          </header>
          <ul>{o.items.map((l) => <li key={l.productId}>{l.productName} × {l.quantity}（{formatPrice(l.unitPrice)}）</li>)}</ul>
          <p className="total">合計 <strong>{formatPrice(o.totalAmount)}</strong></p>
        </article>
      ))}
    </section>
  );
}
