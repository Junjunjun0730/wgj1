package com.itwgj.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoryRecord {
    private String taskId;
    private String fileName;
    private String status;
    private String createdAt;
}
