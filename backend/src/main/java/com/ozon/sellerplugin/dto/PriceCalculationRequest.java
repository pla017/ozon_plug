package com.ozon.sellerplugin.dto;

import com.ozon.sellerplugin.model.PricingRule;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 价格计算请求DTO
 */
public class PriceCalculationRequest {
    
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @NotNull(message = "当前价格不能为空")
    @DecimalMin(value = "0.01", message = "当前价格必须大于0")
    private BigDecimal currentPrice;
    
    @NotNull(message = "定价规则不能为空")
    private PricingRule pricingRule;
    
    @DecimalMin(value = "0.01", message = "最低价格必须大于0")
    private BigDecimal minPrice;
    
    @DecimalMin(value = "0.01", message = "最高价格必须大于0")
    private BigDecimal maxPrice;
    
    @DecimalMin(value = "0.0", message = "最低利润率不能为负数")
    private Double minProfitMargin;
    
    private BigDecimal competitorMinPrice;
    private BigDecimal competitorAvgPrice;
    
    public PriceCalculationRequest() {}
    
    public PriceCalculationRequest(Long productId, BigDecimal currentPrice, PricingRule pricingRule) {
        this.productId = productId;
        this.currentPrice = currentPrice;
        this.pricingRule = pricingRule;
    }
    
    // Getters and Setters
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }
    
    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }
    
    public PricingRule getPricingRule() {
        return pricingRule;
    }
    
    public void setPricingRule(PricingRule pricingRule) {
        this.pricingRule = pricingRule;
    }
    
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    public Double getMinProfitMargin() {
        return minProfitMargin;
    }
    
    public void setMinProfitMargin(Double minProfitMargin) {
        this.minProfitMargin = minProfitMargin;
    }
    
    public BigDecimal getCompetitorMinPrice() {
        return competitorMinPrice;
    }
    
    public void setCompetitorMinPrice(BigDecimal competitorMinPrice) {
        this.competitorMinPrice = competitorMinPrice;
    }
    
    public BigDecimal getCompetitorAvgPrice() {
        return competitorAvgPrice;
    }
    
    public void setCompetitorAvgPrice(BigDecimal competitorAvgPrice) {
        this.competitorAvgPrice = competitorAvgPrice;
    }
    
    @Override
    public String toString() {
        return "PriceCalculationRequest{" +
                "productId=" + productId +
                ", currentPrice=" + currentPrice +
                ", pricingRule=" + pricingRule +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", minProfitMargin=" + minProfitMargin +
                ", competitorMinPrice=" + competitorMinPrice +
                ", competitorAvgPrice=" + competitorAvgPrice +
                '}';
    }
}