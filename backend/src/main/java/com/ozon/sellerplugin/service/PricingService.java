package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.PriceCalculationRequest;
import com.ozon.sellerplugin.dto.PriceCalculationResult;
import com.ozon.sellerplugin.dto.PriceUpdateResponse;
import com.ozon.sellerplugin.model.CompetitorPrice;
import com.ozon.sellerplugin.model.PriceHistory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 定价服务接口
 */
public interface PricingService {
    
    /**
     * 计算商品的建议价格
     * @param request 价格计算请求
     * @return 价格计算结果
     */
    PriceCalculationResult calculatePrice(PriceCalculationRequest request);
    
    /**
     * 更新商品价格
     * @param productId 商品ID
     * @param newPrice 新价格
     * @param reason 更新原因
     * @return 价格更新响应
     */
    PriceUpdateResponse updateProductPrice(Long productId, BigDecimal newPrice, String reason);
    
    /**
     * 获取商品的价格历史
     * @param productId 商品ID
     * @return 价格历史列表
     */
    List<PriceHistory> getPriceHistory(Long productId);
    
    /**
     * 获取竞争对手价格数据
     * @param productId 商品ID
     * @return 竞争对手价格列表
     */
    List<CompetitorPrice> getCompetitorPrices(Long productId);
    
    /**
     * 抓取竞争对手价格
     * @param productId 商品ID
     * @return 抓取到的价格数量
     */
    int scrapeCompetitorPrices(Long productId);
    
    /**
     * 自动更新所有启用自动定价的商品价格
     * @return 更新的商品数量
     */
    int autoUpdatePrices();
    
    /**
     * 验证价格是否在允许范围内
     * @param productId 商品ID
     * @param price 价格
     * @return 是否在允许范围内
     */
    boolean validatePriceRange(Long productId, BigDecimal price);
    
    /**
     * 计算价格的利润率
     * @param sellingPrice 销售价格
     * @param costPrice 成本价格
     * @return 利润率
     */
    Double calculateProfitMargin(BigDecimal sellingPrice, BigDecimal costPrice);
}