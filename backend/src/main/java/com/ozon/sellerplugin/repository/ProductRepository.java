package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // 根据状态查找商品
    List<Product> findByStatus(ProductStatus status);
    
    // 根据类别查找商品
    List<Product> findByCategory(String category);
    
    // 根据类别和状态查找商品
    List<Product> findByCategoryAndStatus(String category, ProductStatus status);
    
    // 根据潜力评分范围查找商品
    List<Product> findByPotentialScoreBetween(Double minScore, Double maxScore);
    
    // 根据价格范围查找商品
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // 按潜力评分降序排列
    List<Product> findAllByOrderByPotentialScoreDesc();
    
    // 根据类别按潜力评分降序排列
    List<Product> findByCategoryOrderByPotentialScoreDesc(String category);
    
    // 查找指定时间后抓取的商品
    List<Product> findByScrapedAtAfter(LocalDateTime dateTime);
    
    // 根据标题模糊查询
    List<Product> findByTitleContainingIgnoreCase(String title);
    
    // 自定义查询：查找高潜力商品
    @Query("SELECT p FROM Product p WHERE p.potentialScore >= :minScore AND p.status = :status ORDER BY p.potentialScore DESC")
    List<Product> findHighPotentialProducts(@Param("minScore") Double minScore, @Param("status") ProductStatus status);
    
    // 统计各状态商品数量
    @Query("SELECT p.status, COUNT(p) FROM Product p GROUP BY p.status")
    List<Object[]> countByStatus();
    
    // 统计各类别商品数量
    @Query("SELECT p.category, COUNT(p) FROM Product p GROUP BY p.category")
    List<Object[]> countByCategory();
}