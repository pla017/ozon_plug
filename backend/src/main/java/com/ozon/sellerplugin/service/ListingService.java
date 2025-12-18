package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.BatchProductUploadResponse;
import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import java.util.List;

/**
 * 铺货管理服务接口
 * 提供商品铺货、状态管理和进度跟踪功能
 */
public interface ListingService {
    
    /**
     * 单个商品铺货
     * @param product 商品信息
     * @return 铺货响应结果
     */
    ProductUploadResponse listProduct(Product product);
    
    /**
     * 批量商品铺货
     * @param products 商品列表
     * @return 批量铺货响应结果
     */
    BatchProductUploadResponse listProducts(List<Product> products);
    
    /**
     * 获取铺货进度
     * @param batchId 批次ID
     * @return 进度百分比 (0-100)
     */
    int getListingProgress(String batchId);
    
    /**
     * 重试失败的铺货操作
     * @param productId 商品ID
     * @return 重试结果
     */
    ProductUploadResponse retryListing(Long productId);
    
    /**
     * 格式化商品数据为Ozon API格式
     * @param product 商品信息
     * @return 格式化后的数据
     */
    Object formatProductForOzon(Product product);
}