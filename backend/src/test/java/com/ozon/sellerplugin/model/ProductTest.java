package com.ozon.sellerplugin.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    void testProductCreation() {
        // 测试默认构造函数
        assertThat(product.getScrapedAt()).isNotNull();
        assertThat(product.getStatus()).isEqualTo(ProductStatus.SCRAPED);
    }

    @Test
    void testProductWithParameters() {
        // 测试带参数的构造函数
        Product product = new Product("测试商品", "测试描述", new BigDecimal("99.99"), "测试类别");
        
        assertThat(product.getTitle()).isEqualTo("测试商品");
        assertThat(product.getDescription()).isEqualTo("测试描述");
        assertThat(product.getPrice()).isEqualTo(new BigDecimal("99.99"));
        assertThat(product.getCategory()).isEqualTo("测试类别");
        assertThat(product.getStatus()).isEqualTo(ProductStatus.SCRAPED);
        assertThat(product.getScrapedAt()).isNotNull();
    }

    @Test
    void testSettersAndGetters() {
        // 测试所有setter和getter方法
        LocalDateTime now = LocalDateTime.now();
        
        product.setId(1L);
        product.setTitle("智能手机");
        product.setDescription("高性能智能手机");
        product.setPrice(new BigDecimal("2999.99"));
        product.setCategory("电子产品");
        product.setImageUrl("https://example.com/phone.jpg");
        product.setPotentialScore(85.5);
        product.setScrapedAt(now);
        product.setStatus(ProductStatus.ANALYZED);

        assertThat(product.getId()).isEqualTo(1L);
        assertThat(product.getTitle()).isEqualTo("智能手机");
        assertThat(product.getDescription()).isEqualTo("高性能智能手机");
        assertThat(product.getPrice()).isEqualTo(new BigDecimal("2999.99"));
        assertThat(product.getCategory()).isEqualTo("电子产品");
        assertThat(product.getImageUrl()).isEqualTo("https://example.com/phone.jpg");
        assertThat(product.getPotentialScore()).isEqualTo(85.5);
        assertThat(product.getScrapedAt()).isEqualTo(now);
        assertThat(product.getStatus()).isEqualTo(ProductStatus.ANALYZED);
    }

    @Test
    void testEqualsAndHashCode() {
        // 测试equals和hashCode方法
        Product product1 = new Product();
        Product product2 = new Product();
        
        // 没有ID时应该不相等
        assertThat(product1).isNotEqualTo(product2);
        
        // 设置相同ID后应该相等
        product1.setId(1L);
        product2.setId(1L);
        assertThat(product1).isEqualTo(product2);
        assertThat(product1.hashCode()).isEqualTo(product2.hashCode());
        
        // 不同ID应该不相等
        product2.setId(2L);
        assertThat(product1).isNotEqualTo(product2);
    }

    @Test
    void testToString() {
        // 测试toString方法
        product.setId(1L);
        product.setTitle("测试商品");
        product.setPrice(new BigDecimal("99.99"));
        product.setCategory("测试类别");
        product.setPotentialScore(80.0);
        product.setStatus(ProductStatus.ANALYZED);

        String toString = product.toString();
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("title='测试商品'");
        assertThat(toString).contains("price=99.99");
        assertThat(toString).contains("category='测试类别'");
        assertThat(toString).contains("potentialScore=80.0");
        assertThat(toString).contains("status=ANALYZED");
    }

    @Test
    void testPotentialScoreValidation() {
        // 测试潜力评分的边界值
        product.setPotentialScore(0.0);
        assertThat(product.getPotentialScore()).isEqualTo(0.0);
        
        product.setPotentialScore(100.0);
        assertThat(product.getPotentialScore()).isEqualTo(100.0);
        
        product.setPotentialScore(50.5);
        assertThat(product.getPotentialScore()).isEqualTo(50.5);
    }

    @Test
    void testPriceValidation() {
        // 测试价格设置
        BigDecimal price = new BigDecimal("0.01");
        product.setPrice(price);
        assertThat(product.getPrice()).isEqualTo(price);
        
        BigDecimal highPrice = new BigDecimal("9999.99");
        product.setPrice(highPrice);
        assertThat(product.getPrice()).isEqualTo(highPrice);
    }
}