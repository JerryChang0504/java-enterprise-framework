import { describe, expect, it } from 'vitest';
import { cartReducer, summarize } from './context/CartContext.jsx';

const coffee = { id: 1, name: '咖啡豆', price: 480, quantity: 3 };

describe('cartReducer / summarize', () => {
  it('加入新商品，數量為 1', () => {
    const items = cartReducer([], { type: 'add', product: coffee });
    expect(items).toHaveLength(1);
    expect(items[0].quantity).toBe(1);
  });
  it('重複加入同商品只增加數量，且不超過庫存', () => {
    let items = [];
    for (let i = 0; i < 5; i++) items = cartReducer(items, { type: 'add', product: coffee });
    expect(items).toHaveLength(1);
    expect(items[0].quantity).toBe(3);
  });
  it('setQty 不會小於 1 或超過庫存', () => {
    const base = cartReducer([], { type: 'add', product: coffee });
    expect(cartReducer(base, { type: 'setQty', productId: 1, quantity: 0 })[0].quantity).toBe(1);
    expect(cartReducer(base, { type: 'setQty', productId: 1, quantity: 99 })[0].quantity).toBe(3);
  });
  it('remove 與 clear', () => {
    const base = cartReducer([], { type: 'add', product: coffee });
    expect(cartReducer(base, { type: 'remove', productId: 1 })).toEqual([]);
    expect(cartReducer(base, { type: 'clear' })).toEqual([]);
  });
  it('summarize 計算總件數與總金額', () => {
    const items = [
      { productId: 1, price: 480, quantity: 2 },
      { productId: 2, price: 100, quantity: 3 },
    ];
    expect(summarize(items)).toEqual({ count: 5, total: 1260 });
  });
});
