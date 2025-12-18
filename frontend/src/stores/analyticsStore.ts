import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import AnalyticsService from '@/api/services/analyticsService'
import { SalesData, AnalyticsReport } from '@/api/types'
import { ElMessage } from 'element-plus'

export const useAnalyticsStore = defineStore('analytics', () => {
  // 状态
  const salesData = ref<SalesData[]>([])
  const analyticsReport = ref<AnalyticsReport | null>(null)
  const kpis = ref({
    totalRevenue: 0,
    totalOrders: 0,
    totalProfit: 0,
    profitMargin: 0,
    averageOrderValue: 0,
    conversionRate: 0,
    customerAcquisitionCost: 0,
    lifetimeValue: 0,
    growthRate: 0,
    returnOnAdSpend: 0
  })
  const topProducts = ref<Array<{
    productId: number
    productTitle: string
    revenue: number
    orders: number
    profit: number
    roi: number
    rank: number
  }>>([])
  const trendAnalysis = ref<{
    currentPeriod: number
    previousPeriod: number
    growthRate: number
    trend: 'up' | 'down' | 'stable'
    forecast: number[]
  } | null>(null)
  const anomalies = ref<Array<{
    date: string
    metric: string
    actualValue: number
    expectedValue: number
    deviation: number
    severity: 'low' | 'medium' | 'high'
    description: string
  }>>([])
  const forecast = ref<{
    predictions: Array<{
      date: string
      predicted: number
      lower: number
      upper: number
    }>
    accuracy: number
    model: string
  } | null>(null)
  const realTimeData = ref({
    todayRevenue: 0,
    todayOrders: 0,
    activeVisitors: 0,
    conversionRate: 0,
    averageOrderValue: 0,
    lastUpdated: ''
  })
  const loading = ref(false)

  // 日期范围状态
  const dateRange = ref({
    startDate: '',
    endDate: ''
  })

  // 计算属性
  const hasSalesData = computed(() => salesData.value.length > 0)
  const hasAnalyticsReport = computed(() => analyticsReport.value !== null)
  const hasAnomalies = computed(() => anomalies.value.length > 0)
  const highSeverityAnomalies = computed(() => 
    anomalies.value.filter(anomaly => anomaly.severity === 'high')
  )
  const totalRevenue = computed(() => 
    salesData.value.reduce((sum, data) => sum + data.revenue, 0)
  )
  const totalOrders = computed(() => 
    salesData.value.reduce((sum, data) => sum + data.orders, 0)
  )
  const averageOrderValue = computed(() => 
    totalOrders.value > 0 ? totalRevenue.value / totalOrders.value : 0
  )

  // 获取销售数据
  const fetchSalesData = async (params: {
    startDate: string
    endDate: string
    granularity?: 'day' | 'week' | 'month'
  }) => {
    try {
      loading.value = true
      salesData.value = await AnalyticsService.getSalesData(params)
      dateRange.value = {
        startDate: params.startDate,
        endDate: params.endDate
      }
    } catch (error) {
      console.error('获取销售数据失败:', error)
      ElMessage.error('获取销售数据失败')
    } finally {
      loading.value = false
    }
  }

  // 获取完整分析报告
  const fetchAnalyticsReport = async (params: {
    startDate: string
    endDate: string
    includeComparison?: boolean
  }) => {
    try {
      loading.value = true
      analyticsReport.value = await AnalyticsService.getAnalyticsReport(params)
    } catch (error) {
      console.error('获取分析报告失败:', error)
      ElMessage.error('获取分析报告失败')
    } finally {
      loading.value = false
    }
  }

  // 获取关键业务指标
  const fetchKPIs = async (dateRange?: {
    startDate: string
    endDate: string
  }) => {
    try {
      kpis.value = await AnalyticsService.getKPIs(dateRange)
    } catch (error) {
      console.error('获取KPI数据失败:', error)
    }
  }

  // 获取产品表现排行
  const fetchTopProducts = async (params: {
    startDate: string
    endDate: string
    metric: 'revenue' | 'orders' | 'profit' | 'roi'
    limit?: number
  }) => {
    try {
      topProducts.value = await AnalyticsService.getTopProducts(params)
    } catch (error) {
      console.error('获取产品排行失败:', error)
      ElMessage.error('获取产品排行失败')
    }
  }

  // 获取趋势分析
  const fetchTrendAnalysis = async (params: {
    metric: 'revenue' | 'orders' | 'profit'
    period: 'week' | 'month' | 'quarter'
    periods: number
  }) => {
    try {
      trendAnalysis.value = await AnalyticsService.getTrendAnalysis(params)
    } catch (error) {
      console.error('获取趋势分析失败:', error)
      ElMessage.error('获取趋势分析失败')
    }
  }

  // 导出报告
  const exportReport = async (params: {
    startDate: string
    endDate: string
    format: 'excel' | 'pdf'
    sections: string[]
  }) => {
    try {
      loading.value = true
      const response = await AnalyticsService.exportReport(params)
      
      // 创建下载链接
      const link = document.createElement('a')
      link.href = response.downloadUrl
      link.download = response.fileName
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      
      ElMessage.success('报告导出成功')
      return response
    } catch (error) {
      console.error('导出报告失败:', error)
      ElMessage.error('导出报告失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取异常检测结果
  const fetchAnomalies = async (params?: {
    startDate?: string
    endDate?: string
    sensitivity?: 'low' | 'medium' | 'high'
  }) => {
    try {
      anomalies.value = await AnalyticsService.getAnomalies(params)
    } catch (error) {
      console.error('获取异常检测结果失败:', error)
      ElMessage.error('获取异常检测结果失败')
    }
  }

  // 获取预测数据
  const fetchForecast = async (params: {
    metric: 'revenue' | 'orders' | 'profit'
    days: number
    confidence?: number
  }) => {
    try {
      forecast.value = await AnalyticsService.getForecast(params)
    } catch (error) {
      console.error('获取预测数据失败:', error)
      ElMessage.error('获取预测数据失败')
    }
  }

  // 获取实时数据
  const fetchRealTimeData = async () => {
    try {
      realTimeData.value = await AnalyticsService.getRealTimeData()
    } catch (error) {
      console.error('获取实时数据失败:', error)
    }
  }

  // 启动实时数据轮询
  const startRealTimePolling = () => {
    const pollInterval = setInterval(() => {
      fetchRealTimeData()
    }, 30000) // 每30秒更新一次

    // 返回清理函数
    return () => clearInterval(pollInterval)
  }

  // 获取指定日期范围的数据概览
  const getDataOverview = async (startDate: string, endDate: string) => {
    try {
      loading.value = true
      
      // 并行获取多个数据
      await Promise.all([
        fetchSalesData({ startDate, endDate }),
        fetchKPIs({ startDate, endDate }),
        fetchTopProducts({ startDate, endDate, metric: 'revenue', limit: 10 }),
        fetchAnomalies({ startDate, endDate })
      ])
      
    } catch (error) {
      console.error('获取数据概览失败:', error)
      ElMessage.error('获取数据概览失败')
    } finally {
      loading.value = false
    }
  }

  // 计算同比增长率
  const calculateGrowthRate = (current: number, previous: number): number => {
    if (previous === 0) return current > 0 ? 100 : 0
    return ((current - previous) / previous) * 100
  }

  // 格式化货币
  const formatCurrency = (amount: number): string => {
    return new Intl.NumberFormat('ru-RU', {
      style: 'currency',
      currency: 'RUB'
    }).format(amount)
  }

  // 格式化百分比
  const formatPercentage = (value: number): string => {
    return `${value.toFixed(2)}%`
  }

  // 获取趋势图标
  const getTrendIcon = (trend: 'up' | 'down' | 'stable'): string => {
    switch (trend) {
      case 'up': return '📈'
      case 'down': return '📉'
      case 'stable': return '➡️'
      default: return '➡️'
    }
  }

  return {
    // 状态
    salesData,
    analyticsReport,
    kpis,
    topProducts,
    trendAnalysis,
    anomalies,
    forecast,
    realTimeData,
    loading,
    dateRange,
    
    // 计算属性
    hasSalesData,
    hasAnalyticsReport,
    hasAnomalies,
    highSeverityAnomalies,
    totalRevenue,
    totalOrders,
    averageOrderValue,
    
    // 方法
    fetchSalesData,
    fetchAnalyticsReport,
    fetchKPIs,
    fetchTopProducts,
    fetchTrendAnalysis,
    exportReport,
    fetchAnomalies,
    fetchForecast,
    fetchRealTimeData,
    startRealTimePolling,
    getDataOverview,
    calculateGrowthRate,
    formatCurrency,
    formatPercentage,
    getTrendIcon
  }
})