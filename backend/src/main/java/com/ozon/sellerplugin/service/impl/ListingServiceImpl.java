package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.dto.BatchProductUploadResponse;
import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.ListingService;
import com.ozon.sellerplugin.service.OzonApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 铺货管理服务实现类
 * 提供商品数据格式化、批量铺货、状态管理和进度跟踪功能
 */
@Service
@Transactional
public class ListingServiceImpl implements ListingService {
    
    private static final Logger logger = LoggerFactory.getLogger(ListingServiceImpl.class);
    
    private final OzonApiService ozonApiService;
    private final ProductRepository productRepository;
    
    // 批次进度跟踪
    private final Map<String, AtomicInteger> batchProgress = new ConcurrentHashMap<>();
    private final Map<String, Integer> batchTotals = new ConcurrentHashMap<>();
    
    @Autowired
    public ListingServiceImpl(OzonApiService ozonApiService, ProductRepository productRepository) {
        this.ozonApiService = ozonApiService;
        this.productRepository = productRepository;
    }
    
    @Override
    public ProductUploadResponse listProduct(Product product) {
        logger.info("开始铺货商品: {}", product.getTitle());
        
        try {
            // 1. 验证商品状态
            if (product.getStatus() != ProductStatus.READY_TO_LIST && 
                product.getStatus() != ProductStatus.ANALYZED) {
                ProductUploadResponse response = new ProductUploadResponse();
                response.setSuccess(false);
                response.setMessage("商品状态不允许铺货: " + product.getStatus());
                response.setErrorCode("INVALID_STATUS");
                return response;
            }
            
            // 2. 格式化商品数据
            Object formattedData = formatProductForOzon(product);
            logger.debug("商品数据格式化完成: {}", product.getId());
            
            // 3. 调用Ozon API上传
            ProductUploadResponse apiResponse = ozonApiService.uploadProduct(product);
            
            // 4. 更新本地商品状态
            if (apiResponse.isSuccess()) {
                product.setStatus(ProductStatus.LISTED);
                productRepository.save(product);
                logger.info("商品铺货成功: {} -> {}", product.getTitle(), apiResponse.getProductId());
            } else {
                product.setStatus(ProductStatus.ERROR);
                productRepository.save(product);
                logger.error("商品铺货失败: {}, 错误: {}", product.getTitle(), apiResponse.getMessage());
            }
            
            return apiResponse;
            
        } catch (Exception e) {
            logger.error("商品铺货异常: {}", product.getTitle(), e);
            
            // 更新商品状态为错误
            product.setStatus(ProductStatus.ERROR);
            productRepository.save(product);
            
            ProductUploadResponse response = new ProductUploadResponse();
            response.setSuccess(false);
            response.setMessage("铺货异常: " + e.getMessage());
            response.setErrorCode("LISTING_EXCEPTION");
            return response;
        }
    }
    
    @Override
    public BatchProductUploadResponse listProducts(List<Product> products) {
        logger.info("开始批量铺货，商品数量: {}", products.size());
        
        String batchId = UUID.randomUUID().toString();
        batchProgress.put(batchId, new AtomicInteger(0));
        batchTotals.put(batchId, products.size());
        
        List<ProductUploadResponse> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        try {
            for (Product product : products) {
                ProductUploadResponse result = listProduct(product);
                results.add(result);
                
                if (result.isSuccess()) {
                    successCount++;
                } else {
                    failureCount++;
                }
                
                // 更新进度
                batchProgress.get(batchId).incrementAndGet();
                
                // 速率限制：批量操作间隔
                try {
                    Thread.sleep(200); // 200ms间隔，避免API限流
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("批量铺货被中断");
                    break;
                }
            }
            
            BatchProductUploadResponse batchResponse = new BatchProductUploadResponse(
                    products.size(), successCount, failureCount, results);
            
            if (successCount > 0 && failureCount == 0) {
                batchResponse.setMessage("批量铺货全部成功");
            } else if (successCount > 0 && failureCount > 0) {
                batchResponse.setMessage(String.format("批量铺货部分成功: 成功%d个，失败%d个", successCount, failureCount));
            } else {
                batchResponse.setMessage("批量铺货全部失败");
            }
            
            logger.info("批量铺货完成: 总数{}, 成功{}, 失败{}", products.size(), successCount, failureCount);
            return batchResponse;
            
        } finally {
            // 清理进度跟踪数据
            batchProgress.remove(batchId);
            batchTotals.remove(batchId);
        }
    }
    
    @Override
    public int getListingProgress(String batchId) {
        AtomicInteger progress = batchProgress.get(batchId);
        Integer total = batchTotals.get(batchId);
        
        if (progress == null || total == null || total == 0) {
            return 0;
        }
        
        return (int) ((progress.get() * 100.0) / total);
    }
    
    @Override
    public ProductUploadResponse retryListing(Long productId) {
        logger.info("重试铺货商品ID: {}", productId);
        
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            ProductUploadResponse response = new ProductUploadResponse();
            response.setSuccess(false);
            response.setMessage("商品不存在: " + productId);
            response.setErrorCode("PRODUCT_NOT_FOUND");
            return response;
        }
        
        Product product = productOpt.get();
        
        // 重置商品状态为准备铺货
        product.setStatus(ProductStatus.READY_TO_LIST);
        productRepository.save(product);
        
        // 执行铺货
        return listProduct(product);
    }
    
    @Override
    public Object formatProductForOzon(Product product) {
        logger.debug("格式化商品数据: {}", product.getId());
        
        Map<String, Object> formattedData = new HashMap<>();
        
        // 基本信息
        formattedData.put("name", product.getTitle());
        formattedData.put("description", product.getDescription() != null ? product.getDescription() : "");
        formattedData.put("price", product.getPrice().toString());
        formattedData.put("category_id", product.getCategory());
        
        // 图片信息
        List<String> images = new ArrayList<>();
        if (product.getImageUrl() != null && !product.getImageUrl().trim().isEmpty()) {
            images.add(product.getImageUrl());
        }
        formattedData.put("images", images);
        
        // 商品属性
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("potential_score", product.getPotentialScore() != null ? product.getPotentialScore() : 0.0);
        attributes.put("scraped_at", product.getScrapedAt().toString());
        formattedData.put("attributes", attributes);
        
        // 库存和可用性
        formattedData.put("stock", 100); // 默认库存
        formattedData.put("visible", true);
        
        logger.debug("商品数据格式化完成: {} -> {}", product.getId(), formattedData.keySet());
        return formattedData;
    }
}