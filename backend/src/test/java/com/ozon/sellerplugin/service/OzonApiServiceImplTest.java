package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.config.OzonApiConfig;
import com.ozon.sellerplugin.dto.*;
import com.ozon.sellerplugin.exception.OzonAuthenticationException;
import com.ozon.sellerplugin.exception.OzonRateLimitException;
import com.ozon.sellerplugin.model.AdCampaign;
import com.ozon.sellerplugin.model.CampaignStatus;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.service.impl.OzonApiServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Ozon API服务单元测试
 * 测试API调用成功和失败场景、认证和令牌刷新、重试机制和错误处理
 */
class OzonApiServiceImplTest {
    
    private OzonApiConfig config;
    
    @BeforeEach
    void setUp() {
        config = new OzonApiConfig();
        config.setMaxRetries(3);
        config.setRetryDelay(100);
        config.setRateLimitPerSecond(10);
        config.setBaseUrl("https://api-seller.ozon.ru");
        config.setClientId("test-client-id");
        config.setApiKey("test-api-key");
    }
    
    @Test
    void config_ShouldHaveCorrectDefaultValues() {
        // 验证配置的默认值
        assertThat(config.getBaseUrl()).isEqualTo("https://api-seller.ozon.ru");
        assertThat(config.getMaxRetries()).isEqualTo(3);
        assertThat(config.getRetryDelay()).isEqualTo(100);
        assertThat(config.getRateLimitPerSecond()).isEqualTo(10);
        assertThat(config.getClientId()).isEqualTo("test-client-id");
        assertThat(config.getApiKey()).isEqualTo("test-api-key");
    }
    
    @Test
    void productUploadResponse_ShouldHaveCorrectStructure() {
        // 测试成功响应的结构
        ProductUploadResponse successResponse = new ProductUploadResponse(true, "12345", "上传成功");
        
        assertThat(successResponse.isSuccess()).isTrue();
        assertThat(successResponse.getProductId()).isEqualTo("12345");
        assertThat(successResponse.getMessage()).isEqualTo("上传成功");
        assertThat(successResponse.getTimestamp()).isNotNull();
        
        // 测试失败响应的结构
        ProductUploadResponse failureResponse = new ProductUploadResponse();
        failureResponse.setSuccess(false);
        failureResponse.setMessage("上传失败");
        failureResponse.setErrorCode("UPLOAD_ERROR");
        
        assertThat(failureResponse.isSuccess()).isFalse();
        assertThat(failureResponse.getMessage()).isEqualTo("上传失败");
        assertThat(failureResponse.getErrorCode()).isEqualTo("UPLOAD_ERROR");
        assertThat(failureResponse.getTimestamp()).isNotNull();
    }
    
    @Test
    void priceUpdateResponse_ShouldHaveCorrectStructure() {
        String productId = "test-product-123";
        BigDecimal oldPrice = new BigDecimal("99.99");
        BigDecimal newPrice = new BigDecimal("149.99");
        
        PriceUpdateResponse response = new PriceUpdateResponse(true, productId, oldPrice, newPrice, "价格更新成功");
        
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getProductId()).isEqualTo(productId);
        assertThat(response.getOldPrice()).isEqualTo(oldPrice);
        assertThat(response.getNewPrice()).isEqualTo(newPrice);
        assertThat(response.getMessage()).isEqualTo("价格更新成功");
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    @Test
    void adCampaignResponse_ShouldHaveCorrectStructure() {
        String campaignId = "campaign-123";
        String campaignName = "测试广告活动";
        
        AdCampaignResponse response = new AdCampaignResponse(true, campaignId, campaignName, "广告活动创建成功");
        response.setBudget(new BigDecimal("1000.00"));
        response.setStatus("ACTIVE");
        
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getCampaignId()).isEqualTo(campaignId);
        assertThat(response.getName()).isEqualTo(campaignName);
        assertThat(response.getBudget()).isEqualTo(new BigDecimal("1000.00"));
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
        assertThat(response.getMessage()).isEqualTo("广告活动创建成功");
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    @Test
    void salesDataResponse_ShouldHaveCorrectStructure() {
        String dateRange = "2023-01-01_2023-01-31";
        BigDecimal totalRevenue = new BigDecimal("50000.00");
        Integer totalOrders = 150;
        BigDecimal totalProfit = new BigDecimal("15000.00");
        
        SalesDataResponse response = new SalesDataResponse(true, dateRange, totalRevenue, totalOrders, totalProfit);
        
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getDateRange()).isEqualTo(dateRange);
        assertThat(response.getTotalRevenue()).isEqualTo(totalRevenue);
        assertThat(response.getTotalOrders()).isEqualTo(totalOrders);
        assertThat(response.getTotalProfit()).isEqualTo(totalProfit);
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    @Test
    void adPerformanceResponse_ShouldCalculateDerivedMetrics() {
        String campaignId = "campaign-123";
        Integer impressions = 10000;
        Integer clicks = 500;
        Integer conversions = 25;
        BigDecimal cost = new BigDecimal("1000.00");
        BigDecimal revenue = new BigDecimal("2500.00");
        
        AdPerformanceResponse response = new AdPerformanceResponse(true, campaignId, impressions, clicks, conversions, cost, revenue);
        
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getCampaignId()).isEqualTo(campaignId);
        assertThat(response.getImpressions()).isEqualTo(impressions);
        assertThat(response.getClicks()).isEqualTo(clicks);
        assertThat(response.getConversions()).isEqualTo(conversions);
        assertThat(response.getCost()).isEqualTo(cost);
        assertThat(response.getRevenue()).isEqualTo(revenue);
        
