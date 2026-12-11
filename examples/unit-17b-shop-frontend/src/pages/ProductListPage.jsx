import { useCallback, useState } from 'react';
import ProductCard from '../components/ProductCard.jsx';
import { useAsync } from '../components/useAsync.js';
import { shopApi } from '../api/shopApi.js';

/**
 * 首頁 /：商品列表（F2）。關鍵字搜尋 + 分頁，只顯示上架商品。
 * @returns {JSX.Element} 列表頁
 */
export default function ProductListPage() {
  const [keyword, setKeyword] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const load = useCallback(() => shopApi.listProducts({ keyword: query, page, size: 6 }), [query, page]);
  const { data, loading, error } = useAsync(load);

  /**
   * 送出搜尋：套用關鍵字並回到第一頁。
   * @param {Event} e 表單事件
   */
  const search = (e) => { e.preventDefault(); setPage(0); setQuery(keyword.trim()); };

  return (
    <section>
      <div className="hero">
        <p className="eyebrow">NEW SEASON</p>
        <h1>好物精選，<br />日常更有質感</h1>
        <p>咖啡、器具與生活小物，下單即扣庫存、訂單即時查詢。</p>
        <form className="search" onSubmit={search}>
          <input aria-label="搜尋商品" placeholder="搜尋商品名稱…" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
          <button className="btn" type="submit">搜尋</button>
        </form>
      </div>
      <h2 className="section-title">所有商品</h2>
      {loading && <p className="muted">載入中…</p>}
      {error && <p className="alert error" role="alert">{error}</p>}
      {data && data.content.length === 0 && <p className="muted">沒有符合的商品</p>}
      {data && (
        <>
          <div className="grid">{data.content.map((p) => <ProductCard key={p.id} product={p} />)}</div>
          <div className="pager">
            <button className="btn ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>上一頁</button>
            <span>第 {page + 1} / {data.totalPages} 頁</span>
            <button className="btn ghost" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>下一頁</button>
          </div>
        </>
      )}
    </section>
  );
}
