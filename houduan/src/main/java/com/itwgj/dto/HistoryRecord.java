package com.itwgj.dto;

public class HistoryRecord {
    private String taskId;
    private String fileName;
    private String status;
    private String createdAt;

    public HistoryRecord() {
    }

    public HistoryRecord(String taskId, String fileName, String status, String createdAt) {
        this.taskId = taskId;
        this.fileName = fileName;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
