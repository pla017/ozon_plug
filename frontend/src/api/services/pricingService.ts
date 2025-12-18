import apiClient, { ApiResponse } from '../index'
import { PricingStrategy, CompetitorPrice, PriceUpdateRequest } from '../types'

export class PricingService {
  // 获取定价策略列表
  static async getPricingStrategies(params?: {
    productId?: number
    page?: number
    size?: number
  }): Promise<{
    strategies: PricingStrategy[]
    totalCount: number
  }> {
    const response = await apiClient.get('/pricing/strategies', { params })
    return response.data.data
  }

  // 创建定价策略
  static async createPricingStrategy(strategy: Omit<PricingStrategy, 'id'>): Promise<PricingStrategy> {
    const response = await apiClient.post<ApiResponse<PricingStrategy>>('/pricing/strategies', strategy)
    return response.data.data
  }

  // 更新定价策略
  static async updatePricingStrategy(id: number, strategy: Partial<PricingStrategy>): Promise<PricingStrategy> {
    const response = await apiClient.put<ApiResponse<PricingStrategy>>(`/pricing/strategies/${id}`, strategy)
    return response.data.data
  }

  // 删除定价策略
  static async deletePricingStrategy(id: number): Promise<{ success: boolean }> {
    const response = await apiClient.delete<ApiResponse<{ success: boolean }>>(`/pricing/strategies/${id}`)
    return response.data.data
  }

  // 获取竞争对手价格
  static async getCompetitorPrices(productId: number): Promise<CompetitorPrice[]> {
    const response = await apiClient.get<ApiResponse<CompetitorPrice[]>>(`/pricing/competitors/${productId}`)
    return response.data.data
  }

  // 手动更新商品价格
  static async updatePrice(request: PriceUpdateRequest): Promise<{
    success: boolean
    oldPrice: number
    newPrice: number
    updatedAt: string
  }> {
    const response = await apiClient.put('/pricing/update', request)
    return response.data.data
  }

  // 批量更新价格
  static async batchUpdatePrices(requests: PriceUpdateRequest[]): Promise<{
    successCount: number
    failureCount: number
    results: Array<{
      productId: number
      success: boolean
      error?: string
    }>
  }> {
    const response = await apiClient.put('/pricing/batch-update', { requests })
    return response.data.data
  }

  // 获取价格历史
  static async getPriceHistory(productId: number, days?: number): Promise<Array<{
    price: number
    updatedAt: string
    reason: string
    updatedBy: string
  }>> {
    const response = await apiClient.get(`/pricing/history/${productId}`, {
      params: { days }
    })
    return response.data.data
  }

  // 计算建议价格
  static async calculateSuggestedPrice(productId: number): Promise<{
    suggestedPrice: number
    currentPrice: number
    competitorAverage: number
    profitMargin: number
    reasoning: string
  }> {
    const response = await apiClient.get(`/pricing/suggest/${productId}`)
    return response.data.data
  }

  // 启动自动定价
  static async enableAutoPricing(productIds: number[]): Promise<{
    enabledCount: number
    errors: Array<{
      productId: number
      error: string
    }>
  }> {
    const response = await apiClient.post('/pricing/auto-enable', { productIds })
    return response.data.data
  }

  // 停止自动定价
  static async disableAutoPricing(productIds: number[]): Promise<{
    disabledCount: number
  }> {
    const response = await apiClient.post('/pricing/auto-disable', { productIds })
    return response.data.data
  }
}

export default PricingService