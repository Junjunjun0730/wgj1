package com.itwgj.dto;

import java.util.List;

public class AnalysisResult {
    private String taskId;
    private String fileName;
    private Integer totalWords;
    private Integer uniqueWords;
    private List<WordFrequency> wordFrequencies;
    private String analyzedAt;

    public AnalysisResult() {
    }

    public AnalysisResult(String taskId, String fileName, Integer totalWords, Integer uniqueWords, List<WordFrequency> wordFrequencies, String analyzedAt) {
        this.taskId = taskId;
        this.fileName = fileName;
        this.totalWords = totalWords;
        this.uniqueWords = uniqueWords;
        this.wordFrequencies = wordFrequencies;
        this.analyzedAt = analyzedAt;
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

    public Integer getTotalWords() {
        return totalWords;
    }

    public void setTotalWords(Integer totalWords) {
        this.totalWords = totalWords;
    }

    public Integer getUniqueWords() {
        return uniqueWords;
    }

    public void setUniqueWords(Integer uniqueWords) {
        this.uniqueWords = uniqueWords;
    }

    public List<WordFrequency> getWordFrequencies() {
        return wordFrequencies;
    }

    public void setWordFrequencies(List<WordFrequency> wordFrequencies) {
        this.wordFrequencies = wordFrequencies;
    }

    public String getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(String analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}
