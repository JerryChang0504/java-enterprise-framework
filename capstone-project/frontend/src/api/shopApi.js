import { http } from './http.js';

/**
 * 對應期末專題規格 §4 的 10 支 API，每個方法回傳 response.data。
 */
export const shopApi = {
  /** 後端版本資訊 { version, commit, branch, buildTime }。 */
  version: () => http.get('/version').then((r) => r.data),
  /** 註冊。@param {{email:string,password:string,name:string}} body */
  register: (body) => http.post('/auth/register', body).then((r) => r.data),
  /** 登入，回傳 {token, expiresIn, user}。@param {{email:string,password:string}} body */
  login: (body) => http.post('/auth/login', body).then((r) => r.data),
  /** 全部分類（公開）。 */
  listCategories: () => http.get('/categories').then((r) => r.data),
  /** 申請重設密碼（教學版：後端把重設連結印在 log）。@param {string} email */
  forgotPassword: (email) => http.post('/auth/forgot-password', { email }).then((r) => r.data),
  /** 用重設連結裡的 token 設定新密碼。@param {string} token @param {string} password */
  resetPassword: (token, password) => http.post('/auth/reset-password', { token, password }).then((r) => r.data),
  /** 上架商品分頁搜尋。@param {{keyword?:string,category?:number,page?:number,size?:number}} params */
  listProducts: (params) => http.get('/products', { params }).then((r) => r.data),
  /** 商品詳情。@param {number|string} id */
  getProduct: (id) => http.get(`/products/${id}`).then((r) => r.data),
  /** 結帳建立訂單。@param {{items:{productId:number,quantity:number}[]}} body */
  createOrder: (body) => http.post('/orders', body).then((r) => r.data),
  /** 我的訂單。 */
  listOrders: () => http.get('/orders').then((r) => r.data),
  /** 訂單明細。@param {number|string} id */
  getOrder: (id) => http.get(`/orders/${id}`).then((r) => r.data),
  /** 後台：新增商品。@param {object} body */
  adminCreateProduct: (body) => http.post('/admin/products', body).then((r) => r.data),
  /** 後台：修改商品。@param {number} id @param {object} body */
  adminUpdateProduct: (id, body) => http.put(`/admin/products/${id}`, body).then((r) => r.data),
  /** 後台：上/下架。@param {number} id @param {boolean} online */
  adminSetOnline: (id, online) =>
    http.patch(`/admin/products/${id}/online`, { online }).then((r) => r.data),
  /** 後台：列出全部商品（含下架）。規格未列此支，真後端需另提供，見 README。 */
  adminListProducts: () => http.get('/admin/products').then((r) => r.data),
  /** 後台：新增分類。@param {{name:string}} body */
  adminCreateCategory: (body) => http.post('/admin/categories', body).then((r) => r.data),
  /** 後台：修改分類名稱。@param {number} id @param {{name:string}} body */
  adminUpdateCategory: (id, body) => http.put(`/admin/categories/${id}`, body).then((r) => r.data),
  /** 後台：刪除分類（商品不受影響，只是少了這個標籤）。@param {number} id */
  adminDeleteCategory: (id) => http.delete(`/admin/categories/${id}`).then((r) => r.data),
  /** 後台：全部會員的訂單（含下單會員）。規格未列此支，真後端需另提供，見 README。 */
  adminListOrders: () => http.get('/admin/orders').then((r) => r.data),
};
