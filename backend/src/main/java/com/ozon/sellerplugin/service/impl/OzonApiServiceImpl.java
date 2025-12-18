package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.config.OzonApiConfig;
import com.ozon.sellerplugin.dto.*;
import com.ozon.sellerplugin.exception.OzonApiException;
import com.ozon.sellerplugin.exception.OzonAuthenticationException;
import com.ozon.sellerplugin.exception.OzonRateLimitException;
import com.ozon.sellerplugin.model.AdCampaign;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.service.OzonApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;

/**
 * Ozon API服务实现类
 * 提供与Ozon平台API的集成功能，包括重试机制和错误处理
 */
@Service
public class OzonApiServiceImpl implements OzonApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(OzonApiServiceImpl.class);
    
    private final WebClient webClient;
    private final OzonApiConfig config;
    private final Semaphore rateLimiter;
    
    @Autowired
    public OzonApiServiceImpl(@Qualifier("ozonWebClient") WebClient webClient, OzonApiConfig config) {
        this.webClient = webClient;
        this.config = config;
        this.rateLimiter = new Semaphore(config.getRateLimitPerSecond());
    }
    
    @Override
    public ProductUploadResponse uploadProduct(Product product) {
        logger.info("开始上传商品: {}", product.getTitle());
        
        try {
            acquireRateLimit();
            
            Map<String, Object> requestBody = buildProductUploadRequest(product);
            
            Map<String, Object> response = webClient.post()
                    .uri("/v3/product/import")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(buildRetrySpec())
                    .block();
            
            return parseProductUploadResponse(response);
            
        } catch (WebClientResponseException e) {
            logger.error("商品上传失败: {}, 状态码: {}, 响应: {}", product.getTitle(), e.getStatusCode(), e.getResponseBodyAsString());
            return handleApiError(e, ProductUploadResponse.class);
        } catch (Exception e) {
            logger.error("商品上传异常: {}", product.getTitle(), e);
            ProductUploadResponse response = new ProductUploadResponse();
            response.setSuccess(false);
            response.setMessage("上传失败: " + e.getMessage());
            response.setErrorCode("UPLOAD_ERROR");
            return response;
        } finally {
            releaseRateLimit();
        }
    }
    
    @Override
    public BatchProductUploadResponse uploadProducts(List<Product> products) {
        logger.info("开始批量上传商品，数量: {}", products.size());
        
        List<ProductUploadResponse> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        for (Product product : products) {
            ProductUploadResponse result = uploadProduct(product);
            results.add(result);
            
            if (result.isSuccess()) {
                successCount++;
            } else {
                failureCount++;
            }
            
            // 批量操作间隔，避免过快请求
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        return new BatchProductUploadResponse(products.size(), successCount, failureCount, results);
    }
    
    @Override
    public PriceUpdateResponse updatePrice(String productId, BigDecimal price) {
        logger.info("开始更新商品价格: {}, 新价格: {}", productId, price);
        
        try {
            acquireRateLimit();
            
            Map<String, Object> requestBody = buildPriceUpdateRequest(productId, price);
            
            Map<String, Object> response = webClient.post()
                    .uri("/v1/product/import/prices")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(buildRetrySpec())
                    .block();
            
            return parsePriceUpdateResponse(response, productId, price);
            
        } catch (WebClientResponseException e) {
            logger.error("价格更新失败: {}, 状态码: {}, 响应: {}", productId, e.getStatusCode(), e.getResponseBodyAsString());
            return handleApiError(e, PriceUpdateResponse.class);
        } catch (Exception e) {
            logger.error("价格更新异常: {}", productId, e);
            PriceUpdateResponse response = new PriceUpdateResponse();
            response.setSuccess(false);
            response.setProductId(productId);
            response.setNewPrice(price);
            response.setMessage("价格更新失败: " + e.getMessage());
            response.setErrorCode("PRICE_UPDATE_ERROR");
            return response;
        } finally {
            releaseRateLimit();
        }
    }
    
    @Override
    public BatchPriceUpdateResponse updatePrices(List<PriceUpdateRequest> priceUpdates) {
        logger.info("开始批量更新价格，数量: {}", priceUpdates.size());
        
        List<PriceUpdateResponse> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        for (PriceUpdateRequest request : priceUpdates) {
            PriceUpdateResponse result = updatePrice(request.getProductId(), request.getPrice());
            results.add(result);
            
            if (result.isSuccess()) {
                successCount++;
            } else {
                failureCount++;
            }
            
            // 批量操作间隔
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        return new BatchPriceUpdateResponse(priceUpdates.size(), successCount, failureCount, results);
    }
    
    @Override
    public AdCampaignResponse createAdCampaign(AdCampaign campaign) {
        logger.info("开始创建广告活动: {}", campaign.getName());
        
        try {
            acquireRateLimit();
            
            Map<String, Object> requestBody = buildAdCampaignRequest(campaign);
            
            Map<String, Object> response = webClient.post()
                    .uri("/v1/actions/campaigns")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(buildRetrySpec())
                    .block();
            
            return parseAdCampaignResponse(response, campaign);
            
        } catch (WebClientResponseException e) {
            logger.error("广告活动创建失败: {}, 状态码: {}, 响应: {}", campaign.getName(), e.getStatusCode(), e.getResponseBodyAsString());
            return handleApiError(e, AdCampaignResponse.class);
        } catch (Exception e) {
            logger.error("广告活动创建异常: {}", campaign.getName(), e);
            AdCampaignResponse response = new AdCampaignResponse();
            response.setSuccess(false);
            response.setName(campaign.getName());
            response.setMessage("广告活动创建失败: " + e.getMessage());
            response.setErrorCode("CAMPAIGN_CREATE_ERROR");
            return response;
        } finally {
            releaseRateLimit();
        }
    }
    
    @Override
    public SalesDataResponse getSalesData(String dateRange) {
        logger.info("开始获取销售数据: {}", dateRange);
        
        try {
            acquireRateLimit();
            
            Map<String, Object> requestBody = new HashMap<>();
            String[] dates = dateRange.split("_");
            requestBody.put("date_from", dates[0]);
            requestBody.put("date_to", dates[1]);
            
            Map<String, Object> response = webClient.post()
                    .uri("/v1/analytics/data")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(buildRetrySpec())
                    .block();
            
            return parseSalesDataResponse(response, dateRange);
            
        } catch (WebClientResponseException e) {
            logger.error("销售数据获取失败: {}, 状态码: {}, 响应: {}", dateRange, e.getStatusCode(), e.getResponseBodyAsString());
            return handleApiError(e, SalesDataResponse.class);
        } catch (Exception e) {
            logger.error("销售数据获取异常: {}", dateRange, e);
            SalesDataResponse response = new SalesDataResponse();
            response.setSuccess(false);
            response.setDateRange(dateRange);
            response.setMessage("销售数据获取失败: " + e.getMessage());
            response.setErrorCode("SALES_DATA_ERROR");
            return response;
        } finally {
            releaseRateLimit();
        }
    }
    
    @Override
    public AdPerformanceResponse getAdPerformance(String campaignId) {
        logger.info("开始获取广告效果数据: {}", campaignId);
        
        try {
            acquireRateLimit();
            
            Map<String, Object> response = webClient.get()
                    .uri("/v1/actions/campaigns/{campaignId}/statistics", campaignId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(buildRetrySpec())
                    .block();
            
            return parseAdPerformanceResponse(response, campaignId);
            
        } catch (WebClientResponseException e) {
            logger.error("广告效果数据获取失败: {}, 状态码: {}, 响应: {}", campaignId, e.getStatusCode(), e.getResponseBodyAsString());
            return handleApiError(e, AdPerformanceResponse.class);
        } catch (Exception e) {
            logger.error("广告效果数据获取异常: {}", campaignId, e);
            AdPerformanceResponse response = new AdPerformanceResponse();
            response.setSuccess(false);
            response.setCampaignId(campaignId);
            response.setMessage("广告效果数据获取失败: " + e.getMessage());
            response.setErrorCode("AD_PERFORMANCE_ERROR");
            return response;
        } finally {
            releaseRateLimit();
        }
    }
    
    @Override
    public boolean validateCredentials() {
        logger.info("开始验证API凭证");
        
        try {
            acquireRateLimit();
            
            webClient.get()
                    .uri("/v1/seller/info")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            logger.info("API凭证验证成功");
            return true;
            
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                logger.error("API凭证验证失败: 认证错误");
                throw new OzonAuthenticationException("API凭证无效");
            }
            logger.error("API凭证验证失败: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("API凭证验证异常", e);
            return false;
        } finally {
            releaseRateLimit();
        }
    }
    
    // 私有辅助方法
    
    private void acquireRateLimit() {
        try {
            rateLimiter.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("速率限制获取被中断", e);
        }
    }
    
    private void releaseRateLimit() {
        rateLimiter.release();
    }
    
    private Retry buildRetrySpec() {
        return Retry.backoff(config.getMaxRetries(), Duration.ofMillis(config.getRetryDelay()))
                .filter(throwable -> {
                    if (throwable instanceof WebClientResponseException) {
                        WebClientResponseException ex = (WebClientResponseException) throwable;
                        // 只对临时错误进行重试
                        return ex.getStatusCode().is5xxServerError() || 
                               ex.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS;
                    }
                    return false;
                })
                .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                    throw new OzonApiException("重试次数已用尽", retrySignal.failure());
                });
    }
    
    private Map<String, Object> buildProductUploadRequest(Product product) {
        Map<String, Object> request = new HashMap<>();
        
        Map<String, Object> item = new HashMap<>();
        item.put("name", product.getTitle());
        item.put("description", product.getDescription());
        item.put("price", product.getPrice().toString());
        item.put("category_id", product.getCategory());
        
        List<String> images = new ArrayList<>();
        if (product.getImageUrl() != null) {
            images.add(product.getImageUrl());
        }
        item.put("images", images);
        
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(item);
        request.put("items", items);
        
        return request;
    }
    
    private Map<String, Object> buildPriceUpdateRequest(String productId, BigDecimal price) {
        Map<String, Object> request = new HashMap<>();
        
        Map<String, Object> priceItem = new HashMap<>();
        priceItem.put("product_id", productId);
        priceItem.put("price", price.toString());
        
        List<Map<String, Object>> prices = new ArrayList<>();
        prices.add(priceItem);
        request.put("prices", prices);
        
        return request;
    }
    
    private Map<String, Object> buildAdCampaignRequest(AdCampaign campaign) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", campaign.getName());
        request.put("budget", campaign.getBudget().toString());
        request.put("start_date", campaign.getStartDate().toString());
        if (campaign.getEndDate() != null) {
            request.put("end_date", campaign.getEndDate().toString());
        }
        return request;
    }
    
    private ProductUploadResponse parseProductUploadResponse(Map<String, Object> response) {
        ProductUploadResponse result = new ProductUploadResponse();
        result.setSuccess(true);
        
        if (response.containsKey("result")) {
            Map<String, Object> resultData = (Map<String, Object>) response.get("result");
            if (resultData.containsKey("task_id")) {
                result.setProductId(resultData.get("task_id").toString());
            }
        }
        
        result.setMessage("商品上传成功");
        return result;
    }
    
    private PriceUpdateResponse parsePriceUpdateResponse(Map<String, Object> response, String productId, BigDecimal newPrice) {
        PriceUpdateResponse result = new PriceUpdateResponse();
        result.setSuccess(true);
        result.setProductId(productId);
        result.setNewPrice(newPrice);
        result.setMessage("价格更新成功");
        return result;
    }
    
    private AdCampaignResponse parseAdCampaignResponse(Map<String, Object> response, AdCampaign campaign) {
        AdCampaignResponse result = new AdCampaignResponse();
        result.setSuccess(true);
        result.setName(campaign.getName());
        result.setBudget(campaign.getBudget());
        
        if (response.containsKey("result")) {
            Map<String, Object> resultData = (Map<String, Object>) response.get("result");
            if (resultData.containsKey("campaign_id")) {
                result.setCampaignId(resultData.get("campaign_id").toString());
            }
        }
        
        result.setMessage("广告活动创建成功");
        return result;
    }
    
    private SalesDataResponse parseSalesDataResponse(Map<String, Object> response, String dateRange) {
        SalesDataResponse result = new SalesDataResponse();
        result.setSuccess(true);
        result.setDateRange(dateRange);
        
        if (response.containsKey("result")) {
            Map<String, Object> resultData = (Map<String, Object>) response.get("result");
            
            if (resultData.containsKey("revenue")) {
                result.setTotalRevenue(new BigDecimal(resultData.get("revenue").toString()));
            }
            if (resultData.containsKey("orders")) {
                result.setTotalOrders(Integer.valueOf(resultData.get("orders").toString()));
            }
            if (resultData.containsKey("profit")) {
                result.setTotalProfit(new BigDecimal(resultData.get("profit").toString()));
            }
        }
        
        result.setMessage("销售数据获取成功");
        return result;
    }
    
    private AdPerformanceResponse parseAdPerformanceResponse(Map<String, Object> response, String campaignId) {
        AdPerformanceResponse result = new AdPerformanceResponse();
        result.setSuccess(true);
        result.setCampaignId(campaignId);
        
        if (response.containsKey("result")) {
            Map<String, Object> resultData = (Map<String, Object>) response.get("result");
            
            Integer impressions = resultData.containsKey("impressions") ? 
                    Integer.valueOf(resultData.get("impressions").toString()) : 0;
            Integer clicks = resultData.containsKey("clicks") ? 
                    Integer.valueOf(resultData.get("clicks").toString()) : 0;
            Integer conversions = resultData.containsKey("conversions") ? 
                    Integer.valueOf(resultData.get("conversions").toString()) : 0;
            BigDecimal cost = resultData.containsKey("cost") ? 
                    new BigDecimal(resultData.get("cost").toString()) : BigDecimal.ZERO;
            BigDecimal revenue = resultData.containsKey("revenue") ? 
                    new BigDecimal(resultData.get("revenue").toString()) : BigDecimal.ZERO;
            
            // 使用构造函数自动计算衍生指标
            AdPerformanceResponse calculatedResult = new AdPerformanceResponse(
                    true, campaignId, impressions, clicks, conversions, cost, revenue);
            
            return calculatedResult;
        }
        
        result.setMessage("广告效果数据获取成功");
        return result;
    }
    
    @SuppressWarnings("unchecked")
    private <T> T handleApiError(WebClientResponseException e, Class<T> responseType) {
        String errorMessage = "API调用失败: " + e.getMessage();
        String errorCode = "API_ERROR";
        
        if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            throw new OzonAuthenticationException("API认证失败");
        } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
            long retryAfter = e.getHeaders().getFirst("Retry-After") != null ? 
                    Long.parseLong(e.getHeaders().getFirst("Retry-After")) : 60;
            throw new OzonRateLimitException("API调用频率超限", retryAfter);
        }
        
        try {
            if (responseType == ProductUploadResponse.class) {
                ProductUploadResponse response = new ProductUploadResponse();
                response.setSuccess(false);
                response.setMessage(errorMessage);
                response.setErrorCode(errorCode);
                return (T) response;
            } else if (responseType == PriceUpdateResponse.class) {
                PriceUpdateResponse response = new PriceUpdateResponse();
                response.setSuccess(false);
                response.setMessage(errorMessage);
                response.setErrorCode(errorCode);
                return (T) response;
            } else if (responseType == AdCampaignResponse.class) {
                AdCampaignResponse response = new AdCampaignResponse();
                response.setSuccess(false);
                response.setMessage(errorMessage);
                response.setErrorCode(errorCode);
                return (T) response;
            } else if (responseType == SalesDataResponse.class) {
                SalesDataResponse response = new SalesDataResponse();
                response.setSuccess(false);
                response.setMessage(errorMessage);
                response.setErrorCode(errorCode);
                return (T) response;
            } else if (responseType == AdPerformanceResponse.class) {
                AdPerformanceResponse response = new AdPerformanceResponse();
                response.setSuccess(false);
                response.setMessage(errorMessage);
                response.setErrorCode(errorCode);
                return (T) response;
            }
        } catch (Exception ex) {
            logger.error("错误处理异常", ex);
        }
        
        throw new OzonApiException(errorMessage, errorCode, e.getStatusCode().value(), e);
    }
}