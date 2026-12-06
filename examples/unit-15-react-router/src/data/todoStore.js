// 這個單元還沒教 Context（下一堂課才會教），
// 所以先用 localStorage 當作「跨頁面共用資料」的簡化方案：
// 清單頁、詳細頁各自讀寫同一份存在瀏覽器裡的資料。
const STORAGE_KEY = 'unit15_todos';

const seedTodos = [
  { id: 1, text: '學習 React Router 基本設定', completed: true, note: '安裝 react-router-dom，設定第一個路由。' },
  { id: 2, text: '練習動態路由參數', completed: false, note: '用 useParams() 依 id 顯示單筆待辦的詳細內容。' },
  { id: 3, text: '實作簡易路由保護', completed: false, note: '未登入時導回 /login，登入後才能看清單與詳細頁。' },
];

export function loadTodos() {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    saveTodos(seedTodos);
    return seedTodos;
  }
  try {
    return JSON.parse(raw);
  } catch {
    saveTodos(seedTodos);
    return seedTodos;
  }
}

export function saveTodos(todos) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(todos));
}
