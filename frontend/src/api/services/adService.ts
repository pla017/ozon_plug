import apiClient, { ApiResponse } from '../index'
import { AdCampaign, AdKeyword, AdPerformance } from '../types'

export class AdService {
  // 获取广告活动列表
  static async getCampaigns(params?: {
    status?: string
    page?: number
    size?: number
  }): Promise<{
    campaigns: AdCampaign[]
    totalCount: number
  }> {
    const response = await apiClient.get('/ads/campaigns', { params })
    return response.data.data
  }

  // 获取单个广告活动
  static async getCampaign(id: number): Promise<AdCampaign> {
    const response = await apiClient.get<ApiResponse<AdCampaign>>(`/ads/campaigns/${id}`)
    return response.data.data
  }

  // 创建广告活动
  static async createCampaign(campaign: Omit<AdCampaign, 'id'>): Promise<AdCampaign> {
    const response = await apiClient.post<ApiResponse<AdCampaign>>('/ads/campaigns', campaign)
    return response.data.data
  }

  // 更新广告活动
  static async updateCampaign(id: number, campaign: Partial<AdCampaign>): Promise<AdCampaign> {
    const response = await apiClient.put<ApiResponse<AdCampaign>>(`/ads/campaigns/${id}`, campaign)
    return response.data.data
  }

  // 删除广告活动
  static async deleteCampaign(id: number): Promise<{ success: boolean }> {
    const response = await apiClient.delete<ApiResponse<{ success: boolean }>>(`/ads/campaigns/${id}`)
    return response.data.data
  }

  // 暂停/恢复广告活动
  static async toggleCampaignStatus(id: number, status: 'ACTIVE' | 'PAUSED'): Promise<AdCampaign> {
    const response = await apiClient.patch<ApiResponse<AdCampaign>>(`/ads/campaigns/${id}/status`, { status })
    return response.data.data
  }

  // 获取广告关键词
  static async getKeywords(campaignId: number): Promise<AdKeyword[]> {
    const response = await apiClient.get<ApiResponse<AdKeyword[]>>(`/ads/campaigns/${campaignId}/keywords`)
    return response.data.data
  }

  // 添加关键词
  static async addKeywords(campaignId: number, keywords: Omit<AdKeyword, 'id'>[]): Promise<AdKeyword[]> {
    const response = await apiClient.post<ApiResponse<AdKeyword[]>>(`/ads/campaigns/${campaignId}/keywords`, {
      keywords
    })
    return response.data.data
  }

  // 更新关键词出价
  static async updateKeywordBid(keywordId: number, bid: number): Promise<AdKeyword> {
    const response = await apiClient.patch<ApiResponse<AdKeyword>>(`/ads/keywords/${keywordId}/bid`, { bid })
    return response.data.data
  }

  // 删除关键词
  static async deleteKeyword(keywordId: number): Promise<{ success: boolean }> {
    const response = await apiClient.delete<ApiResponse<{ success: boolean }>>(`/ads/keywords/${keywordId}`)
    return response.data.data
  }

  // 获取广告效果数据
  static async getPerformance(campaignId: number, dateRange?: {
    startDate: string
    endDate: string
  }): Promise<AdPerformance[]> {
    const response = await apiClient.get(`/ads/campaigns/${campaignId}/performance`, {
      params: dateRange
    })
    return response.data.data
  }

  // 获取广告统计概览
  static async getAdStats(dateRange?: {
    startDate: string
    endDate: string
  }): Promise<{
    totalCampaigns: number
    activeCampaigns: number
    totalSpend: number
    totalRevenue: number
    averageRoi: number
    totalImpressions: number
    totalClicks: number
    averageCtr: number
  }> {
    const response = await apiClient.get('/ads/stats', {
      params: dateRange
    })
    return response.data.data
  }

  // 优化关键词出价
  static async optimizeBids(campaignId: number, targetRoi?: number): Promise<{
    optimizedKeywords: number
    totalKeywords: number
    averageBidChange: number
  }> {
    const response = await apiClient.post(`/ads/campaigns/${campaignId}/optimize`, {
      targetRoi
    })
    return response.data.data
  }

  // 获取出价建议
  static async getBidSuggestions(keywordId: number): Promise<{
    currentBid: number
    suggestedBid: number
    expectedImpressions: number
    expectedClicks: number
    reasoning: string
  }> {
    const response = await apiClient.get(`/ads/keywords/${keywordId}/bid-suggestion`)
    return response.data.data
  }
}

export default AdService