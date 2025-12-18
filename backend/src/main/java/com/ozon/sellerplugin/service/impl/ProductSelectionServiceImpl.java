package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.ProductScrapingService;
import com.ozon.sellerplugin.service.ProductSelectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 选品推荐服务实现
 * 提供商品推荐和排序功能
 */
@Service
public class ProductSelectionServiceImpl implements ProductSelectionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductSelectionServiceImpl.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ProductScrapingService productScrapingService;
    
    @Override
    public List<Product> getRecommendedProducts(String category, Double minScore, int maxCount) {
        logger.info("获取推荐商品，类别: {}, 最低评分: {}, 最大数量: {}", category, minScore, maxCount);
        
        List<Product> products;
        
        if (category != null && !category.trim().isEmpty()) {
            // 按类别和评分筛选
            products = productRepository.findByCategoryOrderByPotentialScoreDesc(category);
        } else {
            // 获取所有商品，按评分排序
            products = productRepository.findAllByOrderByPotentialScoreDesc();
        }
        
        // 应用最低评分过滤
        if (minScore != null && minScore > 0) {
            products = products.stream()
                .filter(product -> product.getPotentialScore() != null && product.getPotentialScore() >= minScore)
                .collect(Collectors.toList());
        }
        
        // 限制返回数量
        if (products.size() > maxCount) {
            products = products.subList(0, maxCount);
        }
        
        logger.info("返回 {} 个推荐商品", products.size());
        return products;
    }
    
    @Override
    public List<Product> getProductsByCategory(String category) {
        logger.debug("获取类别商品: {}", category);
        
        if (category == null || category.trim().isEmpty()) {
            return productRepository.findAllByOrderByPotentialScoreDesc();
        }
        
        return productRepository.findByCategoryOrderByPotentialScoreDesc(category);
    }
    
    @Override
    public List<Product> getHighPotentialProducts(Double minScore) {
        logger.debug("获取高潜力商品，最低评分: {}", minScore);
        
        if (minScore == null || minScore <= 0) {
            minScore = 70.0; // 默认阈值
        }
        
        return productRepository.findHighPotentialProducts(minScore, ProductStatus.ANALYZED);
    }
    
    @Override
    public void refreshRecommendations() {
        logger.info("开始刷新商品推荐数据");
        
        try {
            // 抓取各个热门类别的商品
            String[] categories = {"电子产品", "手机配件", "家居用品", "运动用品", "电脑配件"};
            
            for (String category : categories) {
                try {
                    // 每个类别抓取10个商品
                    productScrapingService.scrapeProducts(category, 10);
                    logger.debug("完成类别 {} 的商品抓取", category);
                } catch (Exception e) {
                    logger.warn("抓取类别 {} 的商品失败: {}", category, e.getMessage());
                }
            }
            
            logger.info("商品推荐数据刷新完成");
            
        } catch (Exception e) {
            logger.error("刷新商品推荐数据失败", e);
            throw new RuntimeException("刷新推荐数据失败: " + e.getMessage(), e);
        }
    }
}