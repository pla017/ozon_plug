package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.*;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.AdCampaign;
import java.math.BigDecimal;
import java.util.List;

/**
 * Ozon平台API集成服务接口
 * 提供与Ozon平台的核心API交互功能
 */
public interface OzonApiService {
    
    /**
     * 上传商品到Ozon平台
     * @param product 商品信息
     * @return 上传响应结果
     */
    ProductUploadResponse uploadProduct(Product product);
    
    /**
     * 批量上传商品到Ozon平台
     * @param products 商品列表
     * @return 批量上传响应结果
     */
    BatchProductUploadResponse uploadProducts(List<Product> products);
    
    /**
     * 更新商品价格
     * @param productId 商品ID
     * @param price 新价格
     * @return 价格更新响应结果
     */
    PriceUpdateResponse updatePrice(String productId, BigDecimal price);
    
    /**
     * 批量更新商品价格
     * @param priceUpdates 价格更新列表
     * @return 批量价格更新响应结果
     */
    BatchPriceUpdateResponse updatePrices(List<PriceUpdateRequest> priceUpdates);
    
    /**
     * 创建广告活动
     * @param campaign 广告活动信息
     * @return 广告活动创建响应结果
     */
    AdCampaignResponse createAdCampaign(AdCampaign campaign);
    
    /**
     * 获取销售数据
     * @param dateRange 日期范围
     * @return 销售数据响应结果
     */
    SalesDataResponse getSalesData(String dateRange);
    
    /**
     * 获取广告活动效果数据
     * @param campaignId 广告活动ID
     * @return 广告效果数据响应结果
     */
    AdPerformanceResponse getAdPerformance(String campaignId);
    
    /**
     * 验证API凭证
     * @return 凭证验证结果
     */
    boolean validateCredentials();
}