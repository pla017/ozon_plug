package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.PriceCalculationRequest;
import com.ozon.sellerplugin.dto.PriceCalculationResult;
import com.ozon.sellerplugin.model.PricingRule;
import com.ozon.sellerplugin.service.impl.PricingServiceImpl;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.Positive;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * **Feature: ozon-seller-plugin, Property 6: 定价引擎自动更新流程**
 * **验证需求: 需求 3.1, 3.2, 3.3**
 * 
 * 对于任何竞争对手价格变化，定价引擎应该根据预设策略计算新价格，
 * 通过API更新商品价格，并记录变更历史
 */
public class PricingEngineAutoUpdateProperties {
    
    private PricingServiceImpl pricingService = new PricingServiceImpl();
    
    @Provide
    Arbitrary<Double> validProfitMargins() {
        return Arbitraries.doubles()
            .between(0.10, 0.80)
            .ofScale(2);
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void competitivePricingResponseToMarketChanges(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll @BigRange(min = "5.00", max = "500.00") BigDecimal competitorPrice) {
        
        // 创建竞争性定价请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, PricingRule.COMPETITIVE);
        request.setCompetitorMinPrice(competitorPrice);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证竞争性定价逻辑：建议价格应该比竞争对手价格低5%
        BigDecimal expectedPrice = competitorPrice.multiply(BigDecimal.valueOf(0.95))
            .setScale(2, java.math.RoundingMode.HALF_UP);
        assertThat(result.getSuggestedPrice()).isEqualTo(expectedPrice);
        
        // 验证价格变化检测
        boolean shouldChange = !currentPrice.equals(expectedPrice);
        assertThat(result.isPriceChanged()).isEqualTo(shouldChange);
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void dynamicPricingBalancesCompetitionAndMargin(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll @BigRange(min = "5.00", max = "500.00") BigDecimal competitorPrice,
            @ForAll("validProfitMargins") Double minProfitMargin) {
        
        // 创建动态定价请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, PricingRule.DYNAMIC);
        request.setCompetitorMinPrice(competitorPrice);
        request.setCompetitorAvgPrice(competitorPrice);
        request.setMinProfitMargin(minProfitMargin);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证动态定价逻辑：应该是竞争价格和利润率价格的平衡
        BigDecimal competitivePrice = competitorPrice.multiply(BigDecimal.valueOf(0.95))
            .setScale(2, java.math.RoundingMode.HALF_UP);
        
        // 基于利润率的价格计算 (假设成本为当前价格的70%)
        BigDecimal estimatedCost = currentPrice.multiply(BigDecimal.valueOf(0.7));
        BigDecimal marginPrice;
        
        if (minProfitMargin < 1.0) {
            marginPrice = estimatedCost.divide(
                BigDecimal.valueOf(1.0 - minProfitMargin), 
                2, 
                java.math.RoundingMode.HALF_UP
            );
        } else {
            // 当利润率为1.0或更高时，使用当前价格
            marginPrice = currentPrice;
        }
        
        BigDecimal expectedDynamicPrice = competitivePrice.add(marginPrice)
            .divide(BigDecimal.valueOf(2), 2, java.math.RoundingMode.HALF_UP);
        
        assertThat(result.getSuggestedPrice()).isEqualTo(expectedDynamicPrice);
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void marginBasedPricingMaintainsProfitability(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll("validProfitMargins") Double minProfitMargin) {
        
        // 创建基于利润率的定价请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, PricingRule.MARGIN_BASED);
        request.setMinProfitMargin(minProfitMargin);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证利润率计算：基于估算成本和最低利润率
        BigDecimal estimatedCost = currentPrice.multiply(BigDecimal.valueOf(0.7));
        
        // 只有当利润率小于1.0时才进行计算，否则应该返回当前价格
        if (minProfitMargin < 1.0) {
            BigDecimal expectedPrice = estimatedCost.divide(
                BigDecimal.valueOf(1.0 - minProfitMargin), 
                2, 
                java.math.RoundingMode.HALF_UP
            );
            assertThat(result.getSuggestedPrice()).isEqualTo(expectedPrice);
        } else {
            // 当利润率为1.0或更高时，应该返回当前价格
            assertThat(result.getSuggestedPrice()).isEqualTo(currentPrice);
        }
        
        // 验证实际利润率符合要求 (只有当利润率小于1.0时才验证)
        if (minProfitMargin < 1.0) {
            Double actualMargin = pricingService.calculateProfitMargin(result.getSuggestedPrice(), estimatedCost);
            assertThat(actualMargin).isGreaterThanOrEqualTo(minProfitMargin - 0.001); // 允许小的舍入误差
        }
    }
    
    @Property
    @Report(Reporting.GENERATED)
    void fixedPricingMaintainsStability(
            @ForAll @Positive Long productId,
            @ForAll @BigRange(min = "10.00", max = "1000.00") BigDecimal currentPrice,
            @ForAll @BigRange(min = "5.00", max = "500.00") BigDecimal competitorPrice) {
        
        // 创建固定定价请求
        PriceCalculationRequest request = new PriceCalculationRequest(productId, currentPrice, PricingRule.FIXED);
        request.setCompetitorMinPrice(competitorPrice);
        
        // 执行价格计算
        PriceCalculationResult result = pricingService.calculatePrice(request);
        
        // 验证结果不为空
        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(productId);
        assertThat(result.getSuggestedPrice()).isNotNull();
        
        // 验证固定定价逻辑：价格应该保持不变
        assertThat(result.getSuggestedPrice()).isEqualTo(currentPrice);
        assertThat(result.isPriceChanged()).isFalse();
        assertThat(result.getCalculationReason()).isEqualTo("无需调整");
    }
}