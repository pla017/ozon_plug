// API数据类型定义

// 商品相关类型
export interface Product {
  id: number
  title: string
  description: string
  price: number
  category: string
  imageUrl: string
  potentialScore: number
  scrapedAt: string
  status: 'ACTIVE' | 'INACTIVE' | 'PENDING' | 'ERROR'
}

export interface ProductRecommendation {
  products: Product[]
  totalCount: number
  categories: string[]
}

export interface ProductScrapeRequest {
  categories: string[]
  maxProducts: number
  sources: string[]
}

// 铺货相关类型
export interface ListingUploadRequest {
  productIds: number[]
  batchSize?: number
}

export interface ListingUploadResponse {
  batchId: string
  totalProducts: number
  successCount: number
  failureCount: number
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  errors: string[]
}

// 定价相关类型
export interface PricingStrategy {
  id: number
  productId: number
  minPrice: number
  maxPrice: number
  minProfitMargin: number
  rule: 'COMPETITIVE' | 'FIXED_MARGIN' | 'DYNAMIC'
  autoUpdate: boolean
}

export interface CompetitorPrice {
  productId: number
  competitorName: string
  price: number
  updatedAt: string
}

export interface PriceUpdateRequest {
  productId: number
  newPrice: number
  reason: string
}

// 广告相关类型
export interface AdCampaign {
  id: number
  name: string
  budget: number
  startDate: string
  endDate: string
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'DRAFT'
  keywords: AdKeyword[]
}

export interface AdKeyword {
  id: number
  keyword: string
  bid: number
  status: 'ACTIVE' | 'PAUSED'
  matchType: 'EXACT' | 'PHRASE' | 'BROAD'
}

export interface AdPerformance {
  campaignId: number
  impressions: number
  clicks: number
  conversions: number
  spend: number
  revenue: number
  roi: number
  date: string
}

// 数据分析相关类型
export interface SalesData {
  date: string
  revenue: number
  orders: number
  profit: number
  averageOrderValue: number
}

export interface AnalyticsReport {
  period: string
  salesData: SalesData[]
  topProducts: Product[]
  performanceMetrics: {
    totalRevenue: number
    totalOrders: number
    totalProfit: number
    profitMargin: number
    growthRate: number
  }
}

// WebSocket消息类型
export interface WebSocketMessage {
  type: 'LISTING_UPDATE' | 'PRICE_UPDATE' | 'AD_PERFORMANCE' | 'NOTIFICATION'
  data: any
  timestamp: string
}

// 通知类型
export interface Notification {
  id: string
  type: 'INFO' | 'SUCCESS' | 'WARNING' | 'ERROR'
  title: string
  message: string
  timestamp: string
  read: boolean
}