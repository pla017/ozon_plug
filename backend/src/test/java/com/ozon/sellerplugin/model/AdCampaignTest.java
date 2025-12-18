package com.ozon.sellerplugin.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

class AdCampaignTest {

    private AdCampaign adCampaign;

    @BeforeEach
    void setUp() {
        adCampaign = new AdCampaign();
    }

    @Test
    void testDefaultConstructor() {
        // 测试默认构造函数
        assertThat(adCampaign.getStatus()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(adCampaign.getKeywords()).isNotNull().isEmpty();
    }

    @Test
    void testParameterizedConstructor() {
        // 测试带参数的构造函数
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        AdCampaign campaign = new AdCampaign("春季促销", new BigDecimal("1000.00"), startDate);
        
        assertThat(campaign.getName()).isEqualTo("春季促销");
        assertThat(campaign.getBudget()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(campaign.getStartDate()).isEqualTo(startDate);
        assertThat(campaign.getStatus()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(campaign.getKeywords()).isNotNull().isEmpty();
    }

    @Test
    void testSettersAndGetters() {
        // 测试所有setter和getter方法
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);
        
        adCampaign.setId(1L);
        adCampaign.setName("测试活动");
        adCampaign.setBudget(new BigDecimal("500.00"));
        adCampaign.setStartDate(startDate);
        adCampaign.setEndDate(endDate);
        adCampaign.setStatus(CampaignStatus.ACTIVE);

        assertThat(adCampaign.getId()).isEqualTo(1L);
        assertThat(adCampaign.getName()).isEqualTo("测试活动");
        assertThat(adCampaign.getBudget()).isEqualTo(new BigDecimal("500.00"));
        assertThat(adCampaign.getStartDate()).isEqualTo(startDate);
        assertThat(adCampaign.getEndDate()).isEqualTo(endDate);
        assertThat(adCampaign.getStatus()).isEqualTo(CampaignStatus.ACTIVE);
    }

    @Test
    void testAddKeyword() {
        // 测试添加关键词
        AdKeyword keyword = new AdKeyword("测试关键词", new BigDecimal("2.50"));
        
        adCampaign.addKeyword(keyword);
        
        assertThat(adCampaign.getKeywords()).hasSize(1);
        assertThat(adCampaign.getKeywords()).contains(keyword);
        assertThat(keyword.getCampaign()).isEqualTo(adCampaign);
    }

    @Test
    void testRemoveKeyword() {
        // 测试移除关键词
        AdKeyword keyword = new AdKeyword("测试关键词", new BigDecimal("2.50"));
        
        adCampaign.addKeyword(keyword);
        assertThat(adCampaign.getKeywords()).hasSize(1);
        
        adCampaign.removeKeyword(keyword);
        assertThat(adCampaign.getKeywords()).isEmpty();
        assertThat(keyword.getCampaign()).isNull();
    }

    @Test
    void testMultipleKeywords() {
        // 测试多个关键词
        AdKeyword keyword1 = new AdKeyword("关键词1", new BigDecimal("2.50"));
        AdKeyword keyword2 = new AdKeyword("关键词2", new BigDecimal("3.00"));
        AdKeyword keyword3 = new AdKeyword("关键词3", new BigDecimal("1.80"));
        
        adCampaign.addKeyword(keyword1);
        adCampaign.addKeyword(keyword2);
        adCampaign.addKeyword(keyword3);
        
        assertThat(adCampaign.getKeywords()).hasSize(3);
        assertThat(adCampaign.getKeywords()).containsExactly(keyword1, keyword2, keyword3);
    }

    @Test
    void testEqualsAndHashCode() {
        // 测试equals和hashCode方法
        AdCampaign campaign1 = new AdCampaign();
        AdCampaign campaign2 = new AdCampaign();
        
        // 没有ID时应该不相等
        assertThat(campaign1).isNotEqualTo(campaign2);
        
        // 设置相同ID后应该相等
        campaign1.setId(1L);
        campaign2.setId(1L);
        assertThat(campaign1).isEqualTo(campaign2);
        assertThat(campaign1.hashCode()).isEqualTo(campaign2.hashCode());
        
        // 不同ID应该不相等
        campaign2.setId(2L);
        assertThat(campaign1).isNotEqualTo(campaign2);
    }

    @Test
    void testToString() {
        // 测试toString方法
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);
        
        adCampaign.setId(1L);
        adCampaign.setName("测试活动");
        adCampaign.setBudget(new BigDecimal("500.00"));
        adCampaign.setStartDate(startDate);
        adCampaign.setEndDate(endDate);
        adCampaign.setStatus(CampaignStatus.ACTIVE);

        String toString = adCampaign.toString();
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("name='测试活动'");
        assertThat(toString).contains("budget=500.00");
        assertThat(toString).contains("startDate=2024-03-01");
        assertThat(toString).contains("endDate=2024-03-31");
        assertThat(toString).contains("status=ACTIVE");
    }

    @Test
    void testAllCampaignStatuses() {
        // 测试所有活动状态
        for (CampaignStatus status : CampaignStatus.values()) {
            adCampaign.setStatus(status);
            assertThat(adCampaign.getStatus()).isEqualTo(status);
        }
    }

    @Test
    void testDateValidation() {
        // 测试日期设置
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);
        
        adCampaign.setStartDate(startDate);
        adCampaign.setEndDate(endDate);
        
        assertThat(adCampaign.getStartDate()).isEqualTo(startDate);
        assertThat(adCampaign.getEndDate()).isEqualTo(endDate);
        
        // 验证开始日期在结束日期之前
        assertThat(adCampaign.getStartDate()).isBefore(adCampaign.getEndDate());
    }

    @Test
    void testBudgetValidation() {
        // 测试预算设置
        BigDecimal budget = new BigDecimal("1000.00");
        adCampaign.setBudget(budget);
        assertThat(adCampaign.getBudget()).isEqualTo(budget);
        
        BigDecimal minBudget = new BigDecimal("1.00");
        adCampaign.setBudget(minBudget);
        assertThat(adCampaign.getBudget()).isEqualTo(minBudget);
    }
}