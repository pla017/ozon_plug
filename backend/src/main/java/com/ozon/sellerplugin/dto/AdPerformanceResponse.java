package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 广告效果数据响应DTO
 */
public class AdPerformanceResponse {
    private boolean success;
    private String campaignId;
    private Integer impressions;
    private Integer clicks;
    private BigDecimal clickThroughRate;
    private Integer conversions;
    private BigDecimal conversionRate;
    private BigDecimal cost;
    private BigDecimal revenue;
    private BigDecimal roi;
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public AdPerformanceResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public AdPerformanceResponse(boolean success, String campaignId, Integer impressions, Integer clicks, Integer conversions, BigDecimal cost, BigDecimal revenue) {
        this();
        this.success = success;
        this.campaignId = campaignId;
        this.impressions = impressions;
        this.clicks = clicks;
        this.conversions = conversions;
        this.cost = cost;
        this.revenue = revenue;
        
        // 计算衍生指标
        if (impressions != null && impressions > 0 && clicks != null) {
            this.clickThroughRate = BigDecimal.valueOf(clicks).divide(BigDecimal.valueOf(impressions), 4, BigDecimal.ROUND_HALF_UP);
        }
        if (clicks != null && clicks > 0 && conversions != null) {
            this.conversionRate = BigDecimal.valueOf(conversions).divide(BigDecimal.valueOf(clicks), 4, BigDecimal.ROUND_HALF_UP);
        }
        if (cost != null && cost.compareTo(BigDecimal.ZERO) > 0 && revenue != null) {
            this.roi = revenue.subtract(cost).divide(cost, 4, BigDecimal.ROUND_HALF_UP);
        }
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
    
    public Integer getImpressions() {
        return impressions;
    }
    
    public void setImpressions(Integer impressions) {
        this.impressions = impressions;
    }
    
    public Integer getClicks() {
        return clicks;
    }
    
    public void setClicks(Integer clicks) {
        this.clicks = clicks;
    }
    
    public BigDecimal getClickThroughRate() {
        return clickThroughRate;
    }
    
    public void setClickThroughRate(BigDecimal clickThroughRate) {
        this.clickThroughRate = clickThroughRate;
    }
    
    public Integer getConversions() {
        return conversions;
    }
    
    public void setConversions(Integer conversions) {
        this.conversions = conversions;
    }
    
    public BigDecimal getConversionRate() {
        return conversionRate;
    }
    
    public void setConversionRate(BigDecimal conversionRate) {
        this.conversionRate = conversionRate;
    }
    
    public BigDecimal getCost() {
        return cost;
    }
    
    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }
    
    public BigDecimal getRevenue() {
        return revenue;
    }
    
    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
    
    public BigDecimal getRoi() {
        return roi;
    }
    
    public void setRoi(BigDecimal roi) {
        this.roi = roi;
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
        return "AdPerformanceResponse{" +
                "success=" + success +
                ", campaignId='" + campaignId + '\'' +
                ", impressions=" + impressions +
                ", clicks=" + clicks +
                ", clickThroughRate=" + clickThroughRate +
                ", conversions=" + conversions +
                ", conversionRate=" + conversionRate +
                ", cost=" + cost +
                ", revenue=" + revenue +
                ", roi=" + roi +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}