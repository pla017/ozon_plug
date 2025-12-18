package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.impl.ProductScrapingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * 商品抓取服务单元测试
 * 测试数据抓取和解析逻辑、评分算法准确性、反爬虫机制
 * 需求: 1.1, 1.2, 1.5
 */
@ExtendWith(MockitoExtension.class)
class ProductScrapingServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductScrapingServiceImpl productScrapingService;

    @BeforeEach
    void setUp() {
        productScrapingService = new ProductScrapingServiceImpl();
        ReflectionTestUtils.setField(productScrapingService, "productRepository", productRepository);
    }

    @Test
    void testScrapeProducts_Success() {
        // 准备测试数据
        String category = "电子产品";
        int maxCount = 5;
        
        // 模拟repository保存操作
        when(productRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Product> products = invocation.getArgument(0);
            // 为每个商品设置ID，模拟数据库保存
            for (int i = 0; i < products.size(); i++) {
                products.get(i).setId((long) (i + 1));
            }
            return products;
        });

        // 执行抓取
        List<Product> result = productScrapingService.scrapeProducts(category, maxCount);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.size()).isLessThanOrEqualTo(maxCount);
        
        // 验证每个商品的基本属性
        for (Product product : result) {
            assertThat(product.getTitle()).isNotNull().isNotBlank();
            assertThat(product.getCategory()).isEqualTo(category);
            assertThat(product.getPrice()).isNotNull().isGreaterThan(BigDecimal.ZERO);
            assertThat(product.getPotentialScore()).isNotNull().isBetween(0.0, 100.0);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ANALYZED);
            assertThat(product.getScrapedAt()).isNotNull();
        }

        // 验证repository调用
        verify(productRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testScrapeFromSource_GeneratesValidProducts() {
        // 测试从单个数据源抓取
        String dataSource = "marketplace_a";
        String category = "运动用品";
        int maxCount = 3;

        List<Product> result = productScrapingService.scrapeFromSource(dataSource, category, maxCount);

        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(maxCount);
        
        for (Product product : result) {
            assertThat(product.getTitle()).contains(category);
            assertThat(product.getCategory()).isEqualTo(category);
            assertThat(product.getDescription()).isNotNull().isNotBlank();
            assertThat(product.getImageUrl()).isNotNull().contains(dataSource);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.SCRAPED);
        }
    }

    @Test
    void testCalculatePotentialScore_ElectronicsCategory() {
        // 测试电子产品类别的评分算法
        Product product = new Product();
        product.setTitle("智能手机保护壳");
        product.setDescription("高质量手机保护壳，防摔防刮");
        product.setCategory("电子产品");
        product.setPrice(new BigDecimal("29.99"));

        Double score = productScrapingService.calculatePotentialScore(product);

        assertThat(score).isNotNull();
        assertThat(score).isBetween(0.0, 100.0);
        // 电子产品类别应该得到较高的基础分数
        assertThat(score).isGreaterThan(50.0);
    }

    @Test
    void testCalculatePotentialScore_OptimalPriceRange() {
        // 测试最优价格范围的评分
        Product product = new Product();
        product.setTitle("蓝牙耳机");
        product.setDescription("无线蓝牙耳机，音质清晰");
        product.setCategory("电子产品");
        product.setPrice(new BigDecimal("59.99")); // 在20-100元最优范围内

        Double score = productScrapingService.calculatePotentialScore(product);

        assertThat(score).isNotNull();
        assertThat(score).isGreaterThan(60.0); // 应该得到较高分数
    }

    @Test
    void testCalculatePotentialScore_EdgeCases() {
        // 测试边界情况
        
        // 测试null商品
        Double nullScore = productScrapingService.calculatePotentialScore(null);
        assertThat(nullScore).isEqualTo(0.0);

        // 测试缺少必要信息的商品
        Product incompleteProduct = new Product();
        Double incompleteScore = productScrapingService.calculatePotentialScore(incompleteProduct);
        assertThat(incompleteScore).isNotNull().isBetween(0.0, 100.0);

        // 测试极高价格
        Product expensiveProduct = new Product();
        expensiveProduct.setTitle("奢侈品");
        expensiveProduct.setCategory("其他");
        expensiveProduct.setPrice(new BigDecimal("9999.99"));
        expensiveProduct.setDescription("昂贵商品");
        
        Double expensiveScore = productScrapingService.calculatePotentialScore(expensiveProduct);
        assertThat(expensiveScore).isNotNull().isBetween(0.0, 100.0);
    }

    @Test
    void testCalculatePotentialScores_BatchProcessing() {
        // 测试批量评分计算
        List<Product> products = new ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            Product product = new Product();
            product.setTitle("测试商品" + i);
            product.setCategory("测试类别");
            product.setPrice(new BigDecimal("50.00"));
            product.setDescription("测试描述");
            products.add(product);
        }

        productScrapingService.calculatePotentialScores(products);

        // 验证所有商品都有评分和正确状态
        for (Product product : products) {
            assertThat(product.getPotentialScore()).isNotNull().isBetween(0.0, 100.0);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ANALYZED);
        }
    }

    @Test
    void testCalculatePotentialScores_EmptyList() {
        // 测试空列表处理
        List<Product> emptyList = new ArrayList<>();
        
        // 应该不抛出异常
        assertThatCode(() -> productScrapingService.calculatePotentialScores(emptyList))
            .doesNotThrowAnyException();
        
        // 测试null列表
        assertThatCode(() -> productScrapingService.calculatePotentialScores(null))
            .doesNotThrowAnyException();
    }

    @Test
    void testAntiCrawlerMechanism_DelayBetweenRequests() {
        // 测试反爬虫延迟机制
        String category = "家居用品";
        int maxCount = 2;
        
        when(productRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        long startTime = System.currentTimeMillis();
        productScrapingService.scrapeProducts(category, maxCount);
        long endTime = System.currentTimeMillis();
        
        // 验证执行时间包含延迟（应该至少有1秒的延迟）
        long executionTime = endTime - startTime;
        assertThat(executionTime).isGreaterThan(1000); // 至少1秒
    }

    @Test
    void testScrapeProducts_CategoryConsistency() {
        // 测试类别一致性
        String category = "电脑配件";
        int maxCount = 3;
        
        when(productRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<Product> result = productScrapingService.scrapeProducts(category, maxCount);

        // 验证所有商品都属于指定类别
        for (Product product : result) {
            assertThat(product.getCategory()).isEqualTo(category);
        }
    }

    @Test
    void testScrapeProducts_ScoreCalculation() {
        // 测试评分计算集成
        String category = "运动用品";
        int maxCount = 4;
        
        when(productRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<Product> result = productScrapingService.scrapeProducts(category, maxCount);

        // 验证所有商品都有有效的潜力评分
        for (Product product : result) {
            assertThat(product.getPotentialScore()).isNotNull();
            assertThat(product.getPotentialScore()).isBetween(0.0, 100.0);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ANALYZED);
        }
    }

    @Test
    void testTitleQualityScoring() {
        // 测试标题质量对评分的影响
        Product shortTitleProduct = new Product();
        shortTitleProduct.setTitle("短");
        shortTitleProduct.setCategory("电子产品");
        shortTitleProduct.setPrice(new BigDecimal("50.00"));
        shortTitleProduct.setDescription("测试描述");

        Product optimalTitleProduct = new Product();
        optimalTitleProduct.setTitle("高质量智能手机保护壳防摔防刮");
        optimalTitleProduct.setCategory("电子产品");
        optimalTitleProduct.setPrice(new BigDecimal("50.00"));
        optimalTitleProduct.setDescription("测试描述");

        Double shortScore = productScrapingService.calculatePotentialScore(shortTitleProduct);
        Double optimalScore = productScrapingService.calculatePotentialScore(optimalTitleProduct);

        // 最优长度的标题应该得到更高的分数
        assertThat(optimalScore).isGreaterThan(shortScore);
    }

    @Test
    void testDescriptionQualityScoring() {
        // 测试描述质量对评分的影响
        Product noDescProduct = new Product();
        noDescProduct.setTitle("测试商品");
        noDescProduct.setCategory("电子产品");
        noDescProduct.setPrice(new BigDecimal("50.00"));

        Product goodDescProduct = new Product();
        goodDescProduct.setTitle("测试商品");
        goodDescProduct.setCategory("电子产品");
        goodDescProduct.setPrice(new BigDecimal("50.00"));
        goodDescProduct.setDescription("这是一个高质量的商品，具有优秀的性能和可靠的质量保证");

        Double noDescScore = productScrapingService.calculatePotentialScore(noDescProduct);
        Double goodDescScore = productScrapingService.calculatePotentialScore(goodDescProduct);

        // 有详细描述的商品应该得到更高的分数
        assertThat(goodDescScore).isGreaterThan(noDescScore);
    }
}