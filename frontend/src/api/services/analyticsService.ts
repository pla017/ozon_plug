import apiClient, { ApiResponse } from '../index'
import { SalesData, AnalyticsReport } from '../types'

export class AnalyticsService {
  // 获取销售数据
  static async getSalesData(params: {
    startDate: string
    endDate: string
    granularity?: 'day' | 'week' | 'month'
  }): Promise<SalesData[]> {
    const response = await apiClient.get<ApiResponse<SalesData[]>>('/analytics/sales', {
      params
    })
    return response.data.data
  }

  // 获取完整分析报告
  static async getAnalyticsReport(params: {
    startDate: string
    endDate: string
    includeComparison?: boolean
  }): Promise<AnalyticsReport> {
    const response = await apiClient.get<ApiResponse<AnalyticsReport>>('/analytics/reports', {
      params
    })
    return response.data.data
  }

  // 获取关键业务指标
  static async getKPIs(dateRange?: {
    startDate: string
    endDate: string
  }): Promise<{
    totalRevenue: number
    totalOrders: number
    totalProfit: number
    profitMargin: number
    averageOrderValue: number
    conversionRate: number
    customerAcquisitionCost: number
    lifetimeValue: number
    growthRate: number
    returnOnAdSpend: number
  }> {
    const response = await apiClient.get('/analytics/kpis', {
      params: dateRange
    })
    return response.data.data
  }

  // 获取产品表现排行
  static async getTopProducts(params: {
    startDate: string
    endDate: string
    metric: 'revenue' | 'orders' | 'profit' | 'roi'
    limit?: number
  }): Promise<Array<{
    productId: number
    productTitle: string
    revenue: number
    orders: number
    profit: number
    roi: number
    rank: number
  }>> {
    const response = await apiClient.get('/analytics/top-products', {
      params
    })
    return response.data.data
  }

  // 获取趋势分析
  static async getTrendAnalysis(params: {
    metric: 'revenue' | 'orders' | 'profit'
    period: 'week' | 'month' | 'quarter'
    periods: number
  }): Promise<{
    currentPeriod: number
    previousPeriod: number
    growthRate: number
    trend: 'up' | 'down' | 'stable'
    forecast: number[]
  }> {
    const response = await apiClient.get('/analytics/trends', {
      params
    })
    return response.data.data
  }

  // 导出报告
  static async exportReport(params: {
    startDate: string
    endDate: string
    format: 'excel' | 'pdf'
    sections: string[]
  }): Promise<{
    downloadUrl: string
    fileName: string
    expiresAt: string
  }> {
    const response = await apiClient.post('/analytics/export', params)
    return response.data.data
  }

  // 获取异常检测结果
  static async getAnomalies(params?: {
    startDate?: string
    endDate?: string
    sensitivity?: 'low' | 'medium' | 'high'
  }): Promise<Array<{
    date: string
    metric: string
    actualValue: number
    expectedValue: number
    deviation: number
    severity: 'low' | 'medium' | 'high'
    description: string
  }>> {
    const response = await apiClient.get('/analytics/anomalies', {
      params
    })
    return response.data.data
  }

  // 获取预测数据
  static async getForecast(params: {
    metric: 'revenue' | 'orders' | 'profit'
    days: number
    confidence?: number
  }): Promise<{
    predictions: Array<{
      date: string
      predicted: number
      lower: number
      upper: number
    }>
    accuracy: number
    model: string
  }> {
    const response = await apiClient.get('/analytics/forecast', {
      params
    })
    return response.data.data
  }

  // 获取实时数据
  static async getRealTimeData(): Promise<{
    todayRevenue: number
    todayOrders: number
    activeVisitors: number
    conversionRate: number
    averageOrderValue: number
    lastUpdated: string
  }> {
    const response = await apiClient.get('/analytics/realtime')
    return response.data.data
  }
}

export default AnalyticsService