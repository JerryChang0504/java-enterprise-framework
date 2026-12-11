/** 關鍵字 → 圖示對照（商品沒有圖片欄位時，用圖示當示意圖）。 */
const ICONS = [['咖啡', '☕'], ['濾', '🫖'], ['杯', '🥤'], ['包', '👜'], ['筆記', '📓']];

/** 一組低飽和的底色（紙袋、陶土、鼠尾草、霧藍…），依商品 id 循環使用。 */
const TONES = ['#e9dcc3', '#cfdccb', '#d6dde8', '#ecd2c4', '#dcd3e6', '#e6e0b8'];

/**
 * 依商品算出示意圖的圖示與背景色（純展示用，可替換成真正的商品圖片）。
 * @param {{id:number,name:string}} product 商品
 * @returns {{icon:string,background:string}} 圖示與 CSS background
 */
export function productVisual(product) {
  const icon = (ICONS.find(([k]) => product.name.includes(k)) || [null, '🛍️'])[1];
  return { icon, background: TONES[product.id % TONES.length] };
}
