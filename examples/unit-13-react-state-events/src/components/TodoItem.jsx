// 單筆待辦事項：完成與否用 completed 控制樣式（刪除線），
// onToggle / onDelete 是父層傳下來的回呼函式——
// 子元件自己不持有 todos 這個 State，只負責「通知父層發生了什麼事」。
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
