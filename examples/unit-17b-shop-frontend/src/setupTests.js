import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';

// 每個測試結束後卸載畫面並清空儲存，避免上一個測試影響下一個
afterEach(() => {
  cleanup();
  localStorage.clear();
});
