import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import AdService from '@/api/services/adService'
import { AdCampaign, AdKeyword, AdPerformance } from '@/api/types'
import { ElMessage } from 'element-plus'

export const useAdStore = defineStore('ad', () => {
  // 状态
  const campaigns = ref<AdCampaign[]>([])
  const currentCampaign = ref<AdCampaign | null>(null)
  const keywords = ref<Map<number, AdKeyword[]>>(new Map())
  const performance = ref<Map<number, AdPerformance[]>>(new Map())
  const loading = ref(false)
  const adStats = ref({
    totalCampaigns: 0,
    activeCampaigns: 0,
    totalSpend: 0,
    totalRevenue: 0,
    averageRoi: 0,
    totalImpressions: 0,
    totalClicks: 0,
    averageCtr: 0
  })

  // 分页状态
  const pagination = ref({
    page: 0,
    size: 20,
    totalCount: 0
  })

  // 筛选状态
  const filters = ref({
    status: ''
  })

  // 计算属性
  const hasCampaigns = computed(() => campaigns.value.length > 0)
  const activeCampaigns = computed(() => 
    campaigns.value.filter(campaign => campaign.status === 'ACTIVE')
  )
  const pausedCampaigns = computed(() => 
    campaigns.value.filter(campaign => campaign.status === 'PAUSED')
  )
  const completedCampaigns = computed(() => 
    campaigns.value.filter(campaign => campaign.status === 'COMPLETED')
  )
  const totalBudget = computed(() => 
    campaigns.value.reduce((sum, campaign) => sum + campaign.budget, 0)
  )
  const activeBudget = computed(() => 
    activeCampaigns.value.reduce((sum, campaign) => sum + campaign.budget, 0)
  )

  // 获取广告活动列表
  const fetchCampaigns = async (params?: {
    status?: string
    page?: number
    size?: number
  }) => {
    try {
      loading.value = true
      const response = await AdService.getCampaigns({
        ...filters.value,
        ...params
      })
      
      campaigns.value = response.campaigns
      pagination.value.totalCount = response.totalCount
    } catch (error) {
      console.error('获取广告活动失败:', error)
      ElMessage.error('获取广告活动失败')
    } finally {
      loading.value = false
    }
  }

  // 获取单个广告活动
  const fetchCampaign = async (id: number) => {
    try {
      const campaign = await AdService.getCampaign(id)
      currentCampaign.value = campaign
      
      // 更新列表中的活动
      const index = campaigns.value.findIndex(c => c.id === id)
      if (index !== -1) {
        campaigns.value[index] = campaign
      }
      
      return campaign
    } catch (error) {
      console.error('获取广告活动详情失败:', error)
      ElMessage.error('获取广告活动详情失败')
      throw error
    }
  }

  // 创建广告活动
  const createCampaign = async (campaign: Omit<AdCampaign, 'id'>) => {
    try {
      loading.value = true
      const newCampaign = await AdService.createCampaign(campaign)
      campaigns.value.unshift(newCampaign)
      
      ElMessage.success('广告活动创建成功')
      return newCampaign
    } catch (error) {
      console.error('创建广告活动失败:', error)
      ElMessage.error('创建广告活动失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 更新广告活动
  const updateCampaign = async (id: number, campaign: Partial<AdCampaign>) => {
    try {
      loading.value = true
      const updatedCampaign = await AdService.updateCampaign(id, campaign)
      
      const index = campaigns.value.findIndex(c => c.id === id)
      if (index !== -1) {
        campaigns.value[index] = updatedCampaign
      }
      
      if (currentCampaign.value?.id === id) {
        currentCampaign.value = updatedCampaign
      }
      
      ElMessage.success('广告活动更新成功')
      return updatedCampaign
    } catch (error) {
      console.error('更新广告活动失败:', error)
      ElMessage.error('更新广告活动失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 删除广告活动
  const deleteCampaign = async (id: number) => {
    try {
      loading.value = true
      await AdService.deleteCampaign(id)
      
      const index = campaigns.value.findIndex(c => c.id === id)
      if (index !== -1) {
        campaigns.value.splice(index, 1)
      }
      
      if (currentCampaign.value?.id === id) {
        currentCampaign.value = null
      }
      
      // 清理相关数据
      keywords.value.delete(id)
      performance.value.delete(id)
      
      ElMessage.success('广告活动删除成功')
    } catch (error) {
      console.error('删除广告活动失败:', error)
      ElMessage.error('删除广告活动失败')
    } finally {
      loading.value = false
    }
  }

  // 切换广告活动状态
  const toggleCampaignStatus = async (id: number, status: 'ACTIVE' | 'PAUSED') => {
    try {
      const updatedCampaign = await AdService.toggleCampaignStatus(id, status)
      
      const index = campaigns.value.findIndex(c => c.id === id)
      if (index !== -1) {
        campaigns.value[index] = updatedCampaign
      }
      
      if (currentCampaign.value?.id === id) {
        currentCampaign.value = updatedCampaign
      }
      
      const statusText = status === 'ACTIVE' ? '启用' : '暂停'
      ElMessage.success(`广告活动已${statusText}`)
      
      return updatedCampaign
    } catch (error) {
      console.error('切换广告活动状态失败:', error)
      ElMessage.error('切换广告活动状态失败')
      throw error
    }
  }

  // 获取广告关键词
  const fetchKeywords = async (campaignId: number) => {
    try {
      const campaignKeywords = await AdService.getKeywords(campaignId)
      keywords.value.set(campaignId, campaignKeywords)
      return campaignKeywords
    } catch (error) {
      console.error('获取广告关键词失败:', error)
      ElMessage.error('获取广告关键词失败')
      return []
    }
  }

  // 添加关键词
  const addKeywords = async (campaignId: number, newKeywords: Omit<AdKeyword, 'id'>[]) => {
    try {
      const addedKeywords = await AdService.addKeywords(campaignId, newKeywords)
      
      const existingKeywords = keywords.value.get(campaignId) || []
      keywords.value.set(campaignId, [...existingKeywords, ...addedKeywords])
      
      ElMessage.success(`成功添加 ${addedKeywords.length} 个关键词`)
      return addedKeywords
    } catch (error) {
      console.error('添加关键词失败:', error)
      ElMessage.error('添加关键词失败')
      throw error
    }
  }

  // 更新关键词出价
  const updateKeywordBid = async (keywordId: number, bid: number) => {
    try {
      const updatedKeyword = await AdService.updateKeywordBid(keywordId, bid)
      
      // 更新本地数据
      for (const [campaignId, campaignKeywords] of keywords.value.entries()) {
        const index = campaignKeywords.findIndex(k => k.id === keywordId)
        if (index !== -1) {
          campaignKeywords[index] = updatedKeyword
          break
        }
      }
      
      ElMessage.success('关键词出价更新成功')
      return updatedKeyword
    } catch (error) {
      console.error('更新关键词出价失败:', error)
      ElMessage.error('更新关键词出价失败')
      throw error
    }
  }

  // 删除关键词
  const deleteKeyword = async (keywordId: number) => {
    try {
      await AdService.deleteKeyword(keywordId)
      
      // 从本地数据中移除
      for (const [campaignId, campaignKeywords] of keywords.value.entries()) {
        const index = campaignKeywords.findIndex(k => k.id === keywordId)
        if (index !== -1) {
          campaignKeywords.splice(index, 1)
          break
        }
      }
      
      ElMessage.success('关键词删除成功')
    } catch (error) {
      console.error('删除关键词失败:', error)
      ElMessage.error('删除关键词失败')
    }
  }

  // 获取广告效果数据
  const fetchPerformance = async (campaignId: number, dateRange?: {
    startDate: string
    endDate: string
  }) => {
    try {
      const performanceData = await AdService.getPerformance(campaignId, dateRange)
      performance.value.set(campaignId, performanceData)
      return performanceData
    } catch (error) {
      console.error('获取广告效果数据失败:', error)
      ElMessage.error('获取广告效果数据失败')
      return []
    }
  }

  // 获取广告统计概览
  const fetchAdStats = async (dateRange?: {
    startDate: string
    endDate: string
  }) => {
    try {
      adStats.value = await AdService.getAdStats(dateRange)
    } catch (error) {
      console.error('获取广告统计失败:', error)
    }
  }

  // 优化关键词出价
  const optimizeBids = async (campaignId: number, targetRoi?: number) => {
    try {
      loading.value = true
      const result = await AdService.optimizeBids(campaignId, targetRoi)
      
      // 刷新关键词数据
      await fetchKeywords(campaignId)
      
      ElMessage.success(`已优化 ${result.optimizedKeywords}/${result.totalKeywords} 个关键词出价`)
      return result
    } catch (error) {
      console.error('优化关键词出价失败:', error)
      ElMessage.error('优化关键词出价失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取出价建议
  const getBidSuggestions = async (keywordId: number) => {
    try {
      const suggestion = await AdService.getBidSuggestions(keywordId)
      return suggestion
    } catch (error) {
      console.error('获取出价建议失败:', error)
      ElMessage.error('获取出价建议失败')
      throw error
    }
  }

  // 获取活动的关键词
  const getKeywordsForCampaign = (campaignId: number): AdKeyword[] => {
    return keywords.value.get(campaignId) || []
  }

  // 获取活动的效果数据
  const getPerformanceForCampaign = (campaignId: number): AdPerformance[] => {
    return performance.value.get(campaignId) || []
  }

  // 设置当前活动
  const setCurrentCampaign = (campaign: AdCampaign | null) => {
    currentCampaign.value = campaign
  }

  // 更新筛选条件
  const updateFilters = (newFilters: Partial<typeof filters.value>) => {
    filters.value = { ...filters.value, ...newFilters }
    fetchCampaigns()
  }

  // 重置筛选条件
  const resetFilters = () => {
    filters.value = {
      status: ''
    }
    fetchCampaigns()
  }

  return {
    // 状态
    campaigns,
    currentCampaign,
    keywords,
    performance,
    loading,
    adStats,
    pagination,
    filters,
    
    // 计算属性
    hasCampaigns,
    activeCampaigns,
    pausedCampaigns,
    completedCampaigns,
    totalBudget,
    activeBudget,
    
    // 方法
    fetchCampaigns,
    fetchCampaign,
    createCampaign,
    updateCampaign,
    deleteCampaign,
    toggleCampaignStatus,
    fetchKeywords,
    addKeywords,
    updateKeywordBid,
    deleteKeyword,
    fetchPerformance,
    fetchAdStats,
    optimizeBids,
    getBidSuggestions,
    getKeywordsForCampaign,
    getPerformanceForCampaign,
    setCurrentCampaign,
    updateFilters,
    resetFilters
  }
})