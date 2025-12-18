package com.ozon.sellerplugin.dto;

import java.time.LocalDateTime;

/**
 * 商品上传响应DTO
 */
public class ProductUploadResponse {
    private boolean success;
    private String productId;
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    
    public ProductUploadResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ProductUploadResponse(boolean success, String productId, String message) {
        this();
        this.success = success;
        this.productId = productId;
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
        return "ProductUploadResponse{" +
                "success=" + success +
                ", productId='" + productId + '\'' +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}