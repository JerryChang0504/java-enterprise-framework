import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/http.js';

/**
 * 通用的非同步載入 Hook，統一處理 loading / error / data。
 * @param {() => Promise<*>} fn 回傳 Promise 的載入函式（依賴變動時請用 useCallback 包住）
 * @returns {{data:*,loading:boolean,error:string,reload:Function}} 狀態與重新載入方法
 */
export function useAsync(fn) {
  const [state, setState] = useState({ data: null, loading: true, error: '' });
  const reload = useCallback(() => {
    setState((s) => ({ ...s, loading: true, error: '' }));
    return fn()
      .then((data) => setState({ data, loading: false, error: '' }))
      .catch((e) => setState({ data: null, loading: false, error: errorMessage(e) }));
  }, [fn]);
  useEffect(() => { reload(); }, [reload]);
  return { ...state, reload };
}
