package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.dto.PriceCalculationRequest;
import com.ozon.sellerplugin.dto.PriceCalculationResult;
import com.ozon.sellerplugin.dto.PriceUpdateRequest;
import com.ozon.sellerplugin.dto.PriceUpdateResponse;
import com.ozon.sellerplugin.model.*;
import com.ozon.sellerplugin.repository.*;
import com.ozon.sellerplugin.service.OzonApiService;
import com.ozon.sellerplugin.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PricingServiceImpl implements PricingService {
    
    private static final Logger logger = LoggerFactory.getLogger(PricingServiceImpl.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private PricingStrategyRepository pricingStrategyRepository;
    
    @Autowired
    private PriceHistoryRepository priceHistoryRepository;
    
    @Autowired
    private CompetitorPriceRepository competitorPriceRepository;
    
    @Autowired
    private OzonApiService ozonApiService;
    
    @Override
    public PriceCalculationResult calculatePrice(PriceCalculationRequest request) {
        logger.info("计算商品 {} 的建议价格", request.getProductId());
        
        PriceCalculationResult result = new PriceCalculationResult(
            request.getProductId(), 
            request.getCurrentPrice(), 
            request.getCurrentPrice(), 
            "无需调整"
        );
        
        try {
            BigDecimal suggestedPrice = calculatePriceByRule(request);
            
            // 应用价格保护机制
            suggestedPrice = applyPriceProtection(request, suggestedPrice);
            
            result.setSuggestedPrice(suggestedPrice);
            result.setWithinPriceRange(isWithinPriceRange(request, suggestedPrice));
            result.setWithinProfitMargin(isWithinProfitMargin(request, suggestedPrice));
            
            if (!request.getCurrentPrice().equals(suggestedPrice)) {
                result.setCalculationReason(generateCalculationReason(request, suggestedPrice));
            }
            
        } catch (Exception e) {
            logger.error("计算价格时发生错误: {}", e.getMessage(), e);
            result.setCalculationReason("计算失败: " + e.getMessage());
        }
        
        return result;
    }
    
    private BigDecimal calculatePriceByRule(PriceCalculationRequest request) {
        switch (request.getPricingRule()) {
            case COMPETITIVE:
                return calculateCompetitivePrice(request);
            case MARGIN_BASED:
                return calculateMarginBasedPrice(request);
            case DYNAMIC:
                return calculateDynamicPrice(request);
            case FIXED:
            default:
                return request.getCurrentPrice();
        }
    }
    
    private BigDecimal calculateCompetitivePrice(PriceCalculationRequest request) {
        if (request.getCompetitorMinPrice() != null) {
            // 比最低竞争对手价格低5%
            BigDecimal competitivePrice = request.getCompetitorMinPrice()
                .multiply(BigDecimal.valueOf(0.95))
                .setScale(2, RoundingMode.HALF_UP);
            return competitivePrice;
        }
        return request.getCurrentPrice();
    }
    
    private BigDecimal calculateMarginBasedPrice(PriceCalculationRequest request) {
        if (request.getMinProfitMargin() != null && request.getMinProfitMargin() < 1.0) {
            // 基于最低利润率计算价格 (假设成本为当前价格的70%)
            BigDecimal estimatedCost = request.getCurrentPrice().multiply(BigDecimal.valueOf(0.7));
            BigDecimal marginBasedPrice = estimatedCost.divide(
                BigDecimal.valueOf(1.0 - request.getMinProfitMargin()), 
                2, 
                RoundingMode.HALF_UP
            );
            return marginBasedPrice;
        }
        return request.getCurrentPrice();
    }
    
    private BigDecimal calculateDynamicPrice(PriceCalculationRequest request) {
        // 综合考虑竞争对手价格和利润率
        BigDecimal competitivePrice = calculateCompetitivePrice(request);
        BigDecimal marginPrice = calculateMarginBasedPrice(request);
        
        if (competitivePrice.equals(request.getCurrentPrice()) && 
            marginPrice.equals(request.getCurrentPrice())) {
            return request.getCurrentPrice();
        }
        
        // 取两者的平均值
        return competitivePrice.add(marginPrice)
            .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal applyPriceProtection(PriceCalculationRequest request, BigDecimal suggestedPrice) {
        // 确保价格在最小和最大范围内
        if (request.getMinPrice() != null && suggestedPrice.compareTo(request.getMinPrice()) < 0) {
            return request.getMinPrice();
        }
        
        if (request.getMaxPrice() != null && suggestedPrice.compareTo(request.getMaxPrice()) > 0) {
            return request.getMaxPrice();
        }
        
        return suggestedPrice;
    }
    
    private boolean isWithinPriceRange(PriceCalculationRequest request, BigDecimal price) {
        boolean withinMin = request.getMinPrice() == null || price.compareTo(request.getMinPrice()) >= 0;
        boolean withinMax = request.getMaxPrice() == null || price.compareTo(request.getMaxPrice()) <= 0;
        return withinMin && withinMax;
    }
    
    private boolean isWithinProfitMargin(PriceCalculationRequest request, BigDecimal price) {
        if (request.getMinProfitMargin() == null) {
            return true;
        }
        
        // 假设成本为当前价格的70%
        BigDecimal estimatedCost = request.getCurrentPrice().multiply(BigDecimal.valueOf(0.7));
        Double actualMargin = calculateProfitMargin(price, estimatedCost);
        
        return actualMargin >= request.getMinProfitMargin();
    }
    
    private String generateCalculationReason(PriceCalculationRequest request, BigDecimal suggestedPrice) {
        StringBuilder reason = new StringBuilder();
        
        switch (request.getPricingRule()) {
            case COMPETITIVE:
                reason.append("竞争性定价调整");
                break;
            case MARGIN_BASED:
                reason.append("基于利润率调整");
                break;
            case DYNAMIC:
                reason.append("动态定价调整");
                break;
            default:
                reason.append("价格调整");
        }
        
        if (request.getCompetitorMinPrice() != null) {
            reason.append("，参考竞争对手最低价: ").append(request.getCompetitorMinPrice());
        }
        
        return reason.toString();
    }
    
    @Override
    public PriceUpdateResponse updateProductPrice(Long productId, BigDecimal newPrice, String reason) {
        logger.info("更新商品 {} 的价格为 {}", productId, newPrice);
        
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                return new PriceUpdateResponse(false, productId.toString(), null, newPrice, "商品不存在");
            }
            
            Product product = productOpt.get();
            BigDecimal oldPrice = product.getPrice();
            
            // 验证价格范围
            if (!validatePriceRange(productId, newPrice)) {
                return new PriceUpdateResponse(false, productId.toString(), oldPrice, newPrice, "价格超出允许范围");
            }
            
            // 更新本地数据库
            product.setPrice(newPrice);
            productRepository.save(product);
            
            // 记录价格历史
            PriceHistory history = new PriceHistory(productId, oldPrice, newPrice, reason);
            priceHistoryRepository.save(history);
            
            // 调用Ozon API更新价格
            try {
                PriceUpdateResponse apiResponse = ozonApiService.updatePrice(productId.toString(), newPrice);
                
                if (apiResponse.isSuccess()) {
                    logger.info("成功更新商品 {} 的价格", productId);
                    return new PriceUpdateResponse(true, productId.toString(), oldPrice, newPrice, "价格更新成功");
                } else {
                    // API调用失败，回滚本地更改
                    product.setPrice(oldPrice);
                    productRepository.save(product);
                    return apiResponse;
                }
            } catch (Exception e) {
                logger.error("调用Ozon API更新价格失败: {}", e.getMessage(), e);
                // 回滚本地更改
                product.setPrice(oldPrice);
                productRepository.save(product);
                return new PriceUpdateResponse(false, productId.toString(), oldPrice, newPrice, "API调用失败: " + e.getMessage());
            }
            
        } catch (Exception e) {
            logger.error("更新商品价格时发生错误: {}", e.getMessage(), e);
            return new PriceUpdateResponse(false, productId.toString(), null, newPrice, "更新失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<PriceHistory> getPriceHistory(Long productId) {
        return priceHistoryRepository.findByProductIdOrderByChangedAtDesc(productId);
    }
    
    @Override
    public List<CompetitorPrice> getCompetitorPrices(Long productId) {
        return competitorPriceRepository.findLatestAvailablePricesByProductId(productId);
    }
    
    @Override
    public int scrapeCompetitorPrices(Long productId) {
        logger.info("开始抓取商品 {} 的竞争对手价格", productId);
        
        // 这里应该实现实际的价格抓取逻辑
        // 为了演示，我们创建一些模拟数据
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                return 0;
            }
            
            Product product = productOpt.get();
            
            // 模拟抓取到的竞争对手价格
            CompetitorPrice price1 = new CompetitorPrice(
                productId, 
                "竞争对手A", 
                product.getPrice().multiply(BigDecimal.valueOf(0.95)), 
                "https://competitor-a.com/product/" + productId
            );
            
            CompetitorPrice price2 = new CompetitorPrice(
                productId, 
                "竞争对手B", 
                product.getPrice().multiply(BigDecimal.valueOf(1.05)), 
                "https://competitor-b.com/product/" + productId
            );
            
            competitorPriceRepository.save(price1);
            competitorPriceRepository.save(price2);
            
            logger.info("成功抓取商品 {} 的 2 个竞争对手价格", productId);
            return 2;
            
        } catch (Exception e) {
            logger.error("抓取竞争对手价格时发生错误: {}", e.getMessage(), e);
            return 0;
        }
    }
    
    @Override
    public int autoUpdatePrices() {
        logger.info("开始自动更新价格");
        
        List<PricingStrategy> strategies = pricingStrategyRepository.findByAutoUpdateTrue();
        int updatedCount = 0;
        
        for (PricingStrategy strategy : strategies) {
            try {
                Optional<Product> productOpt = productRepository.findById(strategy.getProductId());
                if (!productOpt.isPresent()) {
                    continue;
                }
                
                Product product = productOpt.get();
                
                // 获取竞争对手价格数据
                BigDecimal minCompetitorPrice = competitorPriceRepository.findMinPriceByProductIdSince(
                    strategy.getProductId(), 
                    LocalDateTime.now().minusHours(24)
                );
                
                BigDecimal avgCompetitorPrice = competitorPriceRepository.findAvgPriceByProductIdSince(
                    strategy.getProductId(), 
                    LocalDateTime.now().minusHours(24)
                );
                
                // 构建价格计算请求
                PriceCalculationRequest request = new PriceCalculationRequest(
                    strategy.getProductId(), 
                    product.getPrice(), 
                    strategy.getRule()
                );
                request.setMinPrice(strategy.getMinPrice());
                request.setMaxPrice(strategy.getMaxPrice());
                request.setMinProfitMargin(strategy.getMinProfitMargin());
                request.setCompetitorMinPrice(minCompetitorPrice);
                request.setCompetitorAvgPrice(avgCompetitorPrice);
                
                // 计算新价格
                PriceCalculationResult result = calculatePrice(request);
                
                // 如果价格有变化，则更新
                if (result.isPriceChanged()) {
                    PriceUpdateResponse updateResponse = updateProductPrice(
                        strategy.getProductId(), 
                        result.getSuggestedPrice(), 
                        "自动定价更新: " + result.getCalculationReason()
                    );
                    
                    if (updateResponse.isSuccess()) {
                        updatedCount++;
                    }
                }
                
            } catch (Exception e) {
                logger.error("自动更新商品 {} 价格时发生错误: {}", strategy.getProductId(), e.getMessage(), e);
            }
        }
        
        logger.info("自动价格更新完成，共更新 {} 个商品", updatedCount);
        return updatedCount;
    }
    
    @Override
    public boolean validatePriceRange(Long productId, BigDecimal price) {
        Optional<PricingStrategy> strategyOpt = pricingStrategyRepository.findByProductId(productId);
        
        if (!strategyOpt.isPresent()) {
            return true; // 没有策略限制，允许任何价格
        }
        
        PricingStrategy strategy = strategyOpt.get();
        
        boolean withinMin = strategy.getMinPrice() == null || price.compareTo(strategy.getMinPrice()) >= 0;
        boolean withinMax = strategy.getMaxPrice() == null || price.compareTo(strategy.getMaxPrice()) <= 0;
        
        return withinMin && withinMax;
    }
    
    @Override
    public Double calculateProfitMargin(BigDecimal sellingPrice, BigDecimal costPrice) {
        if (sellingPrice == null || costPrice == null || sellingPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        
        BigDecimal profit = sellingPrice.subtract(costPrice);
        BigDecimal margin = profit.divide(sellingPrice, 4, RoundingMode.HALF_UP);
        
        return margin.doubleValue();
    }
}