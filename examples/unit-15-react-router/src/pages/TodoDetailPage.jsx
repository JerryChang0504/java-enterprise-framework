import { Link, useParams } from 'react-router-dom';
import { loadTodos } from '../data/todoStore.js';

/**
 * 待辦事項詳細頁面元件（路由 "/todos/:id"）。
 * 依網址上的動態參數 id 找出對應的待辦事項並顯示詳細內容；找不到時顯示提示訊息。
 * @returns {JSX.Element} 單筆待辦事項的詳細內容，或「找不到」提示
 */
function TodoDetailPage() {
  // 路由設定的 :id 動態區段，用 useParams() 取得字串形式的值
  const { id } = useParams();
  const todos = loadTodos();
  const todo = todos.find((t) => String(t.id) === id);

  if (!todo) {
    return (
      <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
        <p>找不到這筆待辦事項（id = {id}）。</p>
        <Link to="/">回清單</Link>
      </div>
    );
  }

  return (
    <div style={{ maxWidth: 560, margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>{todo.text}</h1>
      <p>狀態：{todo.completed ? '已完成' : '進行中'}</p>
      <p>{todo.note}</p>
      <Link to="/">回清單</Link>
    </div>
  );
}

export default TodoDetailPage;
