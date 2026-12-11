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
      <h1 className="h3 fw-bold mb-3">我的訂單</h1>
      {state?.justOrdered && <div className="alert alert-success" role="status">下單成功！</div>}
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && data.length === 0 && <p className="text-secondary">還沒有訂單。</p>}
      {data && data.map((o) => (
        <article className="card order mb-3" key={o.id}><div className="card-body">
          <header className="d-flex flex-wrap align-items-center gap-3">
            <strong>訂單 #{o.id}</strong>
            <span className="badge text-bg-secondary">{o.status}</span>
            <span className="text-secondary small">{new Date(o.createdAt).toLocaleString()}</span>
          </header>
          <ul className="text-secondary mt-2">{o.items.map((l) => <li key={l.productId}>{l.productName} × {l.quantity}（{formatPrice(l.unitPrice)}）</li>)}</ul>
          <p className="text-end mb-0">合計 <strong className="fs-5">{formatPrice(o.totalAmount)}</strong></p>
        </div></article>
      ))}
    </section>
  );
}
