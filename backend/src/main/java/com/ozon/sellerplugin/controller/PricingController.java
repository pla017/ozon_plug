package com.ozon.sellerplugin.controller;

import com.ozon.sellerplugin.dto.PriceCalculationRequest;
import com.ozon.sellerplugin.dto.PriceCalculationResult;
import com.ozon.sellerplugin.dto.PriceUpdateResponse;
import com.ozon.sellerplugin.model.CompetitorPrice;
import com.ozon.sellerplugin.model.PriceHistory;
import com.ozon.sellerplugin.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/pricing")
@CrossOrigin(origins = "*")
public class PricingController {
    
    private static final Logger logger = LoggerFactory.getLogger(PricingController.class);
    
    @Autowired
    private PricingService pricingService;
    
    /**
     * 计算商品建议价格
     */
    @PostMapping("/calculate")
    public ResponseEntity<PriceCalculationResult> calculatePrice(@Valid @RequestBody PriceCalculationRequest request) {
        logger.info("收到价格计算请求: {}", request);
        
        try {
            PriceCalculationResult result = pricingService.calculatePrice(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("计算价格时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 更新商品价格
     */
    @PutMapping("/update/{productId}")
    public ResponseEntity<PriceUpdateResponse> updatePrice(
            @PathVariable Long productId,
            @RequestParam BigDecimal price,
            @RequestParam(required = false, defaultValue = "手动更新") String reason) {
        
        logger.info("收到价格更新请求: 商品ID={}, 新价格={}, 原因={}", productId, price, reason);
        
        try {
            PriceUpdateResponse response = pricingService.updateProductPrice(productId, price, reason);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新价格时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取商品价格历史
     */
    @GetMapping("/history/{productId}")
    public ResponseEntity<List<PriceHistory>> getPriceHistory(@PathVariable Long productId) {
        logger.info("获取商品 {} 的价格历史", productId);
        
        try {
            List<PriceHistory> history = pricingService.getPriceHistory(productId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            logger.error("获取价格历史时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取竞争对手价格
     */
    @GetMapping("/competitors/{productId}")
    public ResponseEntity<List<CompetitorPrice>> getCompetitorPrices(@PathVariable Long productId) {
        logger.info("获取商品 {} 的竞争对手价格", productId);
        
        try {
            List<CompetitorPrice> prices = pricingService.getCompetitorPrices(productId);
            return ResponseEntity.ok(prices);
        } catch (Exception e) {
            logger.error("获取竞争对手价格时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 抓取竞争对手价格
     */
    @PostMapping("/scrape/{productId}")
    public ResponseEntity<Integer> scrapeCompetitorPrices(@PathVariable Long productId) {
        logger.info("开始抓取商品 {} 的竞争对手价格", productId);
        
        try {
            int scrapedCount = pricingService.scrapeCompetitorPrices(productId);
            return ResponseEntity.ok(scrapedCount);
        } catch (Exception e) {
            logger.error("抓取竞争对手价格时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 自动更新所有商品价格
     */
    @PostMapping("/auto-update")
    public ResponseEntity<Integer> autoUpdatePrices() {
        logger.info("开始自动更新所有商品价格");
        
        try {
            int updatedCount = pricingService.autoUpdatePrices();
            return ResponseEntity.ok(updatedCount);
        } catch (Exception e) {
            logger.error("自动更新价格时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 验证价格范围
     */
    @GetMapping("/validate/{productId}")
    public ResponseEntity<Boolean> validatePriceRange(
            @PathVariable Long productId,
            @RequestParam BigDecimal price) {
        
        logger.info("验证商品 {} 的价格 {} 是否在允许范围内", productId, price);
        
        try {
            boolean isValid = pricingService.validatePriceRange(productId, price);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("验证价格范围时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}