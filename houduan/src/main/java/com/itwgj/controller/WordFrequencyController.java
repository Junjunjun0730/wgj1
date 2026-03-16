package com.itwgj.controller;

import com.itwgj.common.Result;
import com.itwgj.dto.AnalysisResult;
import com.itwgj.dto.HistoryResponse;
import com.itwgj.dto.UploadResponse;
import com.itwgj.service.WordFrequencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/word")
public class WordFrequencyController {

    @Autowired
    private WordFrequencyService wordFrequencyService;

    @PostMapping("/upload")
    public Result<UploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            UploadResponse response = wordFrequencyService.uploadFile(file);
            return Result.success("文件上传成功，分析任务已创建", response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("仅支持.txt格式文件")) {
                return Result.error(400, e.getMessage());
            } else if (e.getMessage().contains("文件大小超过限制")) {
                return Result.error(413, e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{taskId}")
    public Result<AnalysisResult> getAnalysisResult(
            @PathVariable String taskId,
            @RequestParam(required = false, defaultValue = "frequency") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(required = false, defaultValue = "0") Integer limit) {
        try {
            AnalysisResult result = wordFrequencyService.getAnalysisResult(taskId, sortBy, order, limit);
            return Result.success("查询成功", result);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("分析任务尚未完成")) {
                return Result.error(400, e.getMessage());
            }
            return Result.error("分析任务执行失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<HistoryResponse> getHistory() {
        try {
            HistoryResponse response = wordFrequencyService.getHistory();
            return Result.success("查询成功", response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{taskId}")
    public Result<Void> deleteTask(@PathVariable String taskId) {
        try {
            wordFrequencyService.deleteTask(taskId);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
