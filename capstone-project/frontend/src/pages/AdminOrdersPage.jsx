import { shopApi } from '../api/shopApi.js';
import { useAsync } from '../components/useAsync.js';
import { formatPrice } from '../utils/jwt.js';

/**
 * /admin/orders 後台：全部訂單。上方統計訂單數與累計金額，下方列出每筆訂單與下單會員。
 * 路由由 RequireAuth admin 保護；後端 GET /api/admin/orders 仍會再驗證 ADMIN 角色。
 * @returns {JSX.Element} 後台訂單頁
 */
export default function AdminOrdersPage() {
  const { data, loading, error } = useAsync(shopApi.adminListOrders);
  const total = data ? data.reduce((sum, o) => sum + Number(o.totalAmount), 0) : 0;
  return (
    <section>
      <h1 className="h3 fw-bold mb-3">後台：全部訂單</h1>
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && (
        <>
          <p className="mb-3" data-testid="order-summary">
            共 <strong>{data.length}</strong> 筆訂單，累計金額 <strong>{formatPrice(total)}</strong>
          </p>
          {data.length === 0 && <p className="text-secondary">目前沒有任何訂單。</p>}
          {data.length > 0 && (
            <div className="table-responsive"><table className="table table-hover align-middle bg-white border">
              <thead><tr><th>訂單</th><th>會員</th><th>時間</th><th>品項</th><th>狀態</th><th className="text-end">金額</th></tr></thead>
              <tbody>
                {data.map((o) => (
                  <tr key={o.id}>
                    <td>#{o.id}</td>
                    <td>{o.userName}<div className="text-secondary small">{o.userEmail}</div></td>
                    <td className="text-nowrap small">{new Date(o.createdAt).toLocaleString()}</td>
                    <td className="small">{o.items.map((l) => `${l.productName} × ${l.quantity}`).join('、')}</td>
                    <td><span className="badge text-bg-secondary">{o.status}</span></td>
                    <td className="text-end">{formatPrice(o.totalAmount)}</td>
                  </tr>
                ))}
              </tbody>
            </table></div>
          )}
        </>
      )}
    </section>
  );
}
