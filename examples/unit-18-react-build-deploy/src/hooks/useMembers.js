import { useEffect, useState } from 'react';
import { memberApi } from '../services/apiClient.js';

/**
 * 自訂 Hook：查詢會員清單。
 * hooks/ 資料夾放的是跟畫面無關、可重用的狀態邏輯，
 * 延續 unit-14／unit-17 學過的 loading/error/data 三態模式（這裡只做查詢，無新增／刪除）。
 * @returns {{members: Array<{id: number, name: string, email: string}>, loading: boolean, error: Error|null}} 會員清單與請求狀態
 */
export function useMembers() {
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    memberApi
      .list()
      .then((data) => {
        if (!cancelled) setMembers(data);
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
  }, []);

  return { members, loading, error };
}
