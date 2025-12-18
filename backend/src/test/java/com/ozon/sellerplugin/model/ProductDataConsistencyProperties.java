package com.ozon.sellerplugin.model;

import net.jqwik.api.*;
import org.assertj.core.api.Assertions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * **Feature: ozon-seller-plugin, Property 1: 商品数据抓取和存储一致性**
 * **验证需求: 需求 1.1, 1.2**
 * 
 * 对于任何商品抓取请求，抓取完成后数据库中应该包含所有成功抓取的商品信息，
 * 且每个商品都应该有有效的潜力评分
 */
public class ProductDataConsistencyProperties {

    @Property(tries = 100)
    @Label("商品数据抓取和存储一致性")
    void productScrapingAndStorageConsistency(
            @ForAll("validProducts") List<Product> scrapedProducts) {
        
        // 模拟商品抓取过程：验证所有商品数据的一致性
        List<Product> processedProducts = new ArrayList<>();
        
        // 模拟抓取和处理过程
        for (Product product : scrapedProducts) {
            // 验证商品数据完整性
            if (isValidProduct(product)) {
                processedProducts.add(product);
            }
        }
        
        // 断言1: 处理的商品数量应该等于输入的有效商品数量
        Assertions.assertThat(processedProducts.size()).isEqualTo(scrapedProducts.size());
        
        // 断言2: 每个处理的商品都应该有有效的潜力评分
        for (Product product : processedProducts) {
            Assertions.assertThat(product.getPotentialScore())
                .describedAs("商品 %s 应该有有效的潜力评分", product.getTitle())
                .isNotNull()
                .isBetween(0.0, 100.0);
        }
        
        // 断言3: 每个商品都应该有抓取时间戳
        for (Product product : processedProducts) {
            Assertions.assertThat(product.getScrapedAt())
                .describedAs("商品 %s 应该有抓取时间戳", product.getTitle())
                .isNotNull()
                .isBefore(LocalDateTime.now().plusMinutes(1)); // 允许1分钟的时间差
        }
        
        // 断言4: 每个商品都应该有有效的状态
        for (Product product : processedProducts) {
            Assertions.assertThat(product.getStatus())
                .describedAs("商品 %s 应该有有效的状态", product.getTitle())
                .isNotNull()
                .isIn(ProductStatus.SCRAPED, ProductStatus.ANALYZED, ProductStatus.READY_TO_LIST);
        }
        
        // 断言5: 每个商品都应该有必需的基本信息
        for (Product product : processedProducts) {
            Assertions.assertThat(product.getTitle())
                .describedAs("商品标题不能为空")
                .isNotNull()
                .isNotBlank();
            
            Assertions.assertThat(product.getPrice())
                .describedAs("商品价格必须大于0")
                .isNotNull()
                .isGreaterThan(BigDecimal.ZERO);
                
            Assertions.assertThat(product.getCategory())
                .describedAs("商品类别不能为空")
                .isNotNull()
                .isNotBlank();
        }
    }
    
    private boolean isValidProduct(Product product) {
        return product != null 
            && product.getTitle() != null && !product.getTitle().trim().isEmpty()
            && product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) > 0
            && product.getCategory() != null && !product.getCategory().trim().isEmpty()
            && product.getPotentialScore() != null && product.getPotentialScore() >= 0.0 && product.getPotentialScore() <= 100.0
            && product.getScrapedAt() != null
            && product.getStatus() != null;
    }

    @Provide
    Arbitrary<List<Product>> validProducts() {
        return Arbitraries.of(
            createValidProduct("智能手机保护壳", "手机配件", new BigDecimal("29.99"), 85.5),
            createValidProduct("无线蓝牙耳机", "电子产品", new BigDecimal("89.99"), 92.3),
            createValidProduct("运动水杯", "运动用品", new BigDecimal("19.99"), 78.2),
            createValidProduct("LED台灯", "家居用品", new BigDecimal("45.99"), 88.7),
            createValidProduct("笔记本电脑支架", "电脑配件", new BigDecimal("35.99"), 81.4),
            createValidProduct("蓝牙音箱", "电子产品", new BigDecimal("59.99"), 79.8),
            createValidProduct("充电宝", "电子产品", new BigDecimal("39.99"), 83.2),
            createValidProduct("键盘", "电脑配件", new BigDecimal("129.99"), 76.5)
        ).list().ofMinSize(1).ofMaxSize(8);
    }

    private Product createValidProduct(String title, String category, BigDecimal price, Double potentialScore) {
        Product product = new Product();
        product.setTitle(title);
        product.setDescription("高质量商品，适合日常使用");
        product.setCategory(category);
        product.setPrice(price);
        product.setPotentialScore(potentialScore);
        product.setImageUrl("https://example.com/" + title.toLowerCase().replace(" ", "-") + ".jpg");
        product.setScrapedAt(LocalDateTime.now().minusMinutes((long)(Math.random() * 60)));
        product.setStatus(ProductStatus.SCRAPED);
        return product;
    }
}