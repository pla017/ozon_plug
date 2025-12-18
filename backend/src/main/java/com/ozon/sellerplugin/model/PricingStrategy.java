package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pricing_strategies")
public class PricingStrategy {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "商品ID不能为空")
    @Column(nullable = false)
    private Long productId;
    
    @NotNull(message = "最低价格不能为空")
    @DecimalMin(value = "0.01", message = "最低价格必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minPrice;
    
    @NotNull(message = "最高价格不能为空")
    @DecimalMin(value = "0.01", message = "最高价格必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal maxPrice;
    
    @NotNull(message = "最低利润率不能为空")
    @DecimalMin(value = "0.0", message = "最低利润率不能为负数")
    @DecimalMax(value = "1.0", message = "最低利润率不能超过100%")
    @Column(nullable = false, precision = 5, scale = 4)
    private Double minProfitMargin;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PricingRule rule;
    
    @Column(nullable = false)
    private Boolean autoUpdate;
    
    // 构造函数
    public PricingStrategy() {
        this.autoUpdate = true;
        this.rule = PricingRule.COMPETITIVE;
    }
    
    public PricingStrategy(Long productId, BigDecimal minPrice, BigDecimal maxPrice, Double minProfitMargin) {
        this();
        this.productId = productId;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.minProfitMargin = minProfitMargin;
    }
    
    // 验证价格范围的业务逻辑
    @PrePersist
    @PreUpdate
    private void validatePriceRange() {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("最低价格不能高于最高价格");
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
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
    
    public PricingRule getRule() {
        return rule;
    }
    
    public void setRule(PricingRule rule) {
        this.rule = rule;
    }
    
    public Boolean getAutoUpdate() {
        return autoUpdate;
    }
    
    public void setAutoUpdate(Boolean autoUpdate) {
        this.autoUpdate = autoUpdate;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PricingStrategy that = (PricingStrategy) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "PricingStrategy{" +
                "id=" + id +
                ", productId=" + productId +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", minProfitMargin=" + minProfitMargin +
                ", rule=" + rule +
                ", autoUpdate=" + autoUpdate +
                '}';
    }
}