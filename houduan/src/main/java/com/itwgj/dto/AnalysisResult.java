package com.itwgj.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResult {
    private String taskId;
    private String fileName;
    private Integer totalWords;
    private Integer uniqueWords;
    private List<WordFrequency> wordFrequencies;
    private String analyzedAt;
}
