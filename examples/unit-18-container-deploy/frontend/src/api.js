/**
 * 後端 API 呼叫。
 * 一律使用相對路徑 /api/...：
 *  - 開發時由 Vite proxy 轉送到 localhost:8080
 *  - 容器中由 nginx 轉送到 backend 服務
 * 所以前端程式碼不需要知道後端在哪裡，也不用處理 CORS。
 */

/**
 * 處理回應：失敗時把後端的 { code, message } 轉成 Error。
 *
 * @param {Response} res fetch 回應
 * @returns {Promise<any>} 解析後的 JSON
 */
async function handle(res) {
  if (!res.ok) {
    let message = `請求失敗（${res.status}）`
    try {
      const body = await res.json()
      if (body.message) message = body.message
    } catch {
      /* 非 JSON 回應，沿用預設訊息 */
    }
    throw new Error(message)
  }
  return res.json()
}

/**
 * 查詢上架商品。
 *
 * @param {string} keyword 名稱關鍵字
 * @returns {Promise<{items: Array, totalElements: number}>} 分頁結果
 */
export function fetchProducts(keyword = '') {
  const params = new URLSearchParams({ keyword, page: '0', size: '50' })
  return fetch(`/api/products?${params}`).then(handle)
}

/**
 * 新增商品。
 *
 * @param {{name: string, description: string, price: number, quantity: number}} product 商品資料
 * @returns {Promise<object>} 新增後的商品
 */
export function createProduct(product) {
  return fetch('/api/products', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(product),
  }).then(handle)
}
