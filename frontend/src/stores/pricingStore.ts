import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import PricingService from '@/api/services/pricingService'
import { PricingStrategy, CompetitorPrice, PriceUpdateRequest } from '@/api/types'
import { ElMessage } from 'element-plus'

export const usePricingStore = defineStore('pricing', () => {
  // 状态
  const strategies = ref<PricingStrategy[]>([])
  const competitorPrices = ref<Map<number, CompetitorPrice[]>>(new Map())
  const priceHistory = ref<Map<number, Array<{
    price: number
    updatedAt: string
    reason: string
    updatedBy: string
  }>>>(new Map())
  const loading = ref(false)
  const autoUpdateEnabled = ref<Set<number>>(new Set())

  // 分页状态
  const pagination = ref({
    page: 0,
    size: 20,
    totalCount: 0
  })

  // 筛选状态
  const filters = ref({
    productId: undefined as number | undefined
  })

  // 计算属性
  const hasStrategies = computed(() => strategies.value.length > 0)
  const activeStrategies = computed(() => 
    strategies.value.filter(strategy => strategy.autoUpdate)
  )
  const inactiveStrategies = computed(() => 
    strategies.value.filter(strategy => !strategy.autoUpdate)
  )

  // 获取定价策略列表
  const fetchPricingStrategies = async (params?: {
    productId?: number
    page?: number
    size?: number
  }) => {
    try {
      loading.value = true
      const response = await PricingService.getPricingStrategies({
        ...filters.value,
        ...params
      })
      
      strategies.value = response.strategies
      pagination.value.totalCount = response.totalCount
    } catch (error) {
      console.error('获取定价策略失败:', error)
      ElMessage.error('获取定价策略失败')
    } finally {
      loading.value = false
    }
  }

  // 创建定价策略
  const createPricingStrategy = async (strategy: Omit<PricingStrategy, 'id'>) => {
    try {
      loading.value = true
      const newStrategy = await PricingService.createPricingStrategy(strategy)
      strategies.value.unshift(newStrategy)
      
      if (newStrategy.autoUpdate) {
        autoUpdateEnabled.value.add(newStrategy.productId)
      }
      
      ElMessage.success('定价策略创建成功')
      return newStrategy
    } catch (error) {
      console.error('创建定价策略失败:', error)
      ElMessage.error('创建定价策略失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 更新定价策略
  const updatePricingStrategy = async (id: number, strategy: Partial<PricingStrategy>) => {
    try {
      loading.value = true
      const updatedStrategy = await PricingService.updatePricingStrategy(id, strategy)
      
      const index = strategies.value.findIndex(s => s.id === id)
      if (index !== -1) {
        strategies.value[index] = updatedStrategy
      }
      
      // 更新自动更新状态
      if (updatedStrategy.autoUpdate) {
        autoUpdateEnabled.value.add(updatedStrategy.productId)
      } else {
        autoUpdateEnabled.value.delete(updatedStrategy.productId)
      }
      
      ElMessage.success('定价策略更新成功')
      return updatedStrategy
    } catch (error) {
      console.error('更新定价策略失败:', error)
      ElMessage.error('更新定价策略失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 删除定价策略
  const deletePricingStrategy = async (id: number) => {
    try {
      loading.value = true
      await PricingService.deletePricingStrategy(id)
      
      const index = strategies.value.findIndex(s => s.id === id)
      if (index !== -1) {
        const strategy = strategies.value[index]
        autoUpdateEnabled.value.delete(strategy.productId)
        strategies.value.splice(index, 1)
      }
      
      ElMessage.success('定价策略删除成功')
    } catch (error) {
      console.error('删除定价策略失败:', error)
      ElMessage.error('删除定价策略失败')
    } finally {
      loading.value = false
    }
  }

  // 获取竞争对手价格
  const fetchCompetitorPrices = async (productId: number) => {
    try {
      const prices = await PricingService.getCompetitorPrices(productId)
      competitorPrices.value.set(productId, prices)
      return prices
    } catch (error) {
      console.error('获取竞争对手价格失败:', error)
      ElMessage.error('获取竞争对手价格失败')
      return []
    }
  }

  // 手动更新价格
  const updatePrice = async (request: PriceUpdateRequest) => {
    try {
      loading.value = true
      const response = await PricingService.updatePrice(request)
      
      ElMessage.success(`价格更新成功: ${response.oldPrice} → ${response.newPrice}`)
      
      // 刷新价格历史
      fetchPriceHistory(request.productId)
      
      return response
    } catch (error) {
      console.error('更新价格失败:', error)
      ElMessage.error('更新价格失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 批量更新价格
  const batchUpdatePrices = async (requests: PriceUpdateRequest[]) => {
    try {
      loading.value = true
      const response = await PricingService.batchUpdatePrices(requests)
      
      ElMessage.success(`批量价格更新完成，成功: ${response.successCount}，失败: ${response.failureCount}`)
      
      // 刷新相关商品的价格历史
      const productIds = [...new Set(requests.map(r => r.productId))]
      productIds.forEach(id => fetchPriceHistory(id))
      
      return response
    } catch (error) {
      console.error('批量更新价格失败:', error)
      ElMessage.error('批量更新价格失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取价格历史
  const fetchPriceHistory = async (productId: number, days?: number) => {
    try {
      const history = await PricingService.getPriceHistory(productId, days)
      priceHistory.value.set(productId, history)
      return history
    } catch (error) {
      console.error('获取价格历史失败:', error)
      return []
    }
  }

  // 计算建议价格
  const calculateSuggestedPrice = async (productId: number) => {
    try {
      const suggestion = await PricingService.calculateSuggestedPrice(productId)
      return suggestion
    } catch (error) {
      console.error('计算建议价格失败:', error)
      ElMessage.error('计算建议价格失败')
      throw error
    }
  }

  // 启用自动定价
  const enableAutoPricing = async (productIds: number[]) => {
    try {
      loading.value = true
      const response = await PricingService.enableAutoPricing(productIds)
      
      // 更新本地状态
      productIds.forEach(id => autoUpdateEnabled.value.add(id))
      
      // 更新策略列表中的自动更新状态
      strategies.value.forEach(strategy => {
        if (productIds.includes(strategy.productId)) {
          strategy.autoUpdate = true
        }
      })
      
      ElMessage.success(`已启用 ${response.enabledCount} 个商品的自动定价`)
      
      if (response.errors.length > 0) {
        console.warn('部分商品启用自动定价失败:', response.errors)
      }
      
      return response
    } catch (error) {
      console.error('启用自动定价失败:', error)
      ElMessage.error('启用自动定价失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 停用自动定价
  const disableAutoPricing = async (productIds: number[]) => {
    try {
      loading.value = true
      const response = await PricingService.disableAutoPricing(productIds)
      
      // 更新本地状态
      productIds.forEach(id => autoUpdateEnabled.value.delete(id))
      
      // 更新策略列表中的自动更新状态
      strategies.value.forEach(strategy => {
        if (productIds.includes(strategy.productId)) {
          strategy.autoUpdate = false
        }
      })
      
      ElMessage.success(`已停用 ${response.disabledCount} 个商品的自动定价`)
      return response
    } catch (error) {
      console.error('停用自动定价失败:', error)
      ElMessage.error('停用自动定价失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取商品的竞争对手价格
  const getCompetitorPricesForProduct = (productId: number): CompetitorPrice[] => {
    return competitorPrices.value.get(productId) || []
  }

  // 获取商品的价格历史
  const getPriceHistoryForProduct = (productId: number) => {
    return priceHistory.value.get(productId) || []
  }

  // 检查商品是否启用自动定价
  const isAutoPricingEnabled = (productId: number): boolean => {
    return autoUpdateEnabled.value.has(productId)
  }

  // 获取商品的定价策略
  const getStrategyForProduct = (productId: number): PricingStrategy | undefined => {
    return strategies.value.find(strategy => strategy.productId === productId)
  }

  // 更新筛选条件
  const updateFilters = (newFilters: Partial<typeof filters.value>) => {
    filters.value = { ...filters.value, ...newFilters }
    fetchPricingStrategies()
  }

  // 重置筛选条件
  const resetFilters = () => {
    filters.value = {
      productId: undefined
    }
    fetchPricingStrategies()
  }

  return {
    // 状态
    strategies,
    competitorPrices,
    priceHistory,
    loading,
    autoUpdateEnabled,
    pagination,
    filters,
    
    // 计算属性
    hasStrategies,
    activeStrategies,
    inactiveStrategies,
    
    // 方法
    fetchPricingStrategies,
    createPricingStrategy,
    updatePricingStrategy,
    deletePricingStrategy,
    fetchCompetitorPrices,
    updatePrice,
    batchUpdatePrices,
    fetchPriceHistory,
    calculateSuggestedPrice,
    enableAutoPricing,
    disableAutoPricing,
    getCompetitorPricesForProduct,
    getPriceHistoryForProduct,
    isAutoPricingEnabled,
    getStrategyForProduct,
    updateFilters,
    resetFilters
  }
})