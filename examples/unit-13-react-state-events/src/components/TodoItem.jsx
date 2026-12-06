/**
 * 單筆待辦事項元件。
 * 完成與否用 completed 控制樣式（刪除線），onToggle／onDelete 是父層傳下來的
 * 回呼函式——子元件自己不持有 todos 這個 State，只負責「通知父層發生了什麼事」。
 * @param {Object} props
 * @param {{id: number, text: string, completed: boolean}} props.todo - 單筆待辦事項物件
 * @param {(id: number) => void} props.onToggle - 切換完成狀態的 callback
 * @param {(id: number) => void} props.onDelete - 刪除此項目的 callback
 * @returns {JSX.Element} 一個 <li>，包含核取方塊、文字與刪除按鈕
 */
function TodoItem({ todo, onToggle, onDelete }) {
  return (
    <li style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', padding: '0.25rem 0' }}>
      <input
        type="checkbox"
        checked={todo.completed}
        onChange={() => onToggle(todo.id)}
      />
      <span
        style={{
          flex: 1,
          textDecoration: todo.completed ? 'line-through' : 'none',
          color: todo.completed ? '#b2bec3' : '#2d3436',
        }}
      >
        {todo.text}
      </span>
      <button onClick={() => onDelete(todo.id)}>刪除</button>
    </li>
  );
}

export default TodoItem;
