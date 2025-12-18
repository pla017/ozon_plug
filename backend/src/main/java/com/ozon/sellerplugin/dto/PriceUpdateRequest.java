package com.ozon.sellerplugin.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 价格更新请求DTO
 */
public class PriceUpdateRequest {
    
    @NotBlank(message = "商品ID不能为空")
    private String productId;
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    
    public PriceUpdateRequest() {}
    
    public PriceUpdateRequest(String productId, BigDecimal price) {
        this.productId = productId;
        this.price = price;
    }
    
    // Getters and Setters
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    @Override
    public String toString() {
        return "PriceUpdateRequest{" +
                "productId='" + productId + '\'' +
                ", price=" + price +
                '}';
    }
}