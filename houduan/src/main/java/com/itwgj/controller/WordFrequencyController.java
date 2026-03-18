package com.itwgj.controller;

import com.itwgj.common.Result;
import com.itwgj.dto.AnalysisResult;
import com.itwgj.dto.HistoryResponse;
import com.itwgj.dto.UploadResponse;
import com.itwgj.service.WordFrequencyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/word")
@Slf4j
public class WordFrequencyController {

    @Autowired
    private WordFrequencyService wordFrequencyService;

    @PostMapping("/upload")
    public Result<UploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            log.info("开始上传文件: {}", file.getOriginalFilename());
            UploadResponse response = wordFrequencyService.uploadFile(file);
            log.info("文件上传成功，分析任务已创建: {}", response.getTaskId());
            return Result.success("文件上传成功，分析任务已创建", response);
        } catch (RuntimeException e) {
            log.error("文件上传失败: {}", e.getMessage());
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
            log.info("查询分析结果: taskId={}, sortBy={}, order={}, limit={}", taskId, sortBy, order, limit);
            AnalysisResult result = wordFrequencyService.getAnalysisResult(taskId, sortBy, order, limit);
            log.info("查询分析结果成功: {}", taskId);
            return Result.success("查询成功", result);
        } catch (RuntimeException e) {
            log.error("查询分析结果失败: {}", e.getMessage());
            if (e.getMessage().contains("分析任务尚未完成")) {
                return Result.error(400, e.getMessage());
            }
            return Result.error("分析任务执行失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<HistoryResponse> getHistory() {
        try {
            log.info("查询历史记录");
            HistoryResponse response = wordFrequencyService.getHistory();
            log.info("查询历史记录成功，共{}条", response.getTotal());
            return Result.success("查询成功", response);
        } catch (Exception e) {
            log.error("查询历史记录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{taskId}")
    public Result<Void> deleteTask(@PathVariable String taskId) {
        try {
            log.info("删除任务: {}", taskId);
            wordFrequencyService.deleteTask(taskId);
            log.info("删除任务成功: {}", taskId);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除任务失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
