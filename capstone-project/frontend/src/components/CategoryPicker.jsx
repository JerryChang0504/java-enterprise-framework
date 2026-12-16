/**
 * 分類多選（核取方塊）：商品可以同時有多個標籤。
 * @param {{categories: {id:number,name:string}[], value: number[], onChange: (ids:number[]) => void, label?: string}} props
 *   categories 全部分類；value 已選的分類 id；onChange 選取變動時回傳新的 id 清單；label 群組的無障礙名稱
 * @returns {JSX.Element} 一排可勾選的標籤
 */
export default function CategoryPicker({ categories, value, onChange, label = '商品分類' }) {
  /**
   * 勾選或取消某個分類。
   * @param {number} id 分類 id
   */
  const toggle = (id) => onChange(value.includes(id) ? value.filter((x) => x !== id) : [...value, id]);
  if (!categories || categories.length === 0) {
    return <p className="text-secondary small mb-0">還沒有分類，請先到「分類」頁新增。</p>;
  }
  return (
    <div className="d-flex flex-wrap gap-3" role="group" aria-label={label}>
      {categories.map((c) => (
        <label key={c.id} className="form-check form-check-inline m-0">
          <input className="form-check-input" type="checkbox" checked={value.includes(c.id)} onChange={() => toggle(c.id)} />
          <span className="form-check-label ms-1">{c.name}</span>
        </label>
      ))}
    </div>
  );
}
