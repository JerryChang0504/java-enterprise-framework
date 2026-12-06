import { useState } from 'react';
import TodoItem from './components/TodoItem.jsx';

/** 用來產生待辦事項唯一 id 的流水號計數器（模組層級變數，重新整理頁面會重置）。 */
let nextId = 1;

/**
 * 根元件：Todo List 範例。
 * 示範 useState 管理陣列狀態、受控表單輸入，以及新增／切換完成／刪除三種事件處理。
 * @returns {JSX.Element} 包含輸入表單與待辦清單的畫面
 */
function App() {
  /**
   * todos 是這個應用程式最核心的 State：一個待辦事項物件陣列。
   * 每個待辦事項物件的形狀為 {id: number, text: string, completed: boolean}。
   */
  const [todos, setTodos] = useState([
    { id: nextId++, text: '學習 useState', completed: true },
    { id: nextId++, text: '學習受控表單', completed: false },
  ]);
  /** text 是受控輸入框目前的值。 */
  const [text, setText] = useState('');

  /**
   * 處理新增待辦事項的表單送出事件。
   * @param {React.FormEvent<HTMLFormElement>} e - 表單送出事件
   * @returns {void}
   */
  function handleAdd(e) {
    e.preventDefault(); // 表單送出預設會整頁重新整理，這裡要阻止
    const trimmed = text.trim();
    if (!trimmed) return;
    // 絕對不要直接 todos.push(...)，必須建立新的陣列，React 才會偵測到變化
    setTodos([...todos, { id: nextId++, text: trimmed, completed: false }]);
    setText('');
  }

  /**
   * 切換指定待辦事項的完成狀態。
   * @param {number} id - 要切換的待辦事項 id
   * @returns {void}
   */
  function handleToggle(id) {
    setTodos(
      todos.map((todo) =>
        todo.id === id ? { ...todo, completed: !todo.completed } : todo
      )
    );
  }

  /**
   * 刪除指定的待辦事項。
   * @param {number} id - 要刪除的待辦事項 id
   * @returns {void}
   */
  function handleDelete(id) {
    setTodos(todos.filter((todo) => todo.id !== id));
  }

  return (
    <div style={{ maxWidth: 480, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>Todo List</h1>

      {/* 受控表單：input 的 value 來自 State，onChange 把輸入同步回 State */}
      <form onSubmit={handleAdd} style={{ display: 'flex', gap: '0.5rem' }}>
        <input
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder="輸入待辦事項..."
          style={{ flex: 1 }}
        />
        <button type="submit">新增</button>
      </form>

      <ul style={{ listStyle: 'none', padding: 0, marginTop: '1rem' }}>
        {/* 列表渲染：key 用資料的 id，不要用陣列 index */}
        {todos.map((todo) => (
          <TodoItem
            key={todo.id}
            todo={todo}
            onToggle={handleToggle}
            onDelete={handleDelete}
          />
        ))}
      </ul>

      {todos.length === 0 && <p style={{ color: '#b2bec3' }}>目前沒有待辦事項。</p>}
    </div>
  );
}

export default App;
