package com.juitlearn.example.unit06b.exception;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("找不到 id=" + id + " 的待辦事項");
    }
}
