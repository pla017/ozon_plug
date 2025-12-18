package com.ozon.sellerplugin.repository;

import com.ozon.sellerplugin.model.PricingStrategy;
import com.ozon.sellerplugin.model.PricingRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class PricingStrategyRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PricingStrategyRepository pricingStrategyRepository;

    private PricingStrategy strategy1;
    private PricingStrategy strategy2;
    private PricingStrategy strategy3;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        strategy1 = new PricingStrategy(1L, new BigDecimal("10.00"), new BigDecimal("50.00"), 0.25);
        strategy1.setRule(PricingRule.COMPETITIVE);
        strategy1.setAutoUpdate(true);
        
        strategy2 = new PricingStrategy(2L, new BigDecimal("20.00"), new BigDecimal("80.00"), 0.30);
        strategy2.setRule(PricingRule.DYNAMIC);
        strategy2.setAutoUpdate(true);
        
        strategy3 = new PricingStrategy(3L, new BigDecimal("5.00"), new BigDecimal("25.00"), 0.35);
        strategy3.setRule(PricingRule.MARGIN_BASED);
        strategy3.setAutoUpdate(false);

        entityManager.persistAndFlush(strategy1);
        entityManager.persistAndFlush(strategy2);
        entityManager.persistAndFlush(strategy3);
    }

    @Test
    void testFindByProductId() {
        // 测试根据商品ID查找定价策略
        Optional<PricingStrategy> found = pricingStrategyRepository.findByProductId(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getMinPrice()).isEqualTo(new BigDecimal("10.00"));
        assertThat(found.get().getMaxPrice()).isEqualTo(new BigDecimal("50.00"));

        Optional<PricingStrategy> notFound = pricingStrategyRepository.findByProductId(999L);
        assertThat(notFound).isEmpty();
    }

    @Test
    void testFindByAutoUpdateTrue() {
        // 测试查找所有启用自动更新的策略
        List<PricingStrategy> autoUpdateStrategies = pricingStrategyRepository.findByAutoUpdateTrue();
        assertThat(autoUpdateStrategies).hasSize(2);
        
        for (PricingStrategy strategy : autoUpdateStrategies) {
            assertThat(strategy.getAutoUpdate()).isTrue();
        }
    }

    @Test
    void testFindByRule() {
        // 测试根据定价规则查找策略
        List<PricingStrategy> competitiveStrategies = pricingStrategyRepository.findByRule(PricingRule.COMPETITIVE);
        assertThat(competitiveStrategies).hasSize(1);
        assertThat(competitiveStrategies.get(0).getProductId()).isEqualTo(1L);

        List<PricingStrategy> dynamicStrategies = pricingStrategyRepository.findByRule(PricingRule.DYNAMIC);
        assertThat(dynamicStrategies).hasSize(1);
        assertThat(dynamicStrategies.get(0).getProductId()).isEqualTo(2L);

        List<PricingStrategy> marginStrategies = pricingStrategyRepository.findByRule(PricingRule.MARGIN_BASED);
        assertThat(marginStrategies).hasSize(1);
        assertThat(marginStrategies.get(0).getProductId()).isEqualTo(3L);
    }

    @Test
    void testFindByRuleAndAutoUpdate() {
        // 测试根据定价规则和自动更新状态查找策略
        List<PricingStrategy> competitiveAutoUpdate = pricingStrategyRepository.findByRuleAndAutoUpdate(
            PricingRule.COMPETITIVE, true);
        assertThat(competitiveAutoUpdate).hasSize(1);
        assertThat(competitiveAutoUpdate.get(0).getProductId()).isEqualTo(1L);

        List<PricingStrategy> marginManual = pricingStrategyRepository.findByRuleAndAutoUpdate(
            PricingRule.MARGIN_BASED, false);
        assertThat(marginManual).hasSize(1);
        assertThat(marginManual.get(0).getProductId()).isEqualTo(3L);

        List<PricingStrategy> fixedAuto = pricingStrategyRepository.findByRuleAndAutoUpdate(
            PricingRule.FIXED, true);
        assertThat(fixedAuto).isEmpty();
    }

    @Test
    void testFindByProfitMarginRange() {
        // 测试查找指定利润率范围的策略
        List<PricingStrategy> lowMarginStrategies = pricingStrategyRepository.findByProfitMarginRange(0.20, 0.30);
        assertThat(lowMarginStrategies).hasSize(2); // strategy1(0.25) 和 strategy2(0.30)

        List<PricingStrategy> highMarginStrategies = pricingStrategyRepository.findByProfitMarginRange(0.30, 0.40);
        assertThat(highMarginStrategies).hasSize(2); // strategy2(0.30) 和 strategy3(0.35)

        List<PricingStrategy> veryHighMarginStrategies = pricingStrategyRepository.findByProfitMarginRange(0.40, 0.50);
        assertThat(veryHighMarginStrategies).isEmpty();
    }

    @Test
    void testExistsByProductId() {
        // 测试检查商品是否已有定价策略
        boolean exists1 = pricingStrategyRepository.existsByProductId(1L);
        assertThat(exists1).isTrue();

        boolean exists2 = pricingStrategyRepository.existsByProductId(2L);
        assertThat(exists2).isTrue();

        boolean exists999 = pricingStrategyRepository.existsByProductId(999L);
        assertThat(exists999).isFalse();
    }

    @Test
    void testCountByRule() {
        // 测试统计各定价规则的使用数量
        List<Object[]> ruleCounts = pricingStrategyRepository.countByRule();
        assertThat(ruleCounts).hasSize(3);
        
        // 验证每个规则都有对应的计数
        boolean foundCompetitive = false, foundDynamic = false, foundMargin = false;
        for (Object[] row : ruleCounts) {
            PricingRule rule = (PricingRule) row[0];
            Long count = (Long) row[1];
            
            if (rule == PricingRule.COMPETITIVE) {
                assertThat(count).isEqualTo(1L);
                foundCompetitive = true;
            } else if (rule == PricingRule.DYNAMIC) {
                assertThat(count).isEqualTo(1L);
                foundDynamic = true;
            } else if (rule == PricingRule.MARGIN_BASED) {
                assertThat(count).isEqualTo(1L);
                foundMargin = true;
            }
        }
        
        assertThat(foundCompetitive).isTrue();
        assertThat(foundDynamic).isTrue();
        assertThat(foundMargin).isTrue();
    }

    @Test
    void testBasicCrudOperations() {
        // 测试基础CRUD操作
        
        // Create
        PricingStrategy newStrategy = new PricingStrategy(4L, new BigDecimal("15.00"), new BigDecimal("60.00"), 0.28);
        newStrategy.setRule(PricingRule.FIXED);
        newStrategy.setAutoUpdate(false);
        
        PricingStrategy saved = pricingStrategyRepository.save(newStrategy);
        assertThat(saved.getId()).isNotNull();
        
        // Read
        PricingStrategy found = pricingStrategyRepository.findById(saved.getId()).orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getProductId()).isEqualTo(4L);
        assertThat(found.getRule()).isEqualTo(PricingRule.FIXED);
        
        // Update
        found.setMinProfitMargin(0.32);
        PricingStrategy updated = pricingStrategyRepository.save(found);
        assertThat(updated.getMinProfitMargin()).isEqualTo(0.32);
        
        // Delete
        pricingStrategyRepository.delete(updated);
        boolean exists = pricingStrategyRepository.existsById(updated.getId());
        assertThat(exists).isFalse();
    }

    @Test
    void testUniqueProductIdConstraint() {
        // 测试商品ID的唯一性约束
        // 首先验证现有的策略
        assertThat(pricingStrategyRepository.existsByProductId(1L)).isTrue();
        
        // 尝试为同一商品创建另一个策略应该会在数据库层面失败
        // 这里我们只测试查询逻辑
        Optional<PricingStrategy> existing = pricingStrategyRepository.findByProductId(1L);
        assertThat(existing).isPresent();
        assertThat(existing.get().getProductId()).isEqualTo(1L);
    }

    @Test
    void testProfitMarginBoundaries() {
        // 测试利润率边界值
        List<PricingStrategy> zeroMargin = pricingStrategyRepository.findByProfitMarginRange(0.0, 0.1);
        assertThat(zeroMargin).isEmpty();
        
        List<PricingStrategy> fullRange = pricingStrategyRepository.findByProfitMarginRange(0.0, 1.0);
        assertThat(fullRange).hasSize(3); // 所有策略都在0-100%范围内
        
        List<PricingStrategy> exactMatch = pricingStrategyRepository.findByProfitMarginRange(0.25, 0.25);
        assertThat(exactMatch).hasSize(1);
        assertThat(exactMatch.get(0).getMinProfitMargin()).isEqualTo(0.25);
    }
}