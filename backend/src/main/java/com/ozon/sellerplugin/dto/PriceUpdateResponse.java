package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 价格更新响应DTO
 */
public class PriceUpdateResponse {
    private boolean success;
    private String productId;
    private BigDecimal oldPrice;
    private BigDecimal newPrice;
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public PriceUpdateResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public PriceUpdateResponse(boolean success, String productId, BigDecimal oldPrice, BigDecimal newPrice, String message) {
        this();
        this.success = success;
        this.productId = productId;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public BigDecimal getOldPrice() {
        return oldPrice;
    }
    
    public void setOldPrice(BigDecimal oldPrice) {
        this.oldPrice = oldPrice;
    }
    
    public BigDecimal getNewPrice() {
        return newPrice;
    }
    
    public void setNewPrice(BigDecimal newPrice) {
        this.newPrice = newPrice;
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
        return "PriceUpdateResponse{" +
                "success=" + success +
                ", productId='" + productId + '\'' +
                ", oldPrice=" + oldPrice +
                ", newPrice=" + newPrice +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}