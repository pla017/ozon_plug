package com.ozon.sellerplugin.service.impl;

import com.ozon.sellerplugin.dto.AdCampaignResponse;
import com.ozon.sellerplugin.dto.AdPerformanceResponse;
import com.ozon.sellerplugin.model.AdCampaign;
import com.ozon.sellerplugin.model.AdKeyword;
import com.ozon.sellerplugin.model.CampaignStatus;
import com.ozon.sellerplugin.model.KeywordStatus;
import com.ozon.sellerplugin.repository.AdCampaignRepository;
import com.ozon.sellerplugin.repository.AdKeywordRepository;
import com.ozon.sellerplugin.service.AdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class AdServiceImpl implements AdService {
    
    @Autowired
    private AdCampaignRepository campaignRepository;
    
    @Autowired
    private AdKeywordRepository keywordRepository;
    
    @Override
    public AdCampaignResponse createCampaign(AdCampaign campaign) {
        try {
            AdCampaign savedCampaign = campaignRepository.save(campaign);
            return new AdCampaignResponse(true, savedCampaign.getId().toString(), 
                savedCampaign.getName(), "广告活动创建成功");
        } catch (Exception e) {
            return new AdCampaignResponse(false, null, null, "创建失败: " + e.getMessage());
        }
    }
    
    @Override
    public Page<AdCampaign> getCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable);
    }
    
    @Override
    public AdCampaign getCampaignById(Long campaignId) {
        return campaignRepository.findById(campaignId).orElse(null);
    }
    
    @Override
    public AdCampaign updateCampaign(Long campaignId, AdCampaign campaign) {
        Optional<AdCampaign> existing = campaignRepository.findById(campaignId);
        if (existing.isPresent()) {
            AdCampaign existingCampaign = existing.get();
            existingCampaign.setName(campaign.getName());
            existingCampaign.setBudget(campaign.getBudget());
            existingCampaign.setStartDate(campaign.getStartDate());
            existingCampaign.setEndDate(campaign.getEndDate());
            existingCampaign.setStatus(campaign.getStatus());
            return campaignRepository.save(existingCampaign);
        }
        return null;
    }
    
    @Override
    public void deleteCampaign(Long campaignId) {
        campaignRepository.deleteById(campaignId);
    }
    
    @Override
    public AdCampaign toggleCampaignStatus(Long campaignId, String status) {
        Optional<AdCampaign> campaign = campaignRepository.findById(campaignId);
        if (campaign.isPresent()) {
            AdCampaign existingCampaign = campaign.get();
            existingCampaign.setStatus(CampaignStatus.valueOf(status));
            return campaignRepository.save(existingCampaign);
        }
        return null;
    }
    
    @Override
    public List<AdKeyword> getCampaignKeywords(Long campaignId) {
        return keywordRepository.findByCampaignId(campaignId);
    }
    
    @Override
    public List<AdKeyword> addKeywords(Long campaignId, List<AdKeyword> keywords) {
        Optional<AdCampaign> campaign = campaignRepository.findById(campaignId);
        if (campaign.isPresent()) {
            AdCampaign existingCampaign = campaign.get();
            keywords.forEach(keyword -> {
                keyword.setCampaign(existingCampaign);
                existingCampaign.addKeyword(keyword);
            });
            campaignRepository.save(existingCampaign);
            return keywords;
        }
        return null;
    }
    
    @Override
    public AdKeyword updateKeywordBid(Long keywordId, BigDecimal bid) {
        Optional<AdKeyword> keyword = keywordRepository.findById(keywordId);
        if (keyword.isPresent()) {
            AdKeyword existingKeyword = keyword.get();
            existingKeyword.setBid(bid);
            return keywordRepository.save(existingKeyword);
        }
        return null;
    }
    
    @Override
    public void deleteKeyword(Long keywordId) {
        keywordRepository.deleteById(keywordId);
    }
    
    @Override
    public AdPerformanceResponse collectPerformanceData(Long campaignId) {
        // 模拟收集广告效果数据
        // 在实际实现中，这里会调用Ozon API获取真实数据
        AdCampaign campaign = getCampaignById(campaignId);
        if (campaign == null) {
            AdPerformanceResponse response = new AdPerformanceResponse();
            response.setSuccess(false);
            response.setMessage("广告活动不存在");
            return response;
        }
        
        // 模拟数据 - 实际应该从Ozon API获取
        int impressions = 1000 + (int)(Math.random() * 5000);
        int clicks = (int)(impressions * (0.01 + Math.random() * 0.05)); // 1-6% CTR
        int conversions = (int)(clicks * (0.05 + Math.random() * 0.15)); // 5-20% conversion rate
        BigDecimal cost = campaign.getBudget().multiply(BigDecimal.valueOf(0.1 + Math.random() * 0.3));
        BigDecimal revenue = BigDecimal.valueOf(conversions * (50 + Math.random() * 200));
        
        return new AdPerformanceResponse(true, campaignId.toString(), 
            impressions, clicks, conversions, cost, revenue);
    }
    
    @Override
    public Map<String, Object> optimizeBidsBasedOnRoi(Long campaignId, BigDecimal targetRoi) {
        Map<String, Object> result = new HashMap<>();
        
        AdCampaign campaign = getCampaignById(campaignId);
        if (campaign == null) {
            result.put("success", false);
            result.put("message", "广告活动不存在");
            return result;
        }
        
        // 获取广告效果数据
        AdPerformanceResponse performance = collectPerformanceData(campaignId);
        if (!performance.isSuccess()) {
            result.put("success", false);
            result.put("message", "无法获取广告效果数据");
            return result;
        }
        
        List<AdKeyword> keywords = getCampaignKeywords(campaignId);
        int optimizedCount = 0;
        BigDecimal totalBudget = campaign.getBudget();
        
        for (AdKeyword keyword : keywords) {
            if (keyword.getStatus() == KeywordStatus.ACTIVE) {
                // 基于ROI计算新的出价
                BigDecimal newBid = calculateOptimalBid(keyword, performance, targetRoi, totalBudget);
                
                // 确保新出价在合理范围内（不超过预算的10%）
                BigDecimal maxBid = totalBudget.multiply(BigDecimal.valueOf(0.1));
                if (newBid.compareTo(maxBid) > 0) {
                    newBid = maxBid;
                }
                
                // 确保最小出价为0.01
                if (newBid.compareTo(BigDecimal.valueOf(0.01)) < 0) {
                    newBid = BigDecimal.valueOf(0.01);
                }
                
                // 只有当新出价与当前出价差异超过5%时才更新
                BigDecimal bidDifference = newBid.subtract(keyword.getBid()).abs();
                BigDecimal threshold = keyword.getBid().multiply(BigDecimal.valueOf(0.05));
                
                if (bidDifference.compareTo(threshold) > 0) {
                    updateKeywordBid(keyword.getId(), newBid);
                    optimizedCount++;
                }
            }
        }
        
        result.put("success", true);
        result.put("optimizedKeywords", optimizedCount);
        result.put("totalKeywords", keywords.size());
        result.put("currentRoi", performance.getRoi());
        result.put("targetRoi", targetRoi);
        result.put("timestamp", LocalDateTime.now());
        
        return result;
    }
    
    /**
     * 计算基于ROI的最优出价
     */
    private BigDecimal calculateOptimalBid(AdKeyword keyword, AdPerformanceResponse performance, 
                                         BigDecimal targetRoi, BigDecimal totalBudget) {
        
        BigDecimal currentBid = keyword.getBid();
        BigDecimal currentRoi = performance.getRoi();
        
        if (currentRoi == null || currentRoi.compareTo(BigDecimal.ZERO) == 0) {
            // 如果没有ROI数据，保持当前出价
            return currentBid;
        }
        
        // ROI优化算法：
        // 如果当前ROI > 目标ROI，可以适当提高出价以获得更多流量
        // 如果当前ROI < 目标ROI，需要降低出价以提高效率
        
        BigDecimal roiRatio = currentRoi.divide(targetRoi, 4, RoundingMode.HALF_UP);
        BigDecimal adjustmentFactor;
        
        if (roiRatio.compareTo(BigDecimal.ONE) > 0) {
            // 当前ROI高于目标，可以适当提高出价（最多提高20%）
            adjustmentFactor = BigDecimal.ONE.add(
                roiRatio.subtract(BigDecimal.ONE).multiply(BigDecimal.valueOf(0.2))
            );
            if (adjustmentFactor.compareTo(BigDecimal.valueOf(1.2)) > 0) {
                adjustmentFactor = BigDecimal.valueOf(1.2);
            }
        } else {
            // 当前ROI低于目标，需要降低出价（最多降低30%）
            adjustmentFactor = roiRatio.multiply(BigDecimal.valueOf(0.7))
                .add(BigDecimal.valueOf(0.3));
            if (adjustmentFactor.compareTo(BigDecimal.valueOf(0.7)) < 0) {
                adjustmentFactor = BigDecimal.valueOf(0.7);
            }
        }
        
        return currentBid.multiply(adjustmentFactor).setScale(2, RoundingMode.HALF_UP);
    }
    
    @Override
    public Map<String, Object> checkBudgetAndNotify(Long campaignId) {
        Map<String, Object> result = new HashMap<>();
        
        AdCampaign campaign = getCampaignById(campaignId);
        if (campaign == null) {
            result.put("success", false);
            result.put("message", "广告活动不存在");
            return result;
        }
        
        // 获取当前花费
        AdPerformanceResponse performance = collectPerformanceData(campaignId);
        if (!performance.isSuccess()) {
            result.put("success", false);
            result.put("message", "无法获取广告效果数据");
            return result;
        }
        
        BigDecimal totalBudget = campaign.getBudget();
        BigDecimal currentSpend = performance.getCost();
        BigDecimal remainingBudget = totalBudget.subtract(currentSpend);
        BigDecimal spendRatio = currentSpend.divide(totalBudget, 4, RoundingMode.HALF_UP);
        
        result.put("success", true);
        result.put("totalBudget", totalBudget);
        result.put("currentSpend", currentSpend);
        result.put("remainingBudget", remainingBudget);
        result.put("spendRatio", spendRatio);
        
        // 预警逻辑
        if (spendRatio.compareTo(BigDecimal.valueOf(0.9)) >= 0) {
            result.put("alertLevel", "CRITICAL");
            result.put("alertMessage", "预算即将耗尽，剩余预算不足10%");
        } else if (spendRatio.compareTo(BigDecimal.valueOf(0.8)) >= 0) {
            result.put("alertLevel", "WARNING");
            result.put("alertMessage", "预算使用已超过80%，请注意监控");
        } else {
            result.put("alertLevel", "NORMAL");
            result.put("alertMessage", "预算使用正常");
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getAdStats(String dateRange) {
        // 实现广告统计概览
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCampaigns", campaignRepository.count());
        stats.put("activeCampaigns", campaignRepository.countByStatus(CampaignStatus.ACTIVE));
        stats.put("totalKeywords", keywordRepository.count());
        stats.put("activeKeywords", keywordRepository.countByStatus(KeywordStatus.ACTIVE));
        return stats;
    }
    
    @Override
    public Map<String, Object> getBidSuggestion(Long keywordId) {
        Map<String, Object> suggestion = new HashMap<>();
        
        Optional<AdKeyword> keywordOpt = keywordRepository.findById(keywordId);
        if (!keywordOpt.isPresent()) {
            suggestion.put("success", false);
            suggestion.put("message", "关键词不存在");
            return suggestion;
        }
        
        AdKeyword keyword = keywordOpt.get();
        BigDecimal currentBid = keyword.getBid();
        
        // 简单的出价建议算法
        BigDecimal suggestedBid = currentBid.multiply(BigDecimal.valueOf(1.1)); // 建议提高10%
        BigDecimal minBid = currentBid.multiply(BigDecimal.valueOf(0.8)); // 最低降低20%
        BigDecimal maxBid = currentBid.multiply(BigDecimal.valueOf(1.5)); // 最高提高50%
        
        suggestion.put("success", true);
        suggestion.put("currentBid", currentBid);
        suggestion.put("suggestedBid", suggestedBid);
        suggestion.put("minBid", minBid);
        suggestion.put("maxBid", maxBid);
        
        return suggestion;
    }
}