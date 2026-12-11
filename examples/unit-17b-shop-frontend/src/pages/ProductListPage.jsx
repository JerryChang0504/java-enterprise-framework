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
  /** 分類快選：沒有分類欄位，所以用「名稱關鍵字」模擬。 */
  const load = useCallback(() => shopApi.listProducts({ keyword: query, page, size: 6 }), [query, page]);
  const { data, loading, error } = useAsync(load);

  /**
   * 送出搜尋：套用關鍵字並回到第一頁。
   * @param {Event} e 表單事件
   */
  const search = (e) => { e.preventDefault(); setPage(0); setQuery(keyword.trim()); };

  /**
   * 點選分類快選：把關鍵字填入並立即搜尋（空字串代表全部）。
   * @param {string} word 關鍵字
   */
  const pick = (word) => { setKeyword(word); setPage(0); setQuery(word); };

  return (
    <section>
      <div className="hero">
        <div className="hero-copy">
          <h1>今天想喝哪一杯？</h1>
          <p>咖啡豆、濾杯、保溫杯與生活小物。下單當下就扣庫存，訂單隨時查得到。</p>
          <form className="search" onSubmit={search}>
            <input aria-label="搜尋商品" placeholder="搜尋商品名稱" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
            <button className="btn" type="submit">搜尋</button>
          </form>
        </div>
        <div className="hero-art" aria-hidden="true">
          <span className="tile t1">☕</span>
          <span className="tile t2">🫖</span>
          <span className="tile t3">👜</span>
        </div>
      </div>

      <ul className="perks">
        <li><strong>滿千免運</strong>全台宅配 2~3 天到貨</li>
        <li><strong>7 天鑑賞期</strong>未拆封可直接退貨</li>
        <li><strong>即時庫存</strong>售完會直接標示</li>
      </ul>

      <div className="section-head">
        <h2>所有商品</h2>
        <div className="chips" role="group" aria-label="快速分類">
          {[['全部', ''], ['咖啡', '咖啡'], ['濾杯', '濾'], ['杯瓶', '杯'], ['袋包', '包']].map(([label, word]) => (
            <button key={label} type="button" className={query === word ? 'chip on' : 'chip'} onClick={() => pick(word)}>{label}</button>
          ))}
        </div>
      </div>
      {loading && <p className="muted">載入中…</p>}
      {error && <p className="alert error" role="alert">{error}</p>}
      {data && data.content.length === 0 && <p className="muted">沒有符合的商品，換個關鍵字試試</p>}
      {data && (
        <>
          <div className="grid">{data.content.map((p) => <ProductCard key={p.id} product={p} />)}</div>
          <div className="pager">
            <button className="btn ghost small" disabled={page === 0} onClick={() => setPage(page - 1)}>上一頁</button>
            <span>第 {page + 1} / {data.totalPages} 頁</span>
            <button className="btn ghost small" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>下一頁</button>
          </div>
        </>
      )}
    </section>
  );
}
