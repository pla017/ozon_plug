package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.AdCampaign;
import com.ozon.sellerplugin.model.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AdCampaignRepository extends JpaRepository<AdCampaign, Long> {
    
    // 根据状态查找广告活动
    List<AdCampaign> findByStatus(CampaignStatus status);
    
    // 根据名称模糊查询
    List<AdCampaign> findByNameContainingIgnoreCase(String name);
    
    // 查找指定日期范围内的活动
    List<AdCampaign> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
    
    // 查找当前活跃的活动
    @Query("SELECT ac FROM AdCampaign ac WHERE ac.status = 'ACTIVE' AND ac.startDate <= :currentDate AND (ac.endDate IS NULL OR ac.endDate >= :currentDate)")
    List<AdCampaign> findCurrentlyActive(@Param("currentDate") LocalDate currentDate);
    
    // 根据预算范围查找活动
    List<AdCampaign> findByBudgetBetween(BigDecimal minBudget, BigDecimal maxBudget);
    
    // 查找即将结束的活动（7天内）
    @Query("SELECT ac FROM AdCampaign ac WHERE ac.endDate BETWEEN :startDate AND :endDate AND ac.status = 'ACTIVE'")
    List<AdCampaign> findEndingSoon(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // 统计各状态活动数量
    @Query("SELECT ac.status, COUNT(ac) FROM AdCampaign ac GROUP BY ac.status")
    List<Object[]> countByStatus();
    
    // 计算总预算
    @Query("SELECT SUM(ac.budget) FROM AdCampaign ac WHERE ac.status = :status")
    BigDecimal sumBudgetByStatus(@Param("status") CampaignStatus status);
    
    // 根据状态统计数量
    long countByStatus(CampaignStatus status);
}