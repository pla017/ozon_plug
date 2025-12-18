package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.model.Product;
import java.util.List;

/**
 * 选品推荐服务接口
 * 提供商品推荐和排序功能
 */
public interface ProductSelectionService {
    
    /**
     * 获取推荐商品列表
     * @param category 商品类别（可选）
     * @param minScore 最低潜力评分
     * @param maxCount 最大返回数量
     * @return 按潜力评分降序排列的推荐商品列表
     */
    List<Product> getRecommendedProducts(String category, Double minScore, int maxCount);
    
    /**
     * 根据类别筛选商品
     * @param category 商品类别
     * @return 该类别的商品列表，按潜力评分降序排列
     */
    List<Product> getProductsByCategory(String category);
    
    /**
     * 获取高潜力商品
     * @param minScore 最低潜力评分阈值
     * @return 高潜力商品列表，按潜力评分降序排列
     */
    List<Product> getHighPotentialProducts(Double minScore);
    
    /**
     * 刷新商品推荐数据
     * 重新抓取和分析商品数据
     */
    void refreshRecommendations();
}