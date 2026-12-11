import { createContext, useContext, useMemo, useReducer } from 'react';

const CartContext = createContext(null);

/**
 * 購物車 reducer（純函式，方便單元測試）。
 * @param {Array} items 目前品項 [{productId,name,price,stock,quantity}]
 * @param {{type:string}} action add | setQty | remove | clear
 * @returns {Array} 新的品項陣列
 */
export function cartReducer(items, action) {
  switch (action.type) {
    case 'add': {
      const { product } = action;
      const found = items.find((i) => i.productId === product.id);
      if (found) {
        return items.map((i) =>
          i.productId === product.id ? { ...i, quantity: Math.min(i.quantity + 1, i.stock) } : i
        );
      }
      return [...items, { productId: product.id, name: product.name, price: product.price, stock: product.quantity, quantity: 1 }];
    }
    case 'setQty':
      return items.map((i) =>
        i.productId === action.productId ? { ...i, quantity: Math.max(1, Math.min(action.quantity, i.stock)) } : i
      );
    case 'remove':
      return items.filter((i) => i.productId !== action.productId);
    case 'clear':
      return [];
    default:
      return items;
  }
}

/**
 * 計算購物車總件數與總金額。
 * @param {Array} items 購物車品項
 * @returns {{count:number,total:number}} 件數與金額
 */
export function summarize(items) {
  return {
    count: items.reduce((s, i) => s + i.quantity, 0),
    total: items.reduce((s, i) => s + i.price * i.quantity, 0),
  };
}

/**
 * 購物車 Provider（F4：前端 Context 管理）。
 * @param {{children: React.ReactNode}} props 子元件
 * @returns {JSX.Element} Provider
 */
export function CartProvider({ children }) {
  const [items, dispatch] = useReducer(cartReducer, []);
  const value = useMemo(() => ({ items, dispatch, ...summarize(items) }), [items]);
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

/**
 * 取得購物車的 Hook。
 * @returns {{items:Array,count:number,total:number,dispatch:Function}} 購物車狀態
 */
export function useCart() {
  return useContext(CartContext);
}
