package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ad_campaigns")
public class AdCampaign {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "广告活动名称不能为空")
    @Size(max = 200, message = "广告活动名称长度不能超过200字符")
    @Column(nullable = false, length = 200)
    private String name;
    
    @NotNull(message = "广告预算不能为空")
    @DecimalMin(value = "1.00", message = "广告预算必须大于等于1元")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal budget;
    
    @NotNull(message = "开始日期不能为空")
    @Column(nullable = false)
    private LocalDate startDate;
    
    @Column
    private LocalDate endDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CampaignStatus status;
    
    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AdKeyword> keywords = new ArrayList<>();
    
    // 构造函数
    public AdCampaign() {
        this.status = CampaignStatus.DRAFT;
    }
    
    public AdCampaign(String name, BigDecimal budget, LocalDate startDate) {
        this();
        this.name = name;
        this.budget = budget;
        this.startDate = startDate;
    }
    
    // 业务逻辑验证
    @PrePersist
    @PreUpdate
    private void validateDates() {
        if (endDate != null && startDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }
    }
    
    // 添加关键词的便利方法
    public void addKeyword(AdKeyword keyword) {
        keywords.add(keyword);
        keyword.setCampaign(this);
    }
    
    public void removeKeyword(AdKeyword keyword) {
        keywords.remove(keyword);
        keyword.setCampaign(null);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public BigDecimal getBudget() {
        return budget;
    }
    
    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public CampaignStatus getStatus() {
        return status;
    }
    
    public void setStatus(CampaignStatus status) {
        this.status = status;
    }
    
    public List<AdKeyword> getKeywords() {
        return keywords;
    }
    
    public void setKeywords(List<AdKeyword> keywords) {
        this.keywords = keywords;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AdCampaign that = (AdCampaign) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "AdCampaign{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", budget=" + budget +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status=" + status +
                '}';
    }
}