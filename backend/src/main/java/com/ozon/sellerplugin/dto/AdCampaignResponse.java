package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 广告活动响应DTO
 */
public class AdCampaignResponse {
    private boolean success;
    private String campaignId;
    private String name;
    private BigDecimal budget;
    private String status;
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public AdCampaignResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public AdCampaignResponse(boolean success, String campaignId, String name, String message) {
        this();
        this.success = success;
        this.campaignId = campaignId;
        this.name = name;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getCampaignId() {
        return campaignId;
    }
    
    public void setCampaignId(String campaignId) {
        this.campaignId = campaignId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public BigDecimal getBudget() {
        return budget;
    }
    
    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
        return "AdCampaignResponse{" +
                "success=" + success +
                ", campaignId='" + campaignId + '\'' +
                ", name='" + name + '\'' +
                ", budget=" + budget +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}