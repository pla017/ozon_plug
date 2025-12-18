package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_history")
public class PriceHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "商品ID不能为空")
    @Column(nullable = false)
    private Long productId;
    
    @DecimalMin(value = "0.01", message = "旧价格必须大于0")
    @Column(precision = 10, scale = 2)
    private BigDecimal oldPrice;
    
    @NotNull(message = "新价格不能为空")
    @DecimalMin(value = "0.01", message = "新价格必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal newPrice;
    
    @Column(length = 200)
    private String changeReason;
    
    @NotNull
    @Column(nullable = false)
    private LocalDateTime changedAt;
    
    // 构造函数
    public PriceHistory() {
        this.changedAt = LocalDateTime.now();
    }
    
    public PriceHistory(Long productId, BigDecimal oldPrice, BigDecimal newPrice, String changeReason) {
        this();
        this.productId = productId;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.changeReason = changeReason;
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
    
    public String getChangeReason() {
        return changeReason;
    }
    
    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }
    
    public LocalDateTime getChangedAt() {
        return changedAt;
    }
    
    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PriceHistory that = (PriceHistory) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "PriceHistory{" +
                "id=" + id +
                ", productId=" + productId +
                ", oldPrice=" + oldPrice +
                ", newPrice=" + newPrice +
                ", changeReason='" + changeReason + '\'' +
                ", changedAt=" + changedAt +
                '}';
    }
}