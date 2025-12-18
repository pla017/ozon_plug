package com.ozon.sellerplugin.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ad_keywords")
public class AdKeyword {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "关键词不能为空")
    @Size(max = 100, message = "关键词长度不能超过100字符")
    @Column(nullable = false, length = 100)
    private String keyword;
    
    @NotNull(message = "出价不能为空")
    @DecimalMin(value = "0.01", message = "出价必须大于0")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal bid;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KeywordStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private AdCampaign campaign;
    
    // 构造函数
    public AdKeyword() {
        this.status = KeywordStatus.ACTIVE;
    }
    
    public AdKeyword(String keyword, BigDecimal bid) {
        this();
        this.keyword = keyword;
        this.bid = bid;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getKeyword() {
        return keyword;
    }
    
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    public BigDecimal getBid() {
        return bid;
    }
    
    public void setBid(BigDecimal bid) {
        this.bid = bid;
    }
    
    public KeywordStatus getStatus() {
        return status;
    }
    
    public void setStatus(KeywordStatus status) {
        this.status = status;
    }
    
    public AdCampaign getCampaign() {
        return campaign;
    }
    
    public void setCampaign(AdCampaign campaign) {
        this.campaign = campaign;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AdKeyword adKeyword = (AdKeyword) o;
        return id != null && id.equals(adKeyword.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    @Override
    public String toString() {
        return "AdKeyword{" +
                "id=" + id +
                ", keyword='" + keyword + '\'' +
                ", bid=" + bid +
                ", status=" + status +
                '}';
    }
}