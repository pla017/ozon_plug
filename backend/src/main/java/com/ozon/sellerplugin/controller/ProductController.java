package com.ozon.sellerplugin.controller;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.service.ProductScrapingService;
import com.ozon.sellerplugin.service.ProductSelectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品管理控制器
 * 提供商品抓取和选品推荐的API端点
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    
    @Autowired
    private ProductScrapingService productScrapingService;
    
    @Autowired
    private ProductSelectionService productSelectionService;
    
    /**
     * 获取选品推荐
     */
    @GetMapping("/recommendations")
    public ResponseEntity<List<Product>> getRecommendations(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") Double minScore,
            @RequestParam(defaultValue = "20") int maxCount) {
        
        logger.info("API请求: 获取推荐商品，类别={}, 最低评分={}, 最大数量={}", category, minScore, maxCount);
        
        try {
            List<Product> recommendations = productSelectionService.getRecommendedProducts(category, minScore, maxCount);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            logger.error("获取推荐商品失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 启动商品抓取
     */
    @PostMapping("/scrape")
    public ResponseEntity<Map<String, Object>> scrapeProducts(
            @RequestParam String category,
            @RequestParam(defaultValue = "50") int maxCount) {
        
        logger.info("API请求: 抓取商品，类别={}, 最大数量={}", category, maxCount);
        
        try {
            List<Product> scrapedProducts = productScrapingService.scrapeProducts(category, maxCount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "商品抓取完成");
            response.put("scrapedCount", scrapedProducts.size());
            response.put("products", scrapedProducts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("抓取商品失败", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "抓取失败: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * 根据类别获取商品
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        logger.info("API请求: 获取类别商品，类别={}", category);
        
        try {
            List<Product> products = productSelectionService.getProductsByCategory(category);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("获取类别商品失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取高潜力商品
     */
    @GetMapping("/high-potential")
    public ResponseEntity<List<Product>> getHighPotentialProducts(
            @RequestParam(defaultValue = "70.0") Double minScore) {
        
        logger.info("API请求: 获取高潜力商品，最低评分={}", minScore);
        
        try {
            List<Product> products = productSelectionService.getHighPotentialProducts(minScore);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("获取高潜力商品失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 刷新推荐数据
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshRecommendations() {
        logger.info("API请求: 刷新推荐数据");
        
        try {
            productSelectionService.refreshRecommendations();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "推荐数据刷新完成");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("刷新推荐数据失败", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "刷新失败: " + e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}