package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.AdKeyword;
import com.ozon.sellerplugin.model.KeywordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AdKeywordRepository extends JpaRepository<AdKeyword, Long> {
    
    // 根据广告活动ID查找关键词
    List<AdKeyword> findByCampaignId(Long campaignId);
    
    // 根据状态查找关键词
    List<AdKeyword> findByStatus(KeywordStatus status);
    
    // 根据广告活动ID和状态查找关键词
    List<AdKeyword> findByCampaignIdAndStatus(Long campaignId, KeywordStatus status);
    
    // 根据关键词文本模糊查询
    List<AdKeyword> findByKeywordContainingIgnoreCase(String keyword);
    
    // 根据出价范围查找关键词
    List<AdKeyword> findByBidBetween(BigDecimal minBid, BigDecimal maxBid);
    
    // 查找指定活动中出价最高的关键词
    @Query("SELECT ak FROM AdKeyword ak WHERE ak.campaign.id = :campaignId ORDER BY ak.bid DESC")
    List<AdKeyword> findByCampaignIdOrderByBidDesc(@Param("campaignId") Long campaignId);
    
    // 统计各状态关键词数量
    @Query("SELECT ak.status, COUNT(ak) FROM AdKeyword ak GROUP BY ak.status")
    List<Object[]> countByStatus();
    
    // 计算指定活动的平均出价
    @Query("SELECT AVG(ak.bid) FROM AdKeyword ak WHERE ak.campaign.id = :campaignId AND ak.status = 'ACTIVE'")
    BigDecimal getAverageBidByCampaign(@Param("campaignId") Long campaignId);
    
    // 根据状态统计数量
    long countByStatus(KeywordStatus status);
}