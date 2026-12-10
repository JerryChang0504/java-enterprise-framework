// Context 測試（Vitest + React Testing Library）：流程說明見 ../TESTING.md
import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import App from './App.jsx';
import { useAuth } from './context/AuthContext.jsx';
import { useTheme } from './context/ThemeContext.jsx';

/** 在 Provider 外使用的測試元件：用來驗證「忘記包 Provider 時會報錯」。 */
function OutsideAuth() {
  useAuth();
  return null;
}

/** 在 Provider 外使用的測試元件。 */
function OutsideTheme() {
  useTheme();
  return null;
}

describe('ThemeContext', () => {
  it('點按鈕可以在淺色與深色之間切換', () => {
    render(<App />);
    const toggle = screen.getByRole('button', { name: /切換成 深色 主題/ });

    fireEvent.click(toggle);

    expect(screen.getByRole('button', { name: /切換成 淺色 主題/ })).toBeInTheDocument();
  });
});

describe('AuthContext', () => {
  it('模擬登入後顯示歡迎訊息，登出後回到登入按鈕', () => {
    render(<App />);

    fireEvent.click(screen.getByRole('button', { name: /模擬登入/ }));
    expect(screen.getByText(/歡迎，王小明/)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: '登出' }));
    expect(screen.getByRole('button', { name: /模擬登入/ })).toBeInTheDocument();
  });
});

describe('忘記包 Provider（邊界情況）', () => {
  it('useAuth 在 AuthProvider 外使用會丟出錯誤', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    expect(() => render(<OutsideAuth />)).toThrow('useAuth 必須在 <AuthProvider> 內使用');
    vi.restoreAllMocks();
  });

  it('useTheme 在 ThemeProvider 外使用會丟出錯誤', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    expect(() => render(<OutsideTheme />)).toThrow('useTheme 必須在 <ThemeProvider> 內使用');
    vi.restoreAllMocks();
  });
});
