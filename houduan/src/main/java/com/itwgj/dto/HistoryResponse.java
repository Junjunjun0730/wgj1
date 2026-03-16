package com.itwgj.dto;

import java.util.List;

public class HistoryResponse {
    private List<HistoryRecord> records;
    private Integer total;

    public HistoryResponse() {
    }

    public HistoryResponse(List<HistoryRecord> records, Integer total) {
        this.records = records;
        this.total = total;
    }

    public List<HistoryRecord> getRecords() {
        return records;
    }

    public void setRecords(List<HistoryRecord> records) {
        this.records = records;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }
}
