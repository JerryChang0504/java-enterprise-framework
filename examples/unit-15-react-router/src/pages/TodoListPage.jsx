import { useState } from 'react';
import { Link } from 'react-router-dom';
import { loadTodos, saveTodos } from '../data/todoStore.js';

/**
 * 待辦清單頁面元件（路由 "/"）。
 * 從 localStorage 載入待辦事項，顯示清單並可切換完成狀態；
 * 每一筆都有連到 /todos/:id 的動態路由連結，可查看詳細內容。
 * @returns {JSX.Element} 待辦事項清單頁面
 */
function TodoListPage() {
  /** todos 是目前顯示中的待辦事項陣列，初始值來自 localStorage。 */
  const [todos, setTodos] = useState(() => loadTodos());

  /**
   * 切換指定待辦事項的完成狀態，並同步寫回 localStorage。
   * @param {number} id - 要切換的待辦事項 id
   * @returns {void}
   */
  function toggleTodo(id) {
    const updated = todos.map((todo) =>
      todo.id === id ? { ...todo, completed: !todo.completed } : todo
    );
    setTodos(updated);
    saveTodos(updated);
  }

  return (
    <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>待辦清單</h1>
      <ul style={{ listStyle: 'none', padding: 0 }}>
        {todos.map((todo) => (
          <li
            key={todo.id}
            style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', padding: '0.4rem 0' }}
          >
            <input
              type="checkbox"
              checked={todo.completed}
              onChange={() => toggleTodo(todo.id)}
            />
            <span style={{ flex: 1, textDecoration: todo.completed ? 'line-through' : 'none' }}>
              {todo.text}
            </span>
            {/* 動態路由：/todos/:id，點進去看這一筆的詳細內容 */}
            <Link to={`/todos/${todo.id}`}>查看詳細</Link>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default TodoListPage;
