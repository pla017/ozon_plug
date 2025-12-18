package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private Product product1;
    private Product product2;
    private Product product3;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        product1 = new Product("智能手机", "高性能智能手机", new BigDecimal("2999.99"), "电子产品");
        product1.setPotentialScore(85.5);
        product1.setStatus(ProductStatus.ANALYZED);
        
        product2 = new Product("蓝牙耳机", "无线蓝牙耳机", new BigDecimal("199.99"), "电子产品");
        product2.setPotentialScore(92.3);
        product2.setStatus(ProductStatus.READY_TO_LIST);
        
        product3 = new Product("运动水杯", "不锈钢保温杯", new BigDecimal("39.99"), "运动用品");
        product3.setPotentialScore(78.2);
        product3.setStatus(ProductStatus.SCRAPED);

        entityManager.persistAndFlush(product1);
        entityManager.persistAndFlush(product2);
        entityManager.persistAndFlush(product3);
    }

    @Test
    void testFindByStatus() {
        // 测试根据状态查找商品
        List<Product> analyzedProducts = productRepository.findByStatus(ProductStatus.ANALYZED);
        assertThat(analyzedProducts).hasSize(1);
        assertThat(analyzedProducts.get(0).getTitle()).isEqualTo("智能手机");

        List<Product> readyProducts = productRepository.findByStatus(ProductStatus.READY_TO_LIST);
        assertThat(readyProducts).hasSize(1);
        assertThat(readyProducts.get(0).getTitle()).isEqualTo("蓝牙耳机");
    }

    @Test
    void testFindByCategory() {
        // 测试根据类别查找商品
        List<Product> electronicProducts = productRepository.findByCategory("电子产品");
        assertThat(electronicProducts).hasSize(2);
        
        List<Product> sportsProducts = productRepository.findByCategory("运动用品");
        assertThat(sportsProducts).hasSize(1);
        assertThat(sportsProducts.get(0).getTitle()).isEqualTo("运动水杯");
    }

    @Test
    void testFindByCategoryAndStatus() {
        // 测试根据类别和状态查找商品
        List<Product> electronicAnalyzed = productRepository.findByCategoryAndStatus("电子产品", ProductStatus.ANALYZED);
        assertThat(electronicAnalyzed).hasSize(1);
        assertThat(electronicAnalyzed.get(0).getTitle()).isEqualTo("智能手机");

        List<Product> electronicReady = productRepository.findByCategoryAndStatus("电子产品", ProductStatus.READY_TO_LIST);
        assertThat(electronicReady).hasSize(1);
        assertThat(electronicReady.get(0).getTitle()).isEqualTo("蓝牙耳机");
    }

    @Test
    void testFindByPotentialScoreBetween() {
        // 测试根据潜力评分范围查找商品
        List<Product> highScoreProducts = productRepository.findByPotentialScoreBetween(80.0, 100.0);
        assertThat(highScoreProducts).hasSize(2); // 智能手机(85.5) 和 蓝牙耳机(92.3)

        List<Product> mediumScoreProducts = productRepository.findByPotentialScoreBetween(70.0, 85.0);
        assertThat(mediumScoreProducts).hasSize(1); // 运动水杯(78.2)
    }

    @Test
    void testFindByPriceBetween() {
        // 测试根据价格范围查找商品
        List<Product> expensiveProducts = productRepository.findByPriceBetween(
            new BigDecimal("1000.00"), new BigDecimal("5000.00"));
        assertThat(expensiveProducts).hasSize(1);
        assertThat(expensiveProducts.get(0).getTitle()).isEqualTo("智能手机");

        List<Product> affordableProducts = productRepository.findByPriceBetween(
            new BigDecimal("0.00"), new BigDecimal("200.00"));
        assertThat(affordableProducts).hasSize(2); // 蓝牙耳机 和 运动水杯
    }

    @Test
    void testFindAllByOrderByPotentialScoreDesc() {
        // 测试按潜力评分降序排列
        List<Product> sortedProducts = productRepository.findAllByOrderByPotentialScoreDesc();
        assertThat(sortedProducts).hasSize(3);
        assertThat(sortedProducts.get(0).getTitle()).isEqualTo("蓝牙耳机"); // 92.3
        assertThat(sortedProducts.get(1).getTitle()).isEqualTo("智能手机"); // 85.5
        assertThat(sortedProducts.get(2).getTitle()).isEqualTo("运动水杯"); // 78.2
    }

    @Test
    void testFindByCategoryOrderByPotentialScoreDesc() {
        // 测试根据类别按潜力评分降序排列
        List<Product> electronicSorted = productRepository.findByCategoryOrderByPotentialScoreDesc("电子产品");
        assertThat(electronicSorted).hasSize(2);
        assertThat(electronicSorted.get(0).getTitle()).isEqualTo("蓝牙耳机"); // 92.3
        assertThat(electronicSorted.get(1).getTitle()).isEqualTo("智能手机"); // 85.5
    }

    @Test
    void testFindByScrapedAtAfter() {
        // 测试查找指定时间后抓取的商品
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Product> recentProducts = productRepository.findByScrapedAtAfter(oneHourAgo);
        assertThat(recentProducts).hasSize(3); // 所有商品都是最近创建的
    }

    @Test
    void testFindByTitleContainingIgnoreCase() {
        // 测试根据标题模糊查询
        List<Product> phoneProducts = productRepository.findByTitleContainingIgnoreCase("手机");
        assertThat(phoneProducts).hasSize(1);
        assertThat(phoneProducts.get(0).getTitle()).isEqualTo("智能手机");

        List<Product> bluetoothProducts = productRepository.findByTitleContainingIgnoreCase("蓝牙");
        assertThat(bluetoothProducts).hasSize(1);
        assertThat(bluetoothProducts.get(0).getTitle()).isEqualTo("蓝牙耳机");
    }

    @Test
    void testFindHighPotentialProducts() {
        // 测试查找高潜力商品
        List<Product> highPotentialProducts = productRepository.findHighPotentialProducts(80.0, ProductStatus.ANALYZED);
        assertThat(highPotentialProducts).hasSize(1);
        assertThat(highPotentialProducts.get(0).getTitle()).isEqualTo("智能手机");

        List<Product> allHighPotential = productRepository.findHighPotentialProducts(80.0, ProductStatus.READY_TO_LIST);
        assertThat(allHighPotential).hasSize(1);
        assertThat(allHighPotential.get(0).getTitle()).isEqualTo("蓝牙耳机");
    }

    @Test
    void testCountByStatus() {
        // 测试统计各状态商品数量
        List<Object[]> statusCounts = productRepository.countByStatus();
        assertThat(statusCounts).hasSize(3);
        
        // 验证每个状态都有对应的计数
        boolean foundAnalyzed = false, foundReady = false, foundScraped = false;
        for (Object[] row : statusCounts) {
            ProductStatus status = (ProductStatus) row[0];
            Long count = (Long) row[1];
            
            if (status == ProductStatus.ANALYZED) {
                assertThat(count).isEqualTo(1L);
                foundAnalyzed = true;
            } else if (status == ProductStatus.READY_TO_LIST) {
                assertThat(count).isEqualTo(1L);
                foundReady = true;
            } else if (status == ProductStatus.SCRAPED) {
                assertThat(count).isEqualTo(1L);
                foundScraped = true;
            }
        }
        
        assertThat(foundAnalyzed).isTrue();
        assertThat(foundReady).isTrue();
        assertThat(foundScraped).isTrue();
    }

    @Test
    void testCountByCategory() {
        // 测试统计各类别商品数量
        List<Object[]> categoryCounts = productRepository.countByCategory();
        assertThat(categoryCounts).hasSize(2);
        
        // 验证每个类别都有对应的计数
        boolean foundElectronic = false, foundSports = false;
        for (Object[] row : categoryCounts) {
            String category = (String) row[0];
            Long count = (Long) row[1];
            
            if ("电子产品".equals(category)) {
                assertThat(count).isEqualTo(2L);
                foundElectronic = true;
            } else if ("运动用品".equals(category)) {
                assertThat(count).isEqualTo(1L);
                foundSports = true;
            }
        }
        
        assertThat(foundElectronic).isTrue();
        assertThat(foundSports).isTrue();
    }

    @Test
    void testBasicCrudOperations() {
        // 测试基础CRUD操作
        
        // Create
        Product newProduct = new Product("新商品", "测试描述", new BigDecimal("99.99"), "测试类别");
        newProduct.setPotentialScore(75.0);
        Product saved = productRepository.save(newProduct);
        assertThat(saved.getId()).isNotNull();
        
        // Read
        Product found = productRepository.findById(saved.getId()).orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("新商品");
        
        // Update
        found.setTitle("更新的商品");
        Product updated = productRepository.save(found);
        assertThat(updated.getTitle()).isEqualTo("更新的商品");
        
        // Delete
        productRepository.delete(updated);
        boolean exists = productRepository.existsById(updated.getId());
        assertThat(exists).isFalse();
    }
}