package com.ozon.sellerplugin.controller;

import com.ozon.sellerplugin.dto.BatchProductUploadResponse;
import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.ListingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 铺货管理控制器
 * 提供商品铺货、批量上传、进度跟踪和重试功能的API端点
 */
@RestController
@RequestMapping("/api/listing")
@CrossOrigin(origins = "*")
public class ListingController {
    
    private static final Logger logger = LoggerFactory.getLogger(ListingController.class);
    
    @Autowired
    private ListingService listingService;
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 单个商品铺货
     */
    @PostMapping("/upload/{productId}")
    public ResponseEntity<ProductUploadResponse> uploadProduct(@PathVariable Long productId) {
        logger.info("API请求: 单个商品铺货，商品ID={}", productId);
        
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                ProductUploadResponse response = new ProductUploadResponse();
                response.setSuccess(false);
                response.setMessage("商品不存在: " + productId);
                response.setErrorCode("PRODUCT_NOT_FOUND");
                return ResponseEntity.badRequest().body(response);
            }
            
            ProductUploadResponse result = listingService.listProduct(productOpt.get());
            
            if (result.isSuccess()) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            logger.error("单个商品铺货失败", e);
            
            ProductUploadResponse errorResponse = new ProductUploadResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("铺货异常: " + e.getMessage());
            errorResponse.setErrorCode("LISTING_EXCEPTION");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 批量商品铺货
     */
    @PostMapping("/batch-upload")
    public ResponseEntity<BatchProductUploadResponse> batchUploadProducts(@RequestBody List<Long> productIds) {
        logger.info("API请求: 批量商品铺货，商品数量={}", productIds.size());
        
        try {
            List<Product> products = productRepository.findAllById(productIds);
            
            if (products.isEmpty()) {
                BatchProductUploadResponse response = new BatchProductUploadResponse();
                response.setSuccess(false);
                response.setMessage("没有找到有效的商品");
                return ResponseEntity.badRequest().body(response);
            }
            
            BatchProductUploadResponse result = listingService.listProducts(products);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("批量商品铺货失败", e);
            
            BatchProductUploadResponse errorResponse = new BatchProductUploadResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("批量铺货异常: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 获取铺货进度
     */
    @GetMapping("/progress/{batchId}")
    public ResponseEntity<Map<String, Object>> getListingProgress(@PathVariable String batchId) {
        logger.info("API请求: 获取铺货进度，批次ID={}", batchId);
        
        try {
            int progress = listingService.getListingProgress(batchId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("batchId", batchId);
            response.put("progress", progress);
            response.put("status", progress == 100 ? "completed" : "in_progress");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("获取铺货进度失败", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取进度失败: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 重试失败的铺货操作
     */
    @PostMapping("/retry/{productId}")
    public ResponseEntity<ProductUploadResponse> retryListing(@PathVariable Long productId) {
        logger.info("API请求: 重试铺货，商品ID={}", productId);
        
        try {
            ProductUploadResponse result = listingService.retryListing(productId);
            
            if (result.isSuccess()) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            logger.error("重试铺货失败", e);
            
            ProductUploadResponse errorResponse = new ProductUploadResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("重试异常: " + e.getMessage());
            errorResponse.setErrorCode("RETRY_EXCEPTION");
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 格式化商品数据预览
     */
    @GetMapping("/format-preview/{productId}")
    public ResponseEntity<Map<String, Object>> formatPreview(@PathVariable Long productId) {
        logger.info("API请求: 格式化预览，商品ID={}", productId);
        
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "商品不存在: " + productId);
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Object formattedData = listingService.formatProductForOzon(productOpt.get());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("productId", productId);
            response.put("formattedData", formattedData);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("格式化预览失败", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "格式化失败: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 获取铺货统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getListingStats() {
        logger.info("API请求: 获取铺货统计信息");
        
        try {
            // 这里可以添加更复杂的统计逻辑
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalProducts", productRepository.count());
            stats.put("timestamp", java.time.LocalDateTime.now());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            logger.error("获取铺货统计失败", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取统计失败: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}