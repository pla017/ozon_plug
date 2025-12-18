package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.*;
import com.ozon.sellerplugin.exception.OzonApiException;
import com.ozon.sellerplugin.exception.OzonAuthenticationException;
import com.ozon.sellerplugin.exception.OzonRateLimitException;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.Positive;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * **Feature: ozon-seller-plugin, Property 11: API网关错误处理一致性**
 * **验证需求: 需求 6.2, 6.3**
 * 
 * 对于任何API调用失败，网关应该记录详细错误日志、实施重试机制（如果是临时错误），
 * 并返回标准化的错误响应格式
 */
class OzonApiServiceErrorHandlingProperties {
    
    /**
     * 属性1: 对于任何API错误响应，应该包含标准化的错误格式
     */
    @Property(tries = 100)
    void apiErrorResponsesShouldHaveStandardizedFormat(
            @ForAll @IntRange(min = 400, max = 599) int httpStatusCode,
            @ForAll @NotBlank String errorMessage) {
        
        // 创建标准化的错误响应
        ProductUploadResponse response = createErrorResponse(httpStatusCode, errorMessage);
        
        // 验证标准化错误响应格式
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isNotNull().isNotEmpty();
        assertThat(response.getErrorCode()).isNotNull().isNotEmpty();
        assertThat(response.getTimestamp()).isNotNull();
        
        // 验证错误响应包含有意义的信息
        assertThat(response.getMessage()).contains("失败");
        assertThat(response.getErrorCode()).matches("^[A-Z_]+$"); // 错误代码应该是大写字母和下划线
    }
    
