/**
 * 解碼 JWT 的 payload（只用來「顯示/導覽」，不能當作安全判斷：真正的驗證在後端）。
 * @param {string} token JWT 字串（header.payload.signature）
 * @returns {object|null} payload 物件；格式不對時回傳 null
 */
export function decodeJwt(token) {
  try {
    const b64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(decodeURIComponent(escape(atob(b64))));
  } catch {
    return null;
  }
}

/**
 * 判斷 token 是否已過期。
 * @param {string} token JWT 字串
 * @returns {boolean} 無法解碼或 exp 已過就回傳 true
 */
export function isExpired(token) {
  const payload = decodeJwt(token);
  return !payload || !payload.exp || payload.exp * 1000 <= Date.now();
}

/**
 * 產生假的 JWT（只給 mockAdapter 與測試使用，簽章是假的）。
 * @param {object} payload 要放進 token 的欄位
 * @returns {string} 三段式字串
 */
export function makeFakeJwt(payload) {
  const enc = (o) => btoa(unescape(encodeURIComponent(JSON.stringify(o))));
  return `${enc({ alg: 'none' })}.${enc(payload)}.mock-signature`;
}

/**
 * 把金額格式化成「NT$ 1,234」。
 * @param {number} n 金額
 * @returns {string} 格式化後字串
 */
export function formatPrice(n) {
  return `NT$ ${Number(n).toLocaleString('en-US')}`;
}
