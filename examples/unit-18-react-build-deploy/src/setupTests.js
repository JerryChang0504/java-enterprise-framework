import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';

// 每個測試結束後卸載畫面，避免上一個測試渲染的元素影響下一個測試
afterEach(() => {
  cleanup();
});
