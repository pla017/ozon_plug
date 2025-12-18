package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "competitor_prices")
public class CompetitorPrice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "商品ID不能为空")
    @Column(nullable = false)
    private Long productId;
    
    @NotBlank(message = "竞争对手名称不能为空")
    @Column(nullable = false, length = 100)
    private String competitorName;
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(length = 1000)
    private String productUrl;
    
    @NotNull
    @Column(nullable = false)
    private LocalDateTime scrapedAt;
    
    @Column
    private Boolean available;
    
    // 构造函数
    public CompetitorPrice() {
        this.scrapedAt = LocalDateTime.now();
        this.available = true;
    }
    
    public CompetitorPrice(Long productId, String competitorName, BigDecimal price, String productUrl) {
        this();
        this.productId = productId;
        this.competitorName = competitorName;
        this.price = price;
        this.productUrl = productUrl;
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
    
    public String getCompetitorName() {
        return competitorName;
    }
    
    public void setCompetitorName(String competitorName) {
        this.competitorName = competitorName;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getProductUrl() {
        return productUrl;
    }
    
    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }
    
    public LocalDateTime getScrapedAt() {
        return scrapedAt;
    }
    
    public void setScrapedAt(LocalDateTime scrapedAt) {
        this.scrapedAt = scrapedAt;
    }
    
    public Boolean getAvailable() {
        return available;
    }
    
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompetitorPrice that = (CompetitorPrice) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "CompetitorPrice{" +
                "id=" + id +
                ", productId=" + productId +
                ", competitorName='" + competitorName + '\'' +
                ", price=" + price +
                ", productUrl='" + productUrl + '\'' +
                ", scrapedAt=" + scrapedAt +
                ", available=" + available +
                '}';
    }
}