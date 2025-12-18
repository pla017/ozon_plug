package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.ProductScrapingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 商品数据抓取服务实现
 * 实现多数据源抓取和反反爬虫机制
 */
@Service
public class ProductScrapingServiceImpl implements ProductScrapingService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductScrapingServiceImpl.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    // 模拟的数据源列表
    private static final List<String> DATA_SOURCES = Arrays.asList(
        "marketplace_a", "marketplace_b", "marketplace_c", "supplier_portal"
    );
    
    // 反爬虫延迟配置（毫秒）
    private static final int MIN_DELAY = 1000;  // 1秒
    private static final int MAX_DELAY = 3000;  // 3秒
    
    @Override
    public List<Product> scrapeProducts(String category, int maxCount) {
        logger.info("开始抓取商品数据，类别: {}, 最大数量: {}", category, maxCount);
        
        List<Product> allProducts = new ArrayList<>();
        int productsPerSource = Math.max(1, maxCount / DATA_SOURCES.size());
        
        for (String dataSource : DATA_SOURCES) {
            try {
                // 实施反爬虫延迟策略
                implementAntiCrawlerDelay();
                
                List<Product> sourceProducts = scrapeFromSource(dataSource, category, productsPerSource);
                allProducts.addAll(sourceProducts);
                
                if (allProducts.size() >= maxCount) {
                    break;
                }
            } catch (Exception e) {
                logger.warn("从数据源 {} 抓取商品失败: {}", dataSource, e.getMessage());
                // 继续处理其他数据源
            }
        }
        
        // 限制返回数量
        if (allProducts.size() > maxCount) {
            allProducts = allProducts.subList(0, maxCount);
        }
        
        // 计算潜力评分
        calculatePotentialScores(allProducts);
        
        // 保存到数据库
        List<Product> savedProducts = productRepository.saveAll(allProducts);
        
        logger.info("成功抓取并保存 {} 个商品", savedProducts.size());
        return savedProducts;
    }
    
    @Override
    public List<Product> scrapeFromSource(String dataSource, String category, int maxCount) {
        logger.debug("从数据源 {} 抓取商品，类别: {}, 数量: {}", dataSource, category, maxCount);
        
        List<Product> products = new ArrayList<>();
        
        // 模拟从不同数据源抓取商品数据
        for (int i = 0; i < maxCount; i++) {
            try {
                Product product = generateMockProduct(dataSource, category, i);
                products.add(product);
                
                // 随机延迟，模拟网络请求时间和反爬虫策略
                Thread.sleep(ThreadLocalRandom.current().nextInt(100, 500));
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("抓取过程被中断");
                break;
            } catch (Exception e) {
                logger.warn("抓取商品 {} 失败: {}", i, e.getMessage());
            }
        }
        
        return products;
    }
    
    @Override
    public Double calculatePotentialScore(Product product) {
        if (product == null) {
            return 0.0;
        }
        
        double score = 0.0;
        
        // 基于价格的评分 (30%)
        BigDecimal price = product.getPrice();
        if (price != null) {
            // 价格在20-100元之间得分较高
            if (price.compareTo(new BigDecimal("20")) >= 0 && price.compareTo(new BigDecimal("100")) <= 0) {
                score += 30.0;
            } else if (price.compareTo(new BigDecimal("10")) >= 0 && price.compareTo(new BigDecimal("200")) <= 0) {
                score += 20.0;
            } else {
                score += 10.0;
            }
        }
        
        // 基于类别的评分 (25%)
        String category = product.getCategory();
        if (category != null) {
            switch (category.toLowerCase()) {
                case "电子产品":
                case "手机配件":
                case "电脑配件":
                    score += 25.0;
                    break;
                case "家居用品":
                case "运动用品":
                    score += 20.0;
                    break;
                default:
                    score += 15.0;
            }
        }
        
        // 基于标题长度和质量的评分 (20%)
        String title = product.getTitle();
        if (title != null && !title.trim().isEmpty()) {
            int titleLength = title.length();
            if (titleLength >= 10 && titleLength <= 50) {
                score += 20.0;
            } else if (titleLength >= 5 && titleLength <= 80) {
                score += 15.0;
            } else {
                score += 10.0;
            }
        }
        
        // 基于描述的评分 (15%)
        String description = product.getDescription();
        if (description != null && !description.trim().isEmpty()) {
            if (description.length() >= 20) {
                score += 15.0;
            } else if (description.length() >= 10) {
                score += 10.0;
            } else {
                score += 5.0;
            }
        }
        
        // 随机市场因素评分 (10%)
        score += ThreadLocalRandom.current().nextDouble(0, 10);
        
        // 确保评分在0-100范围内
        return Math.min(100.0, Math.max(0.0, score));
    }
    
    @Override
    public void calculatePotentialScores(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        
        for (Product product : products) {
            Double score = calculatePotentialScore(product);
            product.setPotentialScore(score);
            product.setStatus(ProductStatus.ANALYZED);
        }
    }
    
    /**
     * 实施反爬虫延迟策略
     */
    private void implementAntiCrawlerDelay() {
        try {
            int delay = ThreadLocalRandom.current().nextInt(MIN_DELAY, MAX_DELAY + 1);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("延迟策略被中断");
        }
    }
    
    /**
     * 生成模拟商品数据
     */
    private Product generateMockProduct(String dataSource, String category, int index) {
        Product product = new Product();
        
        // 生成商品标题
        String[] titlePrefixes = {"高品质", "热销", "新款", "经典", "实用", "时尚", "专业"};
        String[] titleSuffixes = {"商品", "产品", "用品", "设备", "工具", "配件"};
        String titlePrefix = titlePrefixes[ThreadLocalRandom.current().nextInt(titlePrefixes.length)];
        String titleSuffix = titleSuffixes[ThreadLocalRandom.current().nextInt(titleSuffixes.length)];
        
        product.setTitle(String.format("%s%s%s_%s_%d", titlePrefix, category, titleSuffix, dataSource, index));
        
        // 生成商品描述
        product.setDescription(String.format("来自%s的优质%s，适合日常使用，性价比高", dataSource, category));
        
        // 设置类别
        product.setCategory(category);
        
        // 生成随机价格
        BigDecimal price = new BigDecimal(ThreadLocalRandom.current().nextDouble(10.0, 200.0))
            .setScale(2, BigDecimal.ROUND_HALF_UP);
        product.setPrice(price);
        
        // 生成图片URL
        product.setImageUrl(String.format("https://%s.com/images/%s_%d.jpg", 
            dataSource, category.toLowerCase(), index));
        
        // 设置抓取时间
        product.setScrapedAt(LocalDateTime.now());
        
        // 设置初始状态
        product.setStatus(ProductStatus.SCRAPED);
        
        return product;
    }
}