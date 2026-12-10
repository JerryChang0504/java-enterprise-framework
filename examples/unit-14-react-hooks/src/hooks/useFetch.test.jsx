// Hook 與元件測試（Vitest + React Testing Library）：流程說明見 ../../TESTING.md
import { render, renderHook, screen, waitFor } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from '../App.jsx';
import { useFetch } from './useFetch.js';

/**
 * 把全域 fetch 換成假的，回傳指定的結果。
 *
 * @param {{ok?: boolean, status?: number, json?: any}} result 假回應內容
 */
function mockFetch({ ok = true, status = 200, json = [] } = {}) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok, status, json: () => Promise.resolve(json) }));
}

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('useFetch（自訂 Hook）', () => {
  it('一開始 loading 為 true，成功後取得 data', async () => {
    mockFetch({ json: [{ id: 1 }] });
    const { result } = renderHook(() => useFetch('/fake'));

    expect(result.current.loading).toBe(true);
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.data).toEqual([{ id: 1 }]);
    expect(result.current.error).toBeNull();
  });

  it('HTTP 回應不是 2xx 時，error 會有內容（邊界情況）', async () => {
    mockFetch({ ok: false, status: 500 });
    const { result } = renderHook(() => useFetch('/fake'));

    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.error.message).toContain('500');
  });

  it('網路失敗（fetch 拒絕）時，error 會有內容', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('網路不通')));
    const { result } = renderHook(() => useFetch('/fake'));

    await waitFor(() => expect(result.current.error).not.toBeNull());
    expect(result.current.error.message).toBe('網路不通');
  });
});

describe('App（使用 useFetch 顯示使用者清單）', () => {
  it('取得資料後顯示每位使用者', async () => {
    mockFetch({ json: [{ id: 1, name: '王小明', email: 'wang@example.com' }] });
    render(<App />);

    expect(screen.getByText('載入中...')).toBeInTheDocument();
    expect(await screen.findByText('王小明')).toBeInTheDocument();
  });

  it('失敗時顯示錯誤訊息', async () => {
    mockFetch({ ok: false, status: 404 });
    render(<App />);

    expect(await screen.findByText(/發生錯誤/)).toBeInTheDocument();
  });
});
