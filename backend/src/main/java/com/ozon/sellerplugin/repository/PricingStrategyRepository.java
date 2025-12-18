package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.PricingStrategy;
import com.ozon.sellerplugin.model.PricingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PricingStrategyRepository extends JpaRepository<PricingStrategy, Long> {
    
    // 根据商品ID查找定价策略
    Optional<PricingStrategy> findByProductId(Long productId);
    
    // 查找所有启用自动更新的策略
    List<PricingStrategy> findByAutoUpdateTrue();
    
    // 根据定价规则查找策略
    List<PricingStrategy> findByRule(PricingRule rule);
    
    // 根据定价规则和自动更新状态查找策略
    List<PricingStrategy> findByRuleAndAutoUpdate(PricingRule rule, Boolean autoUpdate);
    
    // 查找指定利润率范围的策略
    @Query("SELECT ps FROM PricingStrategy ps WHERE ps.minProfitMargin BETWEEN :minMargin AND :maxMargin")
    List<PricingStrategy> findByProfitMarginRange(@Param("minMargin") Double minMargin, @Param("maxMargin") Double maxMargin);
    
    // 检查商品是否已有定价策略
    boolean existsByProductId(Long productId);
    
    // 统计各定价规则的使用数量
    @Query("SELECT ps.rule, COUNT(ps) FROM PricingStrategy ps GROUP BY ps.rule")
    List<Object[]> countByRule();
}