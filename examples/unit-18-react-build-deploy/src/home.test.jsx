// 頁面與元件測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
import { render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import StatusBanner from './components/StatusBanner.jsx';
import HomePage from './pages/HomePage.jsx';
import { memberApi } from './services/apiClient.js';

vi.mock('./services/apiClient.js', () => ({
  memberApi: { list: vi.fn() },
}));

beforeEach(() => {
  vi.clearAllMocks();
});

describe('StatusBanner', () => {
  it('loading 時顯示「載入中」', () => {
    render(<StatusBanner loading error={null} />);
    expect(screen.getByText('載入中...')).toBeInTheDocument();
  });

  it('有 error 時顯示錯誤訊息', () => {
    render(<StatusBanner loading={false} error={new Error('連線逾時')} />);
    expect(screen.getByText(/呼叫後端失敗：連線逾時/)).toBeInTheDocument();
  });

  it('沒有 loading 也沒有 error 時什麼都不顯示', () => {
    const { container } = render(<StatusBanner loading={false} error={null} />);
    expect(container).toBeEmptyDOMElement();
  });
});

describe('HomePage', () => {
  it('成功載入後列出會員', async () => {
    memberApi.list.mockResolvedValue([{ id: 1, name: '王小明', email: 'wang@example.com' }]);
    render(<HomePage />);

    expect(await screen.findByText(/王小明/)).toBeInTheDocument();
  });

  it('API 失敗時顯示錯誤，不顯示會員清單', async () => {
    memberApi.list.mockRejectedValue(new Error('Network Error'));
    render(<HomePage />);

    expect(await screen.findByText(/呼叫後端失敗：Network Error/)).toBeInTheDocument();
    expect(screen.queryByRole('list')).not.toBeInTheDocument();
  });
});
