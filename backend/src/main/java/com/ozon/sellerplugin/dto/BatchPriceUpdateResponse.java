package com.ozon.sellerplugin.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 批量价格更新响应DTO
 */
public class BatchPriceUpdateResponse {
    private boolean success;
    private int totalCount;
    private int successCount;
    private int failureCount;
    private List<PriceUpdateResponse> results;
    private String message;
    private LocalDateTime timestamp;
    
    public BatchPriceUpdateResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public BatchPriceUpdateResponse(int totalCount, int successCount, int failureCount, List<PriceUpdateResponse> results) {
        this();
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.results = results;
        this.success = failureCount == 0;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public int getTotalCount() {
        return totalCount;
    }
    
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
    
    public int getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }
    
    public int getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(int failureCount) {
        this.failureCount = failureCount;
    }
    
    public List<PriceUpdateResponse> getResults() {
        return results;
    }
    
    public void setResults(List<PriceUpdateResponse> results) {
        this.results = results;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "BatchPriceUpdateResponse{" +
                "success=" + success +
                ", totalCount=" + totalCount +
                ", successCount=" + successCount +
                ", failureCount=" + failureCount +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}