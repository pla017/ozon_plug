package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.PriceCalculationRequest;
import com.ozon.sellerplugin.dto.PriceCalculationResult;
import com.ozon.sellerplugin.service.impl.PricingServiceImpl;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.Positive;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * **Feature: ozon-seller-plugin, Property 5: 定价策略保护机制**
 * **验证需求: 需求 3.4, 3.5**
 * 
 * 对于任何价格调整操作，新价格应该在用户设定的最低利润率范围内，
 * 且所有价格变更都应该被记录到历史表中
 */
public class PricingStrategyProtectionProperties {
    
    private PricingServiceImpl pricingService = new PricingServiceImpl();
    
    @Property
    @Report(Reporting.GENERATED)
    void priceCalculationShouldRespectPriceRange(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll @BigRange(min = "0.10", max = "0.50") Double minProfitMargin,
            @ForAll @BigRange(min = "5.00", max = "500.00") BigDecimal minPrice,
            @ForAll @BigRange(min = "20.00", max = "2000.00") BigDecimal maxPrice) {
        
        // 确保价格范围合理
        Assume.that(minPrice.compareTo(maxPrice) < 0);
        Assume.that(currentPrice.compareTo(minPrice) >= 0);
        Assume.that(currentPrice.compareTo(maxPrice) <= 0);
        
        // 创建价格计算请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, com.ozon.sellerplugin.model.PricingRule.MARGIN_BASED);
        request.setMinPrice(minPrice);
        request.setMaxPrice(maxPrice);
        request.setMinProfitMargin(minProfitMargin);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证建议价格在允许范围内 - 这是价格保护机制的核心
        assertThat(result.getSuggestedPrice()).isBetween(minPrice, maxPrice);
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void profitMarginCalculationShouldBeAccurate(
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal sellingPrice,
            @ForAll @BigRange(min = "5.00", max = "800.00") BigDecimal costPrice) {
        
        // 确保销售价格大于成本价格
        Assume.that(sellingPrice.compareTo(costPrice) > 0);
        
        // 计算利润率
        Double margin = pricingService.calculateProfitMargin(sellingPrice, costPrice);
        
        // 验证利润率计算正确
        assertThat(margin).isNotNull();
        assertThat(margin).isGreaterThan(0.0);
        assertThat(margin).isLessThan(1.0);
        
        // 手动验证计算结果
        BigDecimal profit = sellingPrice.subtract(costPrice);
        Double expectedMargin = profit.divide(sellingPrice, 4, java.math.RoundingMode.HALF_UP).doubleValue();
        
        assertThat(margin).isEqualTo(expectedMargin);
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void competitivePricingCalculationShouldBeCorrect(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll @BigRange(min = "5.00", max = "500.00") BigDecimal competitorPrice) {
        
        // 创建竞争性定价请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, com.ozon.sellerplugin.model.PricingRule.COMPETITIVE);
        request.setCompetitorMinPrice(competitorPrice);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证竞争性定价逻辑：建议价格应该比竞争对手价格低5%
        BigDecimal expectedPrice = competitorPrice.multiply(BigDecimal.valueOf(0.95)).setScale(2, java.math.RoundingMode.HALF_UP);
        assertThat(result.getSuggestedPrice()).isEqualTo(expectedPrice);
    }
}