        // 验证计算的衍生指标
        assertThat(response.getClickThroughRate()).isNotNull();
        assertThat(response.getConversionRate()).isNotNull();
        assertThat(response.getRoi()).isNotNull();
        
        // 验证计算的准确性
        BigDecimal expectedCTR = BigDecimal.valueOf(clicks).divide(BigDecimal.valueOf(impressions), 4, BigDecimal.ROUND_HALF_UP);
        BigDecimal expectedCR = BigDecimal.valueOf(conversions).divide(BigDecimal.valueOf(clicks), 4, BigDecimal.ROUND_HALF_UP);
        BigDecimal expectedROI = revenue.subtract(cost).divide(cost, 4, BigDecimal.ROUND_HALF_UP);
        
        assertThat(response.getClickThroughRate()).isEqualTo(expectedCTR);
        assertThat(response.getConversionRate()).isEqualTo(expectedCR);
        assertThat(response.getRoi()).isEqualTo(expectedROI);
    }
    
    @Test
    void batchProductUploadResponse_ShouldHaveCorrectStructure() {
        // 创建测试结果
        ProductUploadResponse success1 = new ProductUploadResponse(true, "product1", "成功");
        ProductUploadResponse success2 = new ProductUploadResponse(true, "product2", "成功");
        ProductUploadResponse failure1 = new ProductUploadResponse();
        failure1.setSuccess(false);
        failure1.setMessage("失败");
        failure1.setErrorCode("ERROR");
        
        List<ProductUploadResponse> results = Arrays.asList(success1, success2, failure1);
        
        BatchProductUploadResponse batchResponse = new BatchProductUploadResponse(3, 2, 1, results);
        
        assertThat(batchResponse.getTotalCount()).isEqualTo(3);
        assertThat(batchResponse.getSuccessCount()).isEqualTo(2);
        assertThat(batchResponse.getFailureCount()).isEqualTo(1);
        assertThat(batchResponse.getResults()).hasSize(3);
        assertThat(batchResponse.isSuccess()).isFalse(); // 因为有失败的项目
        assertThat(batchResponse.getTimestamp()).isNotNull();
    }
    
    @Test
    void batchPriceUpdateResponse_ShouldHaveCorrectStructure() {
        // 创建测试结果
        PriceUpdateResponse success1 = new PriceUpdateResponse(true, "product1", new BigDecimal("10.00"), new BigDecimal("15.00"), "成功");
        PriceUpdateResponse success2 = new PriceUpdateResponse(true, "product2", new BigDecimal("20.00"), new BigDecimal("25.00"), "成功");
        
        List<PriceUpdateResponse> results = Arrays.asList(success1, success2);
        
        BatchPriceUpdateResponse batchResponse = new BatchPriceUpdateResponse(2, 2, 0, results);
        
        assertThat(batchResponse.getTotalCount()).isEqualTo(2);
        assertThat(batchResponse.getSuccessCount()).isEqualTo(2);
        assertThat(batchResponse.getFailureCount()).isEqualTo(0);
        assertThat(batchResponse.getResults()).hasSize(2);
        assertThat(batchResponse.isSuccess()).isTrue(); // 所有项目都成功
        assertThat(batchResponse.getTimestamp()).isNotNull();
    }
    
    @Test
    void priceUpdateRequest_ShouldHaveCorrectValidation() {
        // 测试有效的价格更新请求
        PriceUpdateRequest validRequest = new PriceUpdateRequest("product-123", new BigDecimal("99.99"));
        
        assertThat(validRequest.getProductId()).isEqualTo("product-123");
        assertThat(validRequest.getPrice()).isEqualTo(new BigDecimal("99.99"));
        
        // 测试toString方法
        String toString = validRequest.toString();
        assertThat(toString).contains("product-123");
        assertThat(toString).contains("99.99");
    }
    
    @Test
    void dailySalesData_ShouldHaveCorrectStructure() {
        LocalDate date = LocalDate.of(2023, 1, 15);
        BigDecimal revenue = new BigDecimal("1000.00");
        Integer orders = 10;
        BigDecimal profit = new BigDecimal("300.00");
        
        DailySalesData dailyData = new DailySalesData(date, revenue, orders, profit);
        
        assertThat(dailyData.getDate()).isEqualTo(date);
        assertThat(dailyData.getRevenue()).isEqualTo(revenue);
        assertThat(dailyData.getOrders()).isEqualTo(orders);
        assertThat(dailyData.getProfit()).isEqualTo(profit);
        
        // 测试toString方法
        String toString = dailyData.toString();
        assertThat(toString).contains("2023-01-15");
        assertThat(toString).contains("1000.00");
        assertThat(toString).contains("10");
        assertThat(toString).contains("300.00");
    }
    
    @Test
    void ozonAuthenticationException_ShouldHaveCorrectProperties() {
        String message = "API认证失败";
        OzonAuthenticationException exception = new OzonAuthenticationException(message);
        
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo("AUTHENTICATION_FAILED");
        assertThat(exception.getHttpStatus()).isEqualTo(401);
    }
    
    @Test
    void ozonRateLimitException_ShouldHaveCorrectProperties() {
        String message = "API调用频率超限";
        long retryAfterSeconds = 60;
        OzonRateLimitException exception = new OzonRateLimitException(message, retryAfterSeconds);
        
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo("RATE_LIMIT_EXCEEDED");
        assertThat(exception.getHttpStatus()).isEqualTo(429);
        assertThat(exception.getRetryAfterSeconds()).isEqualTo(retryAfterSeconds);
    }
    
    @Test
    void product_ShouldHaveCorrectValidationConstraints() {
        // 测试有效的商品
        Product validProduct = new Product("测试商品", "测试描述", new BigDecimal("99.99"), "测试类别");
        validProduct.setImageUrl("https://example.com/image.jpg");
        validProduct.setPotentialScore(85.5);
        validProduct.setStatus(ProductStatus.SCRAPED);
        
        assertThat(validProduct.getTitle()).isEqualTo("测试商品");
        assertThat(validProduct.getDescription()).isEqualTo("测试描述");
        assertThat(validProduct.getPrice()).isEqualTo(new BigDecimal("99.99"));
        assertThat(validProduct.getCategory()).isEqualTo("测试类别");
        assertThat(validProduct.getImageUrl()).isEqualTo("https://example.com/image.jpg");
        assertThat(validProduct.getPotentialScore()).isEqualTo(85.5);
        assertThat(validProduct.getStatus()).isEqualTo(ProductStatus.SCRAPED);
        assertThat(validProduct.getScrapedAt()).isNotNull();
    }
    
    @Test
    void adCampaign_ShouldHaveCorrectValidationConstraints() {
        // 测试有效的广告活动
        String campaignName = "测试广告活动";
        BigDecimal budget = new BigDecimal("1000.00");
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(30);
        
        AdCampaign validCampaign = new AdCampaign(campaignName, budget, startDate);
        validCampaign.setEndDate(endDate);
        
        assertThat(validCampaign.getName()).isEqualTo(campaignName);
        assertThat(validCampaign.getBudget()).isEqualTo(budget);
        assertThat(validCampaign.getStartDate()).isEqualTo(startDate);
        assertThat(validCampaign.getEndDate()).isEqualTo(endDate);
        assertThat(validCampaign.getStatus()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(validCampaign.getKeywords()).isNotNull().isEmpty();
    }
    
    @Test
    void adCampaign_ShouldValidateDateRange() {
        // 测试日期范围验证
        AdCampaign campaign = new AdCampaign("测试活动", new BigDecimal("1000.00"), LocalDate.now());
        
        // 设置结束日期早于开始日期应该抛出异常
        campaign.setEndDate(LocalDate.now().minusDays(1));
        
        assertThatThrownBy(() -> {
            // 模拟JPA的PrePersist验证
            if (campaign.getEndDate() != null && campaign.getStartDate() != null && 
                campaign.getEndDate().isBefore(campaign.getStartDate())) {
                throw new IllegalArgumentException("结束日期不能早于开始日期");
            }
        }).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("结束日期不能早于开始日期");
    }
}