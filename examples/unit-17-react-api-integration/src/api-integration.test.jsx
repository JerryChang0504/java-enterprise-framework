// 串接 API 的前端測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
// 重點：不真的連後端，而是把 services/apiClient.js 換成假的（mock），測試前端「收到各種回應時的反應」。
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App.jsx';
import MemberForm from './components/MemberForm.jsx';
import MemberList from './components/MemberList.jsx';
import { memberApi } from './services/apiClient.js';

vi.mock('./services/apiClient.js', () => ({
  memberApi: { list: vi.fn(), create: vi.fn(), remove: vi.fn() },
}));

beforeEach(() => {
  vi.clearAllMocks();
});

describe('MemberList', () => {
  it('沒有資料時顯示提示文字', () => {
    render(<MemberList members={[]} onDelete={() => {}} />);
    expect(screen.getByText('目前沒有會員資料。')).toBeInTheDocument();
  });

  it('按刪除會用該會員的 id 呼叫 onDelete', () => {
    const onDelete = vi.fn();
    render(<MemberList members={[{ id: 7, name: '王小明', email: 'w@e.com' }]} onDelete={onDelete} />);

    fireEvent.click(screen.getByRole('button', { name: '刪除' }));

    expect(onDelete).toHaveBeenCalledWith(7);
  });
});

describe('MemberForm', () => {
  it('送出時把姓名與 Email 去掉前後空白後交給 onCreate', async () => {
    const onCreate = vi.fn().mockResolvedValue();
    render(<MemberForm onCreate={onCreate} />);

    fireEvent.change(screen.getByPlaceholderText('姓名'), { target: { value: ' 王小明 ' } });
    fireEvent.change(screen.getByPlaceholderText('Email'), { target: { value: ' w@e.com ' } });
    fireEvent.click(screen.getByRole('button', { name: '新增會員' }));

    await waitFor(() => expect(onCreate).toHaveBeenCalledWith('王小明', 'w@e.com'));
  });

  it('後端回傳錯誤時顯示後端的錯誤訊息', async () => {
    const onCreate = vi.fn().mockRejectedValue({ response: { data: { message: 'email 格式不正確' } } });
    render(<MemberForm onCreate={onCreate} />);

    fireEvent.change(screen.getByPlaceholderText('姓名'), { target: { value: 'a' } });
    fireEvent.change(screen.getByPlaceholderText('Email'), { target: { value: 'b@c.d' } });
    fireEvent.click(screen.getByRole('button', { name: '新增會員' }));

    expect(await screen.findByText('email 格式不正確')).toBeInTheDocument();
  });

  it('欄位空白時不會呼叫 onCreate（邊界情況）', () => {
    const onCreate = vi.fn();
    render(<MemberForm onCreate={onCreate} />);
    fireEvent.click(screen.getByRole('button', { name: '新增會員' }));
    expect(onCreate).not.toHaveBeenCalled();
  });
});

describe('App（useMembers + API）', () => {
  it('載入成功後顯示後端回傳的會員', async () => {
    memberApi.list.mockResolvedValue([{ id: 1, name: '陳小華', email: 'chen@e.com' }]);
    render(<App />);

    expect(await screen.findByText(/陳小華/)).toBeInTheDocument();
  });

  it('後端連不上時顯示錯誤訊息', async () => {
    memberApi.list.mockRejectedValue(new Error('Network Error'));
    render(<App />);

    expect(await screen.findByText(/呼叫後端失敗：Network Error/)).toBeInTheDocument();
  });

  it('新增成功後會重新查詢列表', async () => {
    memberApi.list.mockResolvedValueOnce([]).mockResolvedValueOnce([{ id: 2, name: '新會員', email: 'n@e.com' }]);
    memberApi.create.mockResolvedValue({});
    render(<App />);
    await screen.findByText('目前沒有會員資料。');

    fireEvent.change(screen.getByPlaceholderText('姓名'), { target: { value: '新會員' } });
    fireEvent.change(screen.getByPlaceholderText('Email'), { target: { value: 'n@e.com' } });
    fireEvent.click(screen.getByRole('button', { name: '新增會員' }));

    expect(await screen.findByText(/新會員/)).toBeInTheDocument();
    expect(memberApi.list).toHaveBeenCalledTimes(2);
  });
});
