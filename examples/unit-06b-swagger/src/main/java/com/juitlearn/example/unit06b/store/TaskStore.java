package com.juitlearn.example.unit06b.store;

import com.juitlearn.example.unit06b.entity.Task;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 純記憶體儲存，應用程式重啟後資料就會消失——教學重點放在 Swagger，不放在持久化。
 */
@Component
public class TaskStore {

    /** 用 Map 當作簡易資料表，key 是待辦事項 id。 */
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();

    /** 產生遞增 id 的計數器，模擬資料庫的自動遞增主鍵。 */
    private final AtomicLong sequence = new AtomicLong(0);

    /** 建構子，順便塞兩筆示範資料，方便啟動後立刻在 Swagger UI 上測試查詢。 */
    public TaskStore() {
        save(new Task(null, "安裝 Node.js 與 Vite", true));
        save(new Task(null, "幫 Member API 補上 Swagger 註解", false));
    }

    /**
     * 查詢所有待辦事項，依 id 排序。
     *
     * @return 所有待辦事項的清單
     */
    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
    }

    /**
     * 依 id 查詢單一待辦事項。
     *
     * @param id 待辦事項流水號
     * @return 找到的待辦事項；若不存在則回傳 null
     */
    public Task findById(Long id) {
        return tasks.get(id);
    }

    /**
     * 新增或覆蓋儲存一筆待辦事項。id 為 null 時視為新增，會自動產生新的 id。
     *
     * @param task 要儲存的待辦事項
     * @return 儲存後的待辦事項（新增時含有自動產生的 id）
     */
    public Task save(Task task) {
        if (task.getId() == null) {
            Task created = new Task(sequence.incrementAndGet(), task.getTitle(), task.isDone());
            tasks.put(created.getId(), created);
            return created;
        }
        tasks.put(task.getId(), task);
        return task;
    }

    /**
     * 依 id 刪除待辦事項，若不存在則不做任何事。
     *
     * @param id 要刪除的待辦事項流水號
     */
    public void deleteById(Long id) {
        tasks.remove(id);
    }

    /**
     * 檢查指定 id 的待辦事項是否存在。
     *
     * @param id 待辦事項流水號
     * @return true 表示存在
     */
    public boolean existsById(Long id) {
        return tasks.containsKey(id);
    }
}
