import { useCallback, useEffect, useState } from 'react'
import { createProduct, fetchProducts } from './api.js'
import ProductForm from './components/ProductForm.jsx'
import ProductList from './components/ProductList.jsx'

/**
 * 應用程式根元件：搜尋列 + 商品列表 + 新增表單。
 *
 * @returns {JSX.Element} 整個畫面
 */
export default function App() {
  const [keyword, setKeyword] = useState('')
  const [items, setItems] = useState([])
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  /** 依目前關鍵字向後端載入商品。 */
  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const data = await fetchProducts(keyword)
      setItems(data.items)
      setTotal(data.totalElements)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }, [keyword])

  useEffect(() => {
    load()
  }, [load])

  /**
   * 新增商品後重新載入列表。
   *
   * @param {object} product 要新增的商品
   */
  const handleCreate = async (product) => {
    await createProduct(product)
    await load()
  }

  return (
    <main className="container">
      <h1>🛒 迷你商品目錄</h1>
      <p className="sub">前端（nginx）→ 後端（Spring Boot）→ 資料庫（MySQL），三個容器一起跑</p>

      <input
        className="search"
        placeholder="搜尋商品名稱…"
        value={keyword}
        onChange={(e) => setKeyword(e.target.value)}
      />

      {error && <p className="error">載入失敗：{error}</p>}
      {loading ? <p>載入中…</p> : <p className="count">共 {total} 件上架商品</p>}
      {!loading && !error && <ProductList items={items} />}

      <ProductForm onCreate={handleCreate} />
    </main>
  )
}
