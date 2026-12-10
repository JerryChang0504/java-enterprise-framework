import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import ProductList from './ProductList.jsx'

/** ProductList 元件測試（Vitest + React Testing Library）。 */
describe('ProductList', () => {
  it('沒有資料時顯示提示文字', () => {
    render(<ProductList items={[]} />)
    expect(screen.getByText('沒有符合條件的商品')).toBeInTheDocument()
  })

  it('顯示商品名稱、千分位價格與庫存', () => {
    render(
      <ProductList
        items={[{ id: 1, name: '27 吋螢幕', description: 'IPS', price: 6990, quantity: 12 }]}
      />,
    )
    expect(screen.getByText('27 吋螢幕')).toBeInTheDocument()
    expect(screen.getByText('NT$ 6,990')).toBeInTheDocument()
    expect(screen.getByText('庫存 12')).toBeInTheDocument()
  })

  it('庫存為 0 時顯示「無庫存」（邊界情況）', () => {
    render(<ProductList items={[{ id: 2, name: 'X', description: '', price: 1, quantity: 0 }]} />)
    expect(screen.getByText('無庫存')).toBeInTheDocument()
  })
})
