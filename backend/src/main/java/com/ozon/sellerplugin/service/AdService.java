package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.AdCampaignResponse;
import com.ozon.sellerplugin.dto.AdPerformanceResponse;
import com.ozon.sellerplugin.model.AdCampaign;
import com.ozon.sellerplugin.model.AdKeyword;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 广告管理服务接口
 * 提供广告活动创建、管理、效果分析和ROI优化功能
 */
public interface AdService {
    
    /**
     * 创建广告活动
     * @param campaign 广告活动信息
     * @return 创建结果
     */
    AdCampaignResponse createCampaign(AdCampaign campaign);
    
    /**
     * 获取广告活动列表
     * @param pageable 分页参数
     * @return 广告活动分页列表
     */
    Page<AdCampaign> getCampaigns(Pageable pageable);
    
    /**
     * 根据ID获取广告活动
     * @param campaignId 活动ID
     * @return 广告活动
     */
    AdCampaign getCampaignById(Long campaignId);
    
    /**
     * 更新广告活动
     * @param campaignId 活动ID
     * @param campaign 更新的活动信息
     * @return 更新后的活动
     */
    AdCampaign updateCampaign(Long campaignId, AdCampaign campaign);
    
    /**
     * 删除广告活动
     * @param campaignId 活动ID
     */
    void deleteCampaign(Long campaignId);
    
    /**
     * 切换广告活动状态
     * @param campaignId 活动ID
     * @param status 新状态
     * @return 更新后的活动
     */
    AdCampaign toggleCampaignStatus(Long campaignId, String status);
    
    /**
     * 获取广告活动的关键词
     * @param campaignId 活动ID
     * @return 关键词列表
     */
    List<AdKeyword> getCampaignKeywords(Long campaignId);
    
    /**
     * 添加关键词到广告活动
     * @param campaignId 活动ID
     * @param keywords 关键词列表
     * @return 添加的关键词
     */
    List<AdKeyword> addKeywords(Long campaignId, List<AdKeyword> keywords);
    
    /**
     * 更新关键词出价
     * @param keywordId 关键词ID
     * @param bid 新出价
     * @return 更新后的关键词
     */
    AdKeyword updateKeywordBid(Long keywordId, BigDecimal bid);
    
    /**
     * 删除关键词
     * @param keywordId 关键词ID
     */
    void deleteKeyword(Long keywordId);
    
    /**
     * 收集广告效果数据
     * @param campaignId 活动ID
     * @return 效果数据
     */
    AdPerformanceResponse collectPerformanceData(Long campaignId);
    
    /**
     * 基于ROI优化关键词出价
     * @param campaignId 活动ID
     * @param targetRoi 目标ROI
     * @return 优化结果统计
     */
    Map<String, Object> optimizeBidsBasedOnRoi(Long campaignId, BigDecimal targetRoi);
    
    /**
     * 检查预算并发送预警通知
     * @param campaignId 活动ID
     * @return 预警信息
     */
    Map<String, Object> checkBudgetAndNotify(Long campaignId);
    
    /**
     * 获取广告统计概览
     * @param dateRange 日期范围
     * @return 统计数据
     */
    Map<String, Object> getAdStats(String dateRange);
    
    /**
     * 获取出价建议
     * @param keywordId 关键词ID
     * @return 出价建议
     */
    Map<String, Object> getBidSuggestion(Long keywordId);
}