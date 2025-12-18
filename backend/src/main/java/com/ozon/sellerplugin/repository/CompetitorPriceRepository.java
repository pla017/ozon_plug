package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.CompetitorPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CompetitorPriceRepository extends JpaRepository<CompetitorPrice, Long> {
    
    // 根据商品ID查找竞争对手价格
    List<CompetitorPrice> findByProductIdOrderByScrapedAtDesc(Long productId);
    
    // 查找指定商品的最新竞争对手价格
    @Query("SELECT cp FROM CompetitorPrice cp WHERE cp.productId = :productId AND cp.available = true ORDER BY cp.scrapedAt DESC")
    List<CompetitorPrice> findLatestAvailablePricesByProductId(@Param("productId") Long productId);
    
    // 查找指定商品的最低竞争对手价格
    @Query("SELECT MIN(cp.price) FROM CompetitorPrice cp WHERE cp.productId = :productId AND cp.available = true AND cp.scrapedAt >= :since")
    BigDecimal findMinPriceByProductIdSince(@Param("productId") Long productId, @Param("since") LocalDateTime since);
    
    // 查找指定商品的平均竞争对手价格
    @Query("SELECT AVG(cp.price) FROM CompetitorPrice cp WHERE cp.productId = :productId AND cp.available = true AND cp.scrapedAt >= :since")
    BigDecimal findAvgPriceByProductIdSince(@Param("productId") Long productId, @Param("since") LocalDateTime since);
    
    // 根据竞争对手名称查找价格
    List<CompetitorPrice> findByCompetitorNameOrderByScrapedAtDesc(String competitorName);
    
    // 查找指定时间范围内的价格数据
    @Query("SELECT cp FROM CompetitorPrice cp WHERE cp.productId = :productId AND cp.scrapedAt BETWEEN :startDate AND :endDate ORDER BY cp.scrapedAt DESC")
    List<CompetitorPrice> findByProductIdAndDateRange(@Param("productId") Long productId, 
                                                      @Param("startDate") LocalDateTime startDate, 
                                                      @Param("endDate") LocalDateTime endDate);
    
    // 删除过期的价格数据
    @Query("DELETE FROM CompetitorPrice cp WHERE cp.scrapedAt < :cutoffDate")
    void deleteOldPriceData(@Param("cutoffDate") LocalDateTime cutoffDate);
}