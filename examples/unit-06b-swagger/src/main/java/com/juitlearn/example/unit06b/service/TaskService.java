package com.juitlearn.example.unit06b.service;

import com.juitlearn.example.unit06b.entity.Task;
import com.juitlearn.example.unit06b.exception.TaskNotFoundException;
import com.juitlearn.example.unit06b.store.TaskStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskStore taskStore;

    public TaskService(TaskStore taskStore) {
        this.taskStore = taskStore;
    }

    public List<Task> listAll() {
        return taskStore.findAll();
    }

    public Task get(Long id) {
        Task task = taskStore.findById(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    public Task create(String title, boolean done) {
        return taskStore.save(new Task(null, title, done));
    }

    public Task update(Long id, String title, boolean done) {
        if (!taskStore.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        Task updated = new Task(id, title, done);
        return taskStore.save(updated);
    }

    public void delete(Long id) {
        if (!taskStore.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskStore.deleteById(id);
    }
}
