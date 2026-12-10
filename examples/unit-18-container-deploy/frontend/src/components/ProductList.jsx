/**
 * 商品列表元件（純顯示，資料由父層傳入）。
 *
 * @param {{items: Array<{id:number,name:string,description:string,price:number,quantity:number}>}} props 商品清單
 * @returns {JSX.Element} 商品卡片清單；沒有資料時顯示提示文字
 */
export default function ProductList({ items }) {
  if (items.length === 0) {
    return <p className="empty">沒有符合條件的商品</p>
  }
  return (
    <ul className="grid">
      {items.map((p) => (
        <li key={p.id} className="card">
          <h3>{p.name}</h3>
          <p className="desc">{p.description}</p>
          <p className="price">NT$ {Number(p.price).toLocaleString()}</p>
          <p className={p.quantity > 0 ? 'stock' : 'stock out'}>
            {p.quantity > 0 ? `庫存 ${p.quantity}` : '無庫存'}
          </p>
        </li>
      ))}
    </ul>
  )
}
