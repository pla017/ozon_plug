package com.ozon.sellerplugin.dto;

import java.math.BigDecimal;

/**
 * 价格计算结果DTO
 */
public class PriceCalculationResult {
    
    private Long productId;
    private BigDecimal currentPrice;
    private BigDecimal suggestedPrice;
    private String calculationReason;
    private boolean priceChanged;
    private boolean withinProfitMargin;
    private boolean withinPriceRange;
    
    public PriceCalculationResult() {}
    
    public PriceCalculationResult(Long productId, BigDecimal currentPrice, BigDecimal suggestedPrice, String calculationReason) {
        this.productId = productId;
        this.currentPrice = currentPrice;
        this.suggestedPrice = suggestedPrice;
        this.calculationReason = calculationReason;
        this.priceChanged = !currentPrice.equals(suggestedPrice);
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
    
    public BigDecimal getSuggestedPrice() {
        return suggestedPrice;
    }
    
    public void setSuggestedPrice(BigDecimal suggestedPrice) {
        this.suggestedPrice = suggestedPrice;
        this.priceChanged = currentPrice != null && !currentPrice.equals(suggestedPrice);
    }
    
    public String getCalculationReason() {
        return calculationReason;
    }
    
    public void setCalculationReason(String calculationReason) {
        this.calculationReason = calculationReason;
    }
    
    public boolean isPriceChanged() {
        return priceChanged;
    }
    
    public void setPriceChanged(boolean priceChanged) {
        this.priceChanged = priceChanged;
    }
    
    public boolean isWithinProfitMargin() {
        return withinProfitMargin;
    }
    
    public void setWithinProfitMargin(boolean withinProfitMargin) {
        this.withinProfitMargin = withinProfitMargin;
    }
    
    public boolean isWithinPriceRange() {
        return withinPriceRange;
    }
    
    public void setWithinPriceRange(boolean withinPriceRange) {
        this.withinPriceRange = withinPriceRange;
    }
    
    @Override
    public String toString() {
        return "PriceCalculationResult{" +
                "productId=" + productId +
                ", currentPrice=" + currentPrice +
                ", suggestedPrice=" + suggestedPrice +
                ", calculationReason='" + calculationReason + '\'' +
                ", priceChanged=" + priceChanged +
                ", withinProfitMargin=" + withinProfitMargin +
                ", withinPriceRange=" + withinPriceRange +
                '}';
    }
}