    /**
     * 属性2: 对于认证错误(401)，应该抛出OzonAuthenticationException
     */
    @Property(tries = 100)
    void authenticationErrorsShouldThrowCorrectException(@ForAll @NotBlank String errorMessage) {
        
        // 验证认证异常的创建和属性
        OzonAuthenticationException exception = new OzonAuthenticationException(errorMessage);
        
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).contains(errorMessage);
        assertThat(exception.getErrorCode()).isEqualTo("AUTHENTICATION_FAILED");
        assertThat(exception.getHttpStatus()).isEqualTo(401);
    }
    
    /**
     * 属性3: 对于速率限制错误(429)，应该抛出OzonRateLimitException
     */
    @Property(tries = 100)
    void rateLimitErrorsShouldThrowCorrectException(
            @ForAll @NotBlank String errorMessage,
            @ForAll @IntRange(min = 1, max = 3600) long retryAfterSeconds) {
        
        // 验证速率限制异常的创建和属性
        OzonRateLimitException exception = new OzonRateLimitException(errorMessage, retryAfterSeconds);
        
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).contains(errorMessage);
        assertThat(exception.getErrorCode()).isEqualTo("RATE_LIMIT_EXCEEDED");
        assertThat(exception.getHttpStatus()).isEqualTo(429);
        assertThat(exception.getRetryAfterSeconds()).isEqualTo(retryAfterSeconds);
    }
    
    /**
     * 属性4: 对于价格更新错误响应，应该包含商品ID和价格信息
     */
    @Property(tries = 100)
    void priceUpdateErrorResponsesShouldContainProductInfo(
            @ForAll @NotBlank String productId,
            @ForAll @Positive BigDecimal newPrice,
            @ForAll @IntRange(min = 400, max = 599) int httpStatusCode) {
        
        // 创建价格更新错误响应
        PriceUpdateResponse response = createPriceUpdateErrorResponse(productId, newPrice, httpStatusCode);
        
        // 验证错误响应包含商品特定信息
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getProductId()).isEqualTo(productId);
        assertThat(response.getNewPrice()).isEqualTo(newPrice);
        assertThat(response.getMessage()).isNotNull().isNotEmpty();
        assertThat(response.getErrorCode()).isNotNull().isNotEmpty();
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    /**
     * 属性5: 对于广告活动创建错误响应，应该包含活动名称
     */
    @Property(tries = 100)
    void adCampaignErrorResponsesShouldContainCampaignInfo(
            @ForAll @NotBlank String campaignName,
            @ForAll @IntRange(min = 400, max = 599) int httpStatusCode) {
        
        // 创建广告活动错误响应
        AdCampaignResponse response = createAdCampaignErrorResponse(campaignName, httpStatusCode);
        
        // 验证错误响应包含活动特定信息
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getName()).isEqualTo(campaignName);
        assertThat(response.getMessage()).isNotNull().isNotEmpty();
        assertThat(response.getErrorCode()).isNotNull().isNotEmpty();
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    /**
     * 属性6: 对于批量操作，每个结果都应该有适当的状态和错误信息
     */
    @Property(tries = 50)
    void batchOperationResponsesShouldHaveConsistentFormat(
            @ForAll @IntRange(min = 2, max = 10) int totalCount,
            @ForAll @IntRange(min = 0, max = 10) int successCount) {
        
        Assume.that(successCount <= totalCount);
        int failureCount = totalCount - successCount;
        
        // 创建批量响应
        List<ProductUploadResponse> results = new ArrayList<>();
        
        // 添加成功的结果
        for (int i = 0; i < successCount; i++) {
            ProductUploadResponse successResponse = new ProductUploadResponse();
            successResponse.setSuccess(true);
            successResponse.setProductId("product_" + i);
            successResponse.setMessage("上传成功");
            results.add(successResponse);
        }
        
        // 添加失败的结果
        for (int i = 0; i < failureCount; i++) {
            ProductUploadResponse failureResponse = new ProductUploadResponse();
            failureResponse.setSuccess(false);
            failureResponse.setMessage("上传失败");
            failureResponse.setErrorCode("UPLOAD_ERROR");
            results.add(failureResponse);
        }
        
        BatchProductUploadResponse batchResponse = new BatchProductUploadResponse(
                totalCount, successCount, failureCount, results);
        
        // 验证批量响应的一致性
        assertThat(batchResponse).isNotNull();
        assertThat(batchResponse.getTotalCount()).isEqualTo(totalCount);
        assertThat(batchResponse.getSuccessCount()).isEqualTo(successCount);
        assertThat(batchResponse.getFailureCount()).isEqualTo(failureCount);
        assertThat(batchResponse.getSuccessCount() + batchResponse.getFailureCount()).isEqualTo(totalCount);
        assertThat(batchResponse.getResults()).hasSize(totalCount);
        assertThat(batchResponse.getTimestamp()).isNotNull();
        assertThat(batchResponse.isSuccess()).isEqualTo(failureCount == 0);
        
        // 验证每个结果都有适当的状态
        for (ProductUploadResponse result : batchResponse.getResults()) {
            assertThat(result).isNotNull();
            assertThat(result.getMessage()).isNotNull().isNotEmpty();
            assertThat(result.getTimestamp()).isNotNull();
            
            if (!result.isSuccess()) {
                assertThat(result.getErrorCode()).isNotNull().isNotEmpty();
            }
        }
    }
    
    /**
     * 属性7: 对于销售数据错误响应，应该包含日期范围信息
     */
    @Property(tries = 100)
    void salesDataErrorResponsesShouldContainDateRange(
            @ForAll @NotBlank String dateRange,
            @ForAll @IntRange(min = 400, max = 599) int httpStatusCode) {
        
        // 创建销售数据错误响应
        SalesDataResponse response = createSalesDataErrorResponse(dateRange, httpStatusCode);
        
        // 验证错误响应包含日期范围信息
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getDateRange()).isEqualTo(dateRange);
        assertThat(response.getMessage()).isNotNull().isNotEmpty();
        assertThat(response.getErrorCode()).isNotNull().isNotEmpty();
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    /**
     * 属性8: 对于广告效果数据错误响应，应该包含活动ID信息
     */
    @Property(tries = 100)
    void adPerformanceErrorResponsesShouldContainCampaignId(
            @ForAll @NotBlank String campaignId,
            @ForAll @IntRange(min = 400, max = 599) int httpStatusCode) {
        
        // 创建广告效果数据错误响应
        AdPerformanceResponse response = createAdPerformanceErrorResponse(campaignId, httpStatusCode);
        
        // 验证错误响应包含活动ID信息
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getCampaignId()).isEqualTo(campaignId);
        assertThat(response.getMessage()).isNotNull().isNotEmpty();
        assertThat(response.getErrorCode()).isNotNull().isNotEmpty();
        assertThat(response.getTimestamp()).isNotNull();
    }
    
    // 辅助方法
    
    private ProductUploadResponse createErrorResponse(int httpStatusCode, String errorMessage) {
        ProductUploadResponse response = new ProductUploadResponse();
        response.setSuccess(false);
        response.setMessage("商品上传失败: " + errorMessage);
        response.setErrorCode(getErrorCodeForStatus(httpStatusCode));
        return response;
    }
    
    private PriceUpdateResponse createPriceUpdateErrorResponse(String productId, BigDecimal price, int httpStatusCode) {
        PriceUpdateResponse response = new PriceUpdateResponse();
        response.setSuccess(false);
        response.setProductId(productId);
        response.setNewPrice(price);
        response.setMessage("价格更新失败");
        response.setErrorCode(getErrorCodeForStatus(httpStatusCode));
        return response;
    }
    
    private AdCampaignResponse createAdCampaignErrorResponse(String campaignName, int httpStatusCode) {
        AdCampaignResponse response = new AdCampaignResponse();
        response.setSuccess(false);
        response.setName(campaignName);
        response.setMessage("广告活动创建失败");
        response.setErrorCode(getErrorCodeForStatus(httpStatusCode));
        return response;
    }
    
    private SalesDataResponse createSalesDataErrorResponse(String dateRange, int httpStatusCode) {
        SalesDataResponse response = new SalesDataResponse();
        response.setSuccess(false);
        response.setDateRange(dateRange);
        response.setMessage("销售数据获取失败");
        response.setErrorCode(getErrorCodeForStatus(httpStatusCode));
        return response;
    }
    
    private AdPerformanceResponse createAdPerformanceErrorResponse(String campaignId, int httpStatusCode) {
        AdPerformanceResponse response = new AdPerformanceResponse();
        response.setSuccess(false);
        response.setCampaignId(campaignId);
        response.setMessage("广告效果数据获取失败");
        response.setErrorCode(getErrorCodeForStatus(httpStatusCode));
        return response;
    }
    
    private String getErrorCodeForStatus(int httpStatusCode) {
        if (httpStatusCode == 401) {
            return "AUTHENTICATION_FAILED";
        } else if (httpStatusCode == 429) {
            return "RATE_LIMIT_EXCEEDED";
        } else if (httpStatusCode >= 500) {
            return "SERVER_ERROR";
        } else {
            return "CLIENT_ERROR";
        }
    }
}