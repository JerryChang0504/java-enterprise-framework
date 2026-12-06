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

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public TaskStore() {
        save(new Task(null, "安裝 Node.js 與 Vite", true));
        save(new Task(null, "幫 Member API 補上 Swagger 註解", false));
    }

    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
    }

    public Task findById(Long id) {
        return tasks.get(id);
    }

    public Task save(Task task) {
        if (task.getId() == null) {
            Task created = new Task(sequence.incrementAndGet(), task.getTitle(), task.isDone());
            tasks.put(created.getId(), created);
            return created;
        }
        tasks.put(task.getId(), task);
        return task;
    }

    public void deleteById(Long id) {
        tasks.remove(id);
    }

    public boolean existsById(Long id) {
        return tasks.containsKey(id);
    }
}
