package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    
    // 根据商品ID查找价格历史
    List<PriceHistory> findByProductIdOrderByChangedAtDesc(Long productId);
    
    // 查找指定时间范围内的价格变更
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.productId = :productId AND ph.changedAt BETWEEN :startDate AND :endDate ORDER BY ph.changedAt DESC")
    List<PriceHistory> findByProductIdAndDateRange(@Param("productId") Long productId, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    // 查找最近的价格变更记录
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.productId = :productId ORDER BY ph.changedAt DESC")
    List<PriceHistory> findLatestByProductId(@Param("productId") Long productId, org.springframework.data.domain.Pageable pageable);
    
    // 统计指定时间范围内的价格变更次数
    @Query("SELECT COUNT(ph) FROM PriceHistory ph WHERE ph.productId = :productId AND ph.changedAt BETWEEN :startDate AND :endDate")
    Long countPriceChangesByProductIdAndDateRange(@Param("productId") Long productId, 
                                                  @Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
    
    // 查找所有商品在指定时间范围内的价格变更
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.changedAt BETWEEN :startDate AND :endDate ORDER BY ph.changedAt DESC")
    List<PriceHistory> findAllByDateRange(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
}