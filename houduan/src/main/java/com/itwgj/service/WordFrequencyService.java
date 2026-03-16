package com.itwgj.service;

import com.itwgj.dto.AnalysisResult;
import com.itwgj.dto.HistoryRecord;
import com.itwgj.dto.HistoryResponse;
import com.itwgj.dto.UploadResponse;
import com.itwgj.dto.WordFrequency;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class WordFrequencyService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final Map<String, AnalysisTask> taskStore = new ConcurrentHashMap<>();
    private static final List<HistoryRecord> historyRecords = new ArrayList<>();

    public UploadResponse uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".txt")) {
            throw new RuntimeException("仅支持.txt格式文件");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("文件大小超过限制");
        }

        try {
            String taskId = UUID.randomUUID().toString();
            String content = new String(file.getBytes(), "UTF-8");

            AnalysisTask task = new AnalysisTask();
            task.setTaskId(taskId);
            task.setFileName(originalFilename);
            task.setFileContent(content);
            task.setCreatedAt(LocalDateTime.now());
            task.setStatus("SUCCESS");

            AnalysisResult result = analyzeText(taskId, originalFilename, content);
            task.setAnalysisResult(result);

            taskStore.put(taskId, task);

            HistoryRecord record = new HistoryRecord();
            record.setTaskId(taskId);
            record.setFileName(originalFilename);
            record.setStatus("SUCCESS");
            record.setCreatedAt(task.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            historyRecords.add(0, record);

            return new UploadResponse(taskId, originalFilename, file.getSize());
        } catch (Exception e) {
            throw new RuntimeException("文件处理失败: " + e.getMessage());
        }
    }

    public AnalysisResult getAnalysisResult(String taskId, String sortBy, String order, Integer limit) {
        AnalysisTask task = taskStore.get(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        if (!"SUCCESS".equals(task.getStatus())) {
            throw new RuntimeException("分析任务尚未完成");
        }

        AnalysisResult result = task.getAnalysisResult();
        List<WordFrequency> frequencies = new ArrayList<>(result.getWordFrequencies());

        if ("word".equals(sortBy)) {
            frequencies.sort(Comparator.comparing(WordFrequency::getWord));
        } else {
            frequencies.sort(Comparator.comparing(WordFrequency::getFrequency).reversed());
        }

        if ("asc".equals(order)) {
            Collections.reverse(frequencies);
        }

        if (limit != null && limit > 0 && frequencies.size() > limit) {
            frequencies = frequencies.subList(0, limit);
        }

        result.setWordFrequencies(frequencies);
        return result;
    }

    public HistoryResponse getHistory() {
        return new HistoryResponse(new ArrayList<>(historyRecords), historyRecords.size());
    }

    public void deleteTask(String taskId) {
        taskStore.remove(taskId);
        historyRecords.removeIf(record -> record.getTaskId().equals(taskId));
    }

    private AnalysisResult analyzeText(String taskId, String fileName, String content) {
        String[] words = content.toLowerCase().split("[\\s\\p{Punct}]+");

        Map<String, Integer> wordCountMap = new HashMap<>();
        for (String word : words) {
            if (word.length() > 0) {
                wordCountMap.put(word, wordCountMap.getOrDefault(word, 0) + 1);
            }
        }

        List<WordFrequency> wordFrequencies = wordCountMap.entrySet().stream()
                .map(entry -> new WordFrequency(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(WordFrequency::getFrequency).reversed())
                .collect(Collectors.toList());

        AnalysisResult result = new AnalysisResult();
        result.setTaskId(taskId);
        result.setFileName(fileName);
        result.setTotalWords(words.length);
        result.setUniqueWords(wordCountMap.size());
        result.setWordFrequencies(wordFrequencies);
        result.setAnalyzedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        return result;
    }

    private static class AnalysisTask {
        private String taskId;
        private String fileName;
        private String fileContent;
        private LocalDateTime createdAt;
        private String status;
        private AnalysisResult analysisResult;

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

        public String getFileContent() {
            return fileContent;
        }

        public void setFileContent(String fileContent) {
            this.fileContent = fileContent;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public AnalysisResult getAnalysisResult() {
            return analysisResult;
        }

        public void setAnalysisResult(AnalysisResult analysisResult) {
            this.analysisResult = analysisResult;
        }
    }
}
