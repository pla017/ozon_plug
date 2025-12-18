package com.ozon.sellerplugin.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

class PricingStrategyTest {

    private PricingStrategy pricingStrategy;

    @BeforeEach
    void setUp() {
        pricingStrategy = new PricingStrategy();
    }

    @Test
    void testDefaultConstructor() {
        // 测试默认构造函数
        assertThat(pricingStrategy.getAutoUpdate()).isTrue();
        assertThat(pricingStrategy.getRule()).isEqualTo(PricingRule.COMPETITIVE);
    }

    @Test
    void testParameterizedConstructor() {
        // 测试带参数的构造函数
        PricingStrategy strategy = new PricingStrategy(
            1L, 
            new BigDecimal("10.00"), 
            new BigDecimal("50.00"), 
            0.25
        );
        
        assertThat(strategy.getProductId()).isEqualTo(1L);
        assertThat(strategy.getMinPrice()).isEqualTo(new BigDecimal("10.00"));
        assertThat(strategy.getMaxPrice()).isEqualTo(new BigDecimal("50.00"));
        assertThat(strategy.getMinProfitMargin()).isEqualTo(0.25);
        assertThat(strategy.getAutoUpdate()).isTrue();
        assertThat(strategy.getRule()).isEqualTo(PricingRule.COMPETITIVE);
    }

    @Test
    void testSettersAndGetters() {
        // 测试所有setter和getter方法
        pricingStrategy.setId(1L);
        pricingStrategy.setProductId(100L);
        pricingStrategy.setMinPrice(new BigDecimal("20.00"));
        pricingStrategy.setMaxPrice(new BigDecimal("80.00"));
        pricingStrategy.setMinProfitMargin(0.30);
        pricingStrategy.setRule(PricingRule.DYNAMIC);
        pricingStrategy.setAutoUpdate(false);

        assertThat(pricingStrategy.getId()).isEqualTo(1L);
        assertThat(pricingStrategy.getProductId()).isEqualTo(100L);
        assertThat(pricingStrategy.getMinPrice()).isEqualTo(new BigDecimal("20.00"));
        assertThat(pricingStrategy.getMaxPrice()).isEqualTo(new BigDecimal("80.00"));
        assertThat(pricingStrategy.getMinProfitMargin()).isEqualTo(0.30);
        assertThat(pricingStrategy.getRule()).isEqualTo(PricingRule.DYNAMIC);
        assertThat(pricingStrategy.getAutoUpdate()).isFalse();
    }

    @Test
    void testEqualsAndHashCode() {
        // 测试equals和hashCode方法
        PricingStrategy strategy1 = new PricingStrategy();
        PricingStrategy strategy2 = new PricingStrategy();
        
        // 没有ID时应该不相等
        assertThat(strategy1).isNotEqualTo(strategy2);
        
        // 设置相同ID后应该相等
        strategy1.setId(1L);
        strategy2.setId(1L);
        assertThat(strategy1).isEqualTo(strategy2);
        assertThat(strategy1.hashCode()).isEqualTo(strategy2.hashCode());
        
        // 不同ID应该不相等
        strategy2.setId(2L);
        assertThat(strategy1).isNotEqualTo(strategy2);
    }

    @Test
    void testToString() {
        // 测试toString方法
        pricingStrategy.setId(1L);
        pricingStrategy.setProductId(100L);
        pricingStrategy.setMinPrice(new BigDecimal("20.00"));
        pricingStrategy.setMaxPrice(new BigDecimal("80.00"));
        pricingStrategy.setMinProfitMargin(0.30);
        pricingStrategy.setRule(PricingRule.DYNAMIC);
        pricingStrategy.setAutoUpdate(false);

        String toString = pricingStrategy.toString();
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("productId=100");
        assertThat(toString).contains("minPrice=20.00");
        assertThat(toString).contains("maxPrice=80.00");
        assertThat(toString).contains("minProfitMargin=0.3");
        assertThat(toString).contains("rule=DYNAMIC");
        assertThat(toString).contains("autoUpdate=false");
    }

    @Test
    void testProfitMarginBoundaries() {
        // 测试利润率边界值
        pricingStrategy.setMinProfitMargin(0.0);
        assertThat(pricingStrategy.getMinProfitMargin()).isEqualTo(0.0);
        
        pricingStrategy.setMinProfitMargin(1.0);
        assertThat(pricingStrategy.getMinProfitMargin()).isEqualTo(1.0);
        
        pricingStrategy.setMinProfitMargin(0.5);
        assertThat(pricingStrategy.getMinProfitMargin()).isEqualTo(0.5);
    }

    @Test
    void testPriceRangeValidation() {
        // 测试价格范围设置
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("100.00");
        
        pricingStrategy.setMinPrice(minPrice);
        pricingStrategy.setMaxPrice(maxPrice);
        
        assertThat(pricingStrategy.getMinPrice()).isEqualTo(minPrice);
        assertThat(pricingStrategy.getMaxPrice()).isEqualTo(maxPrice);
        
        // 验证最小价格小于最大价格
        assertThat(pricingStrategy.getMinPrice()).isLessThan(pricingStrategy.getMaxPrice());
    }

    @Test
    void testAllPricingRules() {
        // 测试所有定价规则
        for (PricingRule rule : PricingRule.values()) {
            pricingStrategy.setRule(rule);
            assertThat(pricingStrategy.getRule()).isEqualTo(rule);
        }
    }
}