package com.itwgj.dto;

public class UploadResponse {
    private String taskId;
    private String fileName;
    private Long fileSize;

    public UploadResponse() {
    }

    public UploadResponse(String taskId, String fileName, Long fileSize) {
        this.taskId = taskId;
        this.fileName = fileName;
        this.fileSize = fileSize;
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

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}
