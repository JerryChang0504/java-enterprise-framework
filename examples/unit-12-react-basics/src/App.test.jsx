// 元件測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
import { render, screen, within } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from './App.jsx';
import Footer from './components/Footer.jsx';
import ProfileCard from './components/ProfileCard.jsx';

describe('ProfileCard（props 傳遞與列表渲染）', () => {
  it('依 props 顯示姓名、職稱、簡介與每一項技能', () => {
    render(<ProfileCard name="測試者" title="工程師" bio="自我介紹" skills={['A', 'B', 'C']} />);

    expect(screen.getByRole('heading', { name: '測試者' })).toBeInTheDocument();
    expect(screen.getByText('工程師')).toBeInTheDocument();
    expect(screen.getByText('自我介紹')).toBeInTheDocument();
    expect(within(screen.getByRole('list')).getAllByRole('listitem')).toHaveLength(3);
  });

  it('技能陣列為空時不會出現任何列表項目（邊界情況）', () => {
    render(<ProfileCard name="n" title="t" bio="b" skills={[]} />);
    expect(screen.queryAllByRole('listitem')).toHaveLength(0);
  });
});

describe('Footer（children）', () => {
  it('顯示傳入的 children 內容', () => {
    render(<Footer>頁尾文字</Footer>);
    expect(screen.getByText('頁尾文字')).toBeInTheDocument();
  });
});

describe('App（元件組合）', () => {
  it('同時顯示 Header、ProfileCard 與 Footer', () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: '我的個人簡介' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: '王小明' })).toBeInTheDocument();
    expect(screen.getByText(/Unit 12 練習/)).toBeInTheDocument();
  });
});
