/** 關鍵字 → 圖示對照（商品沒有圖片欄位時，用圖示當示意圖）。 */
const ICONS = [['咖啡', '☕'], ['濾', '🫖'], ['杯', '🥤'], ['包', '👜'], ['筆記', '📓']];

/** 一組柔和的漸層底色，依商品 id 循環使用。 */
const TONES = [
  ['#fde68a', '#fbbf24'], ['#bfdbfe', '#60a5fa'], ['#bbf7d0', '#4ade80'],
  ['#fecdd3', '#fb7185'], ['#ddd6fe', '#a78bfa'], ['#fed7aa', '#fb923c'],
];

/**
 * 依商品算出示意圖的圖示與背景漸層（純展示用，可替換成真正的商品圖片）。
 * @param {{id:number,name:string}} product 商品
 * @returns {{icon:string,background:string}} 圖示與 CSS background
 */
export function productVisual(product) {
  const icon = (ICONS.find(([k]) => product.name.includes(k)) || [null, '🛍️'])[1];
  const [a, b] = TONES[product.id % TONES.length];
  return { icon, background: `linear-gradient(135deg, ${a}, ${b})` };
}
