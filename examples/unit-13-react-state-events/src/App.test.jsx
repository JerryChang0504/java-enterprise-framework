// 元件測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from './App.jsx';

/**
 * 在輸入框輸入文字並按下「新增」。
 *
 * @param {string} text 要輸入的待辦事項文字
 */
function addTodo(text) {
  fireEvent.change(screen.getByPlaceholderText('輸入待辦事項...'), { target: { value: text } });
  fireEvent.click(screen.getByRole('button', { name: '新增' }));
}

describe('Todo List（State 與事件處理）', () => {
  it('一開始有兩筆預設待辦事項', () => {
    render(<App />);
    expect(screen.getAllByRole('listitem')).toHaveLength(2);
  });

  it('新增待辦事項：出現在清單，輸入框被清空', () => {
    render(<App />);
    addTodo('寫測試');

    expect(screen.getByText('寫測試')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('輸入待辦事項...')).toHaveValue('');
  });

  it('只輸入空白時不會新增（邊界情況）', () => {
    render(<App />);
    addTodo('   ');
    expect(screen.getAllByRole('listitem')).toHaveLength(2);
  });

  it('勾選後該項目變成已完成（有刪除線）', () => {
    render(<App />);
    const checkbox = screen.getAllByRole('checkbox')[1]; // 第二筆預設為未完成
    expect(checkbox).not.toBeChecked();

    fireEvent.click(checkbox);

    expect(checkbox).toBeChecked();
    expect(screen.getByText('學習受控表單')).toHaveStyle('text-decoration: line-through');
  });

  it('刪除全部項目後顯示「目前沒有待辦事項」', () => {
    render(<App />);
    screen.getAllByRole('button', { name: '刪除' }).forEach((b) => fireEvent.click(b));
    expect(screen.getByText('目前沒有待辦事項。')).toBeInTheDocument();
  });
});
