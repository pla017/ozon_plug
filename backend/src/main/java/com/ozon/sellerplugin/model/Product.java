package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 500, message = "商品标题长度不能超过500字符")
    @Column(nullable = false, length = 500)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @NotBlank(message = "商品类别不能为空")
    @Size(max = 100, message = "商品类别长度不能超过100字符")
    @Column(nullable = false, length = 100)
    private String category;
    
    @Size(max = 1000, message = "图片URL长度不能超过1000字符")
    @Column(length = 1000)
    private String imageUrl;
    
    @DecimalMin(value = "0.0", message = "潜力评分不能为负数")
    @DecimalMax(value = "100.0", message = "潜力评分不能超过100")
    @Column(precision = 5, scale = 2)
    private Double potentialScore;
    
    @Column(nullable = false)
    private LocalDateTime scrapedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;
    
    // 构造函数
    public Product() {
        this.scrapedAt = LocalDateTime.now();
        this.status = ProductStatus.SCRAPED;
    }
    
    public Product(String title, String description, BigDecimal price, String category) {
        this();
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public Double getPotentialScore() {
        return potentialScore;
    }
    
    public void setPotentialScore(Double potentialScore) {
        this.potentialScore = potentialScore;
    }
    
    public LocalDateTime getScrapedAt() {
        return scrapedAt;
    }
    
    public void setScrapedAt(LocalDateTime scrapedAt) {
        this.scrapedAt = scrapedAt;
    }
    
    public ProductStatus getStatus() {
        return status;
    }
    
    public void setStatus(ProductStatus status) {
        this.status = status;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id != null && id.equals(product.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", potentialScore=" + potentialScore +
                ", status=" + status +
                '}';
    }
}