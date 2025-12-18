package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售数据响应DTO
 */
public class SalesDataResponse {
    private boolean success;
    private String dateRange;
    private BigDecimal totalRevenue;
    private Integer totalOrders;
    private BigDecimal totalProfit;
    private List<DailySalesData> dailyData;
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public SalesDataResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public SalesDataResponse(boolean success, String dateRange, BigDecimal totalRevenue, Integer totalOrders, BigDecimal totalProfit) {
        this();
        this.success = success;
        this.dateRange = dateRange;
        this.totalRevenue = totalRevenue;
        this.totalOrders = totalOrders;
        this.totalProfit = totalProfit;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getDateRange() {
        return dateRange;
    }
    
    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public Integer getTotalOrders() {
        return totalOrders;
    }
    
    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }
    
    public BigDecimal getTotalProfit() {
        return totalProfit;
    }
    
    public void setTotalProfit(BigDecimal totalProfit) {
        this.totalProfit = totalProfit;
    }
    
    public List<DailySalesData> getDailyData() {
        return dailyData;
    }
    
    public void setDailyData(List<DailySalesData> dailyData) {
        this.dailyData = dailyData;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "SalesDataResponse{" +
                "success=" + success +
                ", dateRange='" + dateRange + '\'' +
                ", totalRevenue=" + totalRevenue +
                ", totalOrders=" + totalOrders +
                ", totalProfit=" + totalProfit +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}