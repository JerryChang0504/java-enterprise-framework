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
      <div className="hero rounded-4 border bg-white p-4 p-md-5 row align-items-center g-4 mx-0">
        <div className="col-md-7">
          <h1 className="display-5 fw-bold mb-3">今天想喝哪一杯？</h1>
          <p className="text-secondary mb-4">咖啡豆、濾杯、保溫杯與生活小物。下單當下就扣庫存，訂單隨時查得到。</p>
          <form className="input-group" style={{ maxWidth: 460 }} onSubmit={search}>
            <input className="form-control" aria-label="搜尋商品" placeholder="搜尋商品名稱" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
            <button className="btn btn-primary" type="submit">搜尋</button>
          </form>
        </div>
        <div className="col-md-5 hero-art d-none d-md-block" aria-hidden="true">
          <span className="tile t1">☕</span>
          <span className="tile t2">🫖</span>
          <span className="tile t3">👜</span>
        </div>
      </div>

      <ul className="perks list-unstyled row g-3 mt-1 mb-0">
        <li className="col-md-4"><div className="perk"><strong>滿千免運</strong><span>全台宅配 2~3 天到貨</span></div></li>
        <li className="col-md-4"><div className="perk"><strong>7 天鑑賞期</strong><span>未拆封可直接退貨</span></div></li>
        <li className="col-md-4"><div className="perk"><strong>即時庫存</strong><span>售完會直接標示</span></div></li>
      </ul>

      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-5 mb-3">
        <h2 className="h4 mb-0">所有商品</h2>
        <div className="chips d-flex flex-wrap gap-2" role="group" aria-label="快速分類">
          {[['全部', ''], ['咖啡', '咖啡'], ['濾杯', '濾'], ['杯瓶', '杯'], ['袋包', '包']].map(([label, word]) => (
            <button key={label} type="button" className={query === word ? 'btn btn-sm rounded-pill btn-primary' : 'btn btn-sm rounded-pill btn-outline-secondary'} onClick={() => pick(word)}>{label}</button>
          ))}
        </div>
      </div>
      {loading && <p className="text-secondary">載入中…</p>}
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {data && data.content.length === 0 && <p className="text-secondary">沒有符合的商品，換個關鍵字試試</p>}
      {data && (
        <>
          <div className="row row-cols-1 row-cols-sm-2 row-cols-lg-4 g-4">
            {data.content.map((p) => <div className="col" key={p.id}><ProductCard product={p} /></div>)}
          </div>
          <div className="pager d-flex justify-content-center align-items-center gap-3 mt-4 text-secondary">
            <button className="btn btn-outline-primary btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>上一頁</button>
            <span>第 {page + 1} / {data.totalPages} 頁</span>
            <button className="btn btn-outline-primary btn-sm" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>下一頁</button>
          </div>
        </>
      )}
    </section>
  );
}
