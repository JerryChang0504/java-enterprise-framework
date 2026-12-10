// 元件測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from './App.jsx';

describe('App（環境建置驗證畫面）', () => {
  it('顯示標題與成功啟動的提示文字', () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: /React 開發環境建置/ })).toBeInTheDocument();
    expect(screen.getByText(/Vite 開發伺服器已經成功啟動/)).toBeInTheDocument();
  });

  it('按鈕一開始顯示 0 次，每點一下加 1', () => {
    render(<App />);
    const button = screen.getByRole('button');
    expect(button).toHaveTextContent('你點擊了 0 次');

    fireEvent.click(button);
    fireEvent.click(button);

    expect(button).toHaveTextContent('你點擊了 2 次');
  });
});
