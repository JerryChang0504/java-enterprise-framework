import { useState } from 'react'

/** 表單初始值。 */
const EMPTY = { name: '', description: '', price: '', quantity: '0' }

/**
 * 新增商品表單。送出成功後清空欄位並通知父層重新載入。
 *
 * @param {{onCreate: (product: object) => Promise<void>}} props onCreate 由父層提供，負責呼叫 API
 * @returns {JSX.Element} 表單
 */
export default function ProductForm({ onCreate }) {
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')

  /**
   * 更新單一欄位。
   *
   * @param {string} key 欄位名稱
   * @returns {(e: Event) => void} change 事件處理函式
   */
  const change = (key) => (e) => setForm({ ...form, [key]: e.target.value })

  /**
   * 送出表單。
   *
   * @param {Event} e submit 事件
   */
  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await onCreate({
        name: form.name,
        description: form.description,
        price: Number(form.price),
        quantity: Number(form.quantity),
      })
      setForm(EMPTY)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <form className="form" onSubmit={submit}>
      <h2>新增商品</h2>
      <input placeholder="名稱" value={form.name} onChange={change('name')} />
      <input placeholder="說明" value={form.description} onChange={change('description')} />
      <input placeholder="價格" type="number" step="0.01" value={form.price} onChange={change('price')} />
      <input placeholder="庫存" type="number" value={form.quantity} onChange={change('quantity')} />
      <button type="submit">新增</button>
      {error && <p className="error">{error}</p>}
    </form>
  )
}
