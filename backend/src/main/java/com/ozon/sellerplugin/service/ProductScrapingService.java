package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.model.Product;
import java.util.List;

/**
 * 商品数据抓取服务接口
 * 提供多数据源商品抓取和反反爬虫机制
 */
public interface ProductScrapingService {
    
    /**
     * 从多个数据源抓取商品数据
     * @param category 商品类别
     * @param maxCount 最大抓取数量
     * @return 抓取的商品列表
     */
    List<Product> scrapeProducts(String category, int maxCount);
    
    /**
     * 从指定数据源抓取商品
     * @param dataSource 数据源名称
     * @param category 商品类别
     * @param maxCount 最大抓取数量
     * @return 抓取的商品列表
     */
    List<Product> scrapeFromSource(String dataSource, String category, int maxCount);
    
    /**
     * 计算商品潜力评分
     * @param product 商品信息
     * @return 潜力评分 (0-100)
     */
    Double calculatePotentialScore(Product product);
    
    /**
     * 批量计算商品潜力评分
     * @param products 商品列表
     */
    void calculatePotentialScores(List<Product> products);
}