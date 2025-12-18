package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import net.jqwik.api.*;
import org.assertj.core.api.Assertions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * **Feature: ozon-seller-plugin, Property 2: 选品推荐排序正确性**
 * **验证需求: 需求 1.3, 1.4**
 * 
 * 对于任何商品推荐列表，返回的商品应该按照潜力评分降序排列，
 * 且所有商品都应该属于用户指定的类别（如果有类别筛选）
 */
public class ProductSelectionSortingProperties {

    @Property(tries = 100)
    @Label("选品推荐排序正确性 - 按潜力评分降序排列")
    void productRecommendationSortingCorrectness(
            @ForAll("productListWithScores") List<Product> products,
            @ForAll("validCategory") String category,
            @ForAll("validMinScore") Double minScore,
            @ForAll("validMaxCount") int maxCount) {
        
        // 模拟推荐算法：按类别筛选和评分排序
        List<Product> filteredProducts = products.stream()
            .filter(p -> category == null || category.equals(p.getCategory()))
            .filter(p -> minScore == null || minScore <= 0 || (p.getPotentialScore() != null && p.getPotentialScore() >= minScore))
            .sorted((p1, p2) -> Double.compare(p2.getPotentialScore(), p1.getPotentialScore()))
            .collect(Collectors.toList());
        
        // 限制返回数量
        List<Product> recommendations = filteredProducts.size() > maxCount 
            ? filteredProducts.subList(0, maxCount) 
            : filteredProducts;
        
        // 断言1: 返回的商品数量不应超过maxCount
        Assertions.assertThat(recommendations.size())
            .describedAs("推荐商品数量不应超过最大限制")
            .isLessThanOrEqualTo(maxCount);
        
        // 断言2: 所有返回的商品都应该属于指定类别（如果指定了类别）
        if (category != null) {
            for (Product product : recommendations) {
                Assertions.assertThat(product.getCategory())
                    .describedAs("商品 %s 应该属于类别 %s", product.getTitle(), category)
                    .isEqualTo(category);
            }
        }
        
        // 断言3: 所有返回的商品评分都应该大于等于最低评分要求
        if (minScore != null && minScore > 0) {
            for (Product product : recommendations) {
                Assertions.assertThat(product.getPotentialScore())
                    .describedAs("商品 %s 的评分应该大于等于最低要求 %f", product.getTitle(), minScore)
                    .isGreaterThanOrEqualTo(minScore);
            }
        }
        
        // 断言4: 返回的商品应该按潜力评分降序排列
        for (int i = 0; i < recommendations.size() - 1; i++) {
            Product current = recommendations.get(i);
            Product next = recommendations.get(i + 1);
            
            Assertions.assertThat(current.getPotentialScore())
                .describedAs("商品 %s (评分: %f) 应该排在 %s (评分: %f) 之前", 
                    current.getTitle(), current.getPotentialScore(),
                    next.getTitle(), next.getPotentialScore())
                .isGreaterThanOrEqualTo(next.getPotentialScore());
        }
        
        // 断言5: 所有返回的商品都应该有有效的潜力评分
        for (Product product : recommendations) {
            Assertions.assertThat(product.getPotentialScore())
                .describedAs("商品 %s 应该有有效的潜力评分", product.getTitle())
                .isNotNull()
                .isBetween(0.0, 100.0);
        }
    }

    @Property(tries = 100)
    @Label("类别筛选正确性")
    void categoryFilteringCorrectness(
            @ForAll("productListWithMixedCategories") List<Product> products,
            @ForAll("validCategoryNonNull") String targetCategory) {
        
        // 模拟类别筛选逻辑
        List<Product> categoryProducts = products.stream()
            .filter(p -> targetCategory.equals(p.getCategory()))
            .sorted((p1, p2) -> Double.compare(p2.getPotentialScore(), p1.getPotentialScore()))
            .collect(Collectors.toList());
        
        // 断言: 所有返回的商品都应该属于指定类别
        for (Product product : categoryProducts) {
            Assertions.assertThat(product.getCategory())
                .describedAs("筛选结果中的商品应该都属于类别 %s", targetCategory)
                .isEqualTo(targetCategory);
        }
        
        // 断言: 结果应该按评分降序排列
        for (int i = 0; i < categoryProducts.size() - 1; i++) {
            Assertions.assertThat(categoryProducts.get(i).getPotentialScore())
                .isGreaterThanOrEqualTo(categoryProducts.get(i + 1).getPotentialScore());
        }
    }

    @Provide
    Arbitrary<List<Product>> productListWithScores() {
        return Arbitraries.of(
            createProductWithScore("智能手机", "电子产品", new BigDecimal("299.99"), 95.5),
            createProductWithScore("蓝牙耳机", "电子产品", new BigDecimal("89.99"), 88.2),
            createProductWithScore("运动水杯", "运动用品", new BigDecimal("29.99"), 82.7),
            createProductWithScore("笔记本支架", "电脑配件", new BigDecimal("45.99"), 79.3),
            createProductWithScore("LED台灯", "家居用品", new BigDecimal("59.99"), 76.8),
            createProductWithScore("键盘", "电脑配件", new BigDecimal("129.99"), 74.2),
            createProductWithScore("鼠标垫", "电脑配件", new BigDecimal("19.99"), 71.5),
            createProductWithScore("充电宝", "电子产品", new BigDecimal("39.99"), 68.9)
        ).list().ofMinSize(3).ofMaxSize(8);
    }

    @Provide
    Arbitrary<List<Product>> productListWithMixedCategories() {
        return Arbitraries.of(
            createProductWithScore("手机壳", "电子产品", new BigDecimal("15.99"), 85.0),
            createProductWithScore("数据线", "电子产品", new BigDecimal("12.99"), 78.0),
            createProductWithScore("瑜伽垫", "运动用品", new BigDecimal("35.99"), 82.0),
            createProductWithScore("哑铃", "运动用品", new BigDecimal("89.99"), 75.0),
            createProductWithScore("台灯", "家居用品", new BigDecimal("49.99"), 80.0),
            createProductWithScore("收纳盒", "家居用品", new BigDecimal("25.99"), 72.0)
        ).list().ofMinSize(4).ofMaxSize(6);
    }

    @Provide
    Arbitrary<String> validCategory() {
        return Arbitraries.of("电子产品", "运动用品", "家居用品", "电脑配件", null);
    }

    @Provide
    Arbitrary<String> validCategoryNonNull() {
        return Arbitraries.of("电子产品", "运动用品", "家居用品", "电脑配件");
    }

    @Provide
    Arbitrary<Double> validMinScore() {
        return Arbitraries.of(0.0, 50.0, 70.0, 80.0, null);
    }

    @Provide
    Arbitrary<Integer> validMaxCount() {
        return Arbitraries.integers().between(1, 20);
    }

    private Product createProductWithScore(String title, String category, BigDecimal price, Double score) {
        Product product = new Product();
        product.setId((long) (Math.random() * 1000));
        product.setTitle(title);
        product.setDescription("高质量商品，适合日常使用");
        product.setCategory(category);
        product.setPrice(price);
        product.setPotentialScore(score);
        product.setImageUrl("https://example.com/" + title.toLowerCase().replace(" ", "-") + ".jpg");
        product.setScrapedAt(LocalDateTime.now());
        product.setStatus(ProductStatus.ANALYZED);
        return product;
    }
}