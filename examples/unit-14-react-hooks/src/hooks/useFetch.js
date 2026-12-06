import { useEffect, useState } from 'react';

/**
 * 自訂 Hook：封裝「呼叫 API + 管理 loading/error/data 三種狀態」這段重複邏輯。
 * 任何元件只要呼叫 useFetch(url) 就能拿到這三個狀態，不需要重複寫 useEffect + fetch。
 *
 * 相依陣列只放 [url]：url 改變時才重新打一次 API。
 * 清除函式（return 的那個函式）避免元件已經卸載、或 url 已經換了之後，
 * 還用「過期」的那次請求結果去呼叫 setData/setError，造成 React 的警告或錯誤畫面。
 *
 * @param {string} url - 要呼叫的 API 路徑
 * @returns {{data: any, loading: boolean, error: Error|null}} 目前的請求資料、是否載入中、錯誤物件
 */
export function useFetch(url) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;

    setLoading(true);
    setError(null);

    fetch(url)
      .then((res) => {
        if (!res.ok) {
          throw new Error(`API 回應錯誤：${res.status}`);
        }
        return res.json();
      })
      .then((json) => {
        if (!cancelled) setData(json);
      })
      .catch((err) => {
        if (!cancelled) setError(err);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [url]);

  return { data, loading, error };
}
