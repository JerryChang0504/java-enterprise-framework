import { useCallback, useEffect, useState } from 'react';
import { memberApi } from '../services/apiClient.js';

/**
 * 封裝「會員清單」的查詢 + 新增 + 刪除，統一管理 loading/error 狀態，
 * 延續 unit-14 學過的 useFetch 概念，差別是這裡除了查詢（讀），
 * 還有新增、刪除（寫），寫入成功後要重新查詢一次，讓畫面跟後端資料保持同步。
 */
export function useMembers() {
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    return memberApi
      .list()
      .then((data) => setMembers(data))
      .catch((err) => setError(err))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  async function addMember(name, email) {
    await memberApi.create({ name, email });
    await reload(); // 後端資料變化不會自動反映到前端，寫入成功後要主動重新查詢
  }

  async function deleteMember(id) {
    await memberApi.remove(id);
    await reload();
  }

  return { members, loading, error, addMember, deleteMember };
